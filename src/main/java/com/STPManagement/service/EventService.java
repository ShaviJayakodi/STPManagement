package com.STPManagement.service;

import com.STPManagement.entity.Event;
import com.STPManagement.entity.Customer;
import com.STPManagement.entity.Package;
import com.STPManagement.repository.EventRepository;
import com.STPManagement.repository.CustomerRepository;
import com.STPManagement.repository.PackageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class EventService {

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private PackageRepository packageRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private PackageService packageService;

    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    public Optional<Event> getEventById(Long id) {
        return eventRepository.findById(id);
    }

    public List<Event> getEventsByCustomerId(Long customerId) {
        return eventRepository.findByCustomerId(customerId);
    }

    public List<Event> getEventsByStatus(Event.EventStatus status) {
        return eventRepository.findByStatus(status);
    }

    public Event createEvent(Event event) {
        // Validate customer exists
        if (event.getCustomer() != null && event.getCustomer().getId() != null) {
            Optional<Customer> customer = customerRepository.findById(event.getCustomer().getId());
            if (!customer.isPresent()) {
                throw new RuntimeException("Customer not found");
            }
            event.setCustomer(customer.get());
        } else {
            throw new RuntimeException("Customer is required for event creation");
        }

        // Validate and set package
        if (event.getSelectedPackage() != null && event.getSelectedPackage().getId() != null) {
            Optional<Package> pkg = packageRepository.findById(event.getSelectedPackage().getId());
            if (!pkg.isPresent()) {
                throw new RuntimeException("Package not found");
            }
            event.setSelectedPackage(pkg.get());
        }

        // Validate discount
        if (event.getDiscountPercent() != null && event.getSelectedPackage() != null) {
            if (!packageService.isDiscountValid(event.getSelectedPackage().getId(), event.getDiscountPercent())) {
                throw new RuntimeException("Discount percentage is not within allowed range for this package");
            }
        }

        // Calculate amounts
        event.calculateAmounts();

        Event savedEvent = eventRepository.save(event);

        // Send confirmation email
        try {
            emailService.sendEventConfirmationEmail(savedEvent);
        } catch (Exception e) {
            System.err.println("Failed to send event confirmation email: " + e.getMessage());
        }

        return savedEvent;
    }

    public Event updateEvent(Long id, Event event) {
        Optional<Event> existingEvent = eventRepository.findById(id);
        if (existingEvent.isPresent()) {
            Event existing = existingEvent.get();
            existing.setEventType(event.getEventType());
            existing.setSubCategory(event.getSubCategory());
            existing.setEventSubType(event.getEventSubType());
            existing.setCoupleNames(event.getCoupleNames());
            existing.setEventDateTime(event.getEventDateTime());
            existing.setVenue(event.getVenue());
            existing.setSalonName(event.getSalonName());
            existing.setSpecialRequirements(event.getSpecialRequirements());

            // Update package if changed
            if (event.getSelectedPackage() != null) {
                Optional<Package> pkg = packageRepository.findById(event.getSelectedPackage().getId());
                if (pkg.isPresent()) {
                    existing.setSelectedPackage(pkg.get());
                }
            }

            // Update discount with validation
            if (event.getDiscountPercent() != null && existing.getSelectedPackage() != null) {
                if (packageService.isDiscountValid(existing.getSelectedPackage().getId(), event.getDiscountPercent())) {
                    existing.setDiscountPercent(event.getDiscountPercent());
                } else {
                    throw new RuntimeException("Discount percentage is not within allowed range for this package");
                }
            }

            existing.calculateAmounts();
            return eventRepository.save(existing);
        }
        throw new RuntimeException("Event not found with id: " + id);
    }

    public void updateEventStatus(Long id, Event.EventStatus status) {
        Optional<Event> event = eventRepository.findById(id);
        if (event.isPresent()) {
            Event existing = event.get();
            existing.setStatus(status);
            eventRepository.save(existing);

            // Send status update email
            try {
                emailService.sendEventStatusUpdateEmail(existing);
            } catch (Exception e) {
                System.err.println("Failed to send status update email: " + e.getMessage());
            }
        } else {
            throw new RuntimeException("Event not found with id: " + id);
        }
    }

    public void deleteEvent(Long id) {
        if (eventRepository.existsById(id)) {
            eventRepository.deleteById(id);
        } else {
            throw new RuntimeException("Event not found with id: " + id);
        }
    }

    public List<Event> getEventsBetweenDates(LocalDateTime startDate, LocalDateTime endDate) {
        return eventRepository.findEventsBetweenDates(startDate, endDate);
    }

    public List<Event> getUpcomingEvents() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime nextMonth = now.plusMonths(1);
        return eventRepository.findUpcomingEventsByStatus(now, nextMonth, Event.EventStatus.BOOKED);
    }

    public List<Event> getEventsWithOutstandingBalance() {
        return eventRepository.findEventsWithOutstandingBalance();
    }

    public BigDecimal getYearlyRevenue(int year) {
        BigDecimal revenue = eventRepository.calculateYearlyRevenue(year);
        return revenue != null ? revenue : BigDecimal.ZERO;
    }

    public Long getTodayEventCount() {
        return eventRepository.countTodayEvents();
    }

    public Page<Event> searchEvents(String searchTerm, Pageable pageable) {
        return eventRepository.findByEventTypeContainingIgnoreCaseOrCoupleNamesContainingIgnoreCaseOrVenueContainingIgnoreCase(
                searchTerm, searchTerm, searchTerm, pageable);
    }

    public void sendPaymentReminders() {
        List<Event> eventsWithBalance = getEventsWithOutstandingBalance();
        LocalDateTime reminderCutoff = LocalDateTime.now().plusDays(7);

        for (Event event : eventsWithBalance) {
            if (event.getEventDateTime().isBefore(reminderCutoff)) {
                try {
                    emailService.sendPaymentReminderEmail(event);
                } catch (Exception e) {
                    System.err.println("Failed to send payment reminder for event " + event.getId() + ": " + e.getMessage());
                }
            }
        }
    }

    public Event convertQuotationToEvent(Long quotationId) {
        // This method would convert an accepted quotation to a confirmed event
        // Implementation would depend on the quotation service integration
        throw new RuntimeException("Quotation conversion feature not yet implemented");
    }
}
