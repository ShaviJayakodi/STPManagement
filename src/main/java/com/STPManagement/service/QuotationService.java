package com.STPManagement.service;

import com.STPManagement.entity.Quotation;
import com.STPManagement.entity.Customer;
import com.STPManagement.entity.Event;
import com.STPManagement.repository.QuotationRepository;
import com.STPManagement.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class QuotationService {

    @Autowired
    private QuotationRepository quotationRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private PdfService pdfService;

    @Autowired
    private EventService eventService;

    public List<Quotation> getAllQuotations() {
        return quotationRepository.findAll();
    }

    public Optional<Quotation> getQuotationById(Long id) {
        return quotationRepository.findById(id);
    }

    public Optional<Quotation> getQuotationByNumber(String quotationNumber) {
        return quotationRepository.findByQuotationNumber(quotationNumber);
    }

    public List<Quotation> getQuotationsByCustomerId(Long customerId) {
        return quotationRepository.findByCustomerId(customerId);
    }

    public Quotation createQuotation(Quotation quotation) {
        // Validate customer exists
        if (quotation.getCustomer() == null || quotation.getCustomer().getId() == null) {
            throw new RuntimeException("Customer is required for quotation");
        }

        Optional<Customer> customer = customerRepository.findById(quotation.getCustomer().getId());
        if (!customer.isPresent()) {
            throw new RuntimeException("Customer not found");
        }

        quotation.setCustomer(customer.get());
        quotation.setStatus(Quotation.QuotationStatus.DRAFT);

        Quotation savedQuotation = quotationRepository.save(quotation);

        // Generate PDF quotation
        try {
            String pdfPath = pdfService.generateQuotationPdf(savedQuotation);
            savedQuotation.setPdfPath(pdfPath);
            savedQuotation = quotationRepository.save(savedQuotation);
        } catch (Exception e) {
            System.err.println("Failed to generate quotation PDF: " + e.getMessage());
        }

        return savedQuotation;
    }

    public Quotation updateQuotation(Long id, Quotation quotation) {
        Optional<Quotation> existingQuotation = quotationRepository.findById(id);
        if (existingQuotation.isPresent()) {
            Quotation existing = existingQuotation.get();

            if (existing.getStatus() == Quotation.QuotationStatus.ACCEPTED ||
                existing.getStatus() == Quotation.QuotationStatus.CONVERTED) {
                throw new RuntimeException("Cannot update accepted or converted quotations");
            }

            existing.setPackageDetails(quotation.getPackageDetails());
            existing.setTotalAmount(quotation.getTotalAmount());
            existing.setDiscountPercent(quotation.getDiscountPercent());
            existing.setNotes(quotation.getNotes());
            existing.setTermsConditions(quotation.getTermsConditions());
            existing.setValidUntil(quotation.getValidUntil());

            existing.calculateFinalAmount();

            Quotation updated = quotationRepository.save(existing);

            // Regenerate PDF if needed
            try {
                String pdfPath = pdfService.generateQuotationPdf(updated);
                updated.setPdfPath(pdfPath);
                updated = quotationRepository.save(updated);
            } catch (Exception e) {
                System.err.println("Failed to regenerate quotation PDF: " + e.getMessage());
            }

            return updated;
        }
        throw new RuntimeException("Quotation not found with id: " + id);
    }

    public void sendQuotation(Long quotationId) {
        Optional<Quotation> quotation = quotationRepository.findById(quotationId);
        if (quotation.isPresent()) {
            Quotation q = quotation.get();

            if (q.getStatus() == Quotation.QuotationStatus.DRAFT) {
                try {
                    emailService.sendQuotationEmail(q);
                    q.setStatus(Quotation.QuotationStatus.SENT);
                    q.setSentDate(LocalDateTime.now());
                    q.setEmailSent(true);
                    quotationRepository.save(q);
                } catch (Exception e) {
                    throw new RuntimeException("Failed to send quotation email: " + e.getMessage());
                }
            } else {
                throw new RuntimeException("Only draft quotations can be sent");
            }
        } else {
            throw new RuntimeException("Quotation not found with id: " + quotationId);
        }
    }

    public void markQuotationViewed(String quotationNumber) {
        Optional<Quotation> quotation = quotationRepository.findByQuotationNumber(quotationNumber);
        if (quotation.isPresent()) {
            Quotation q = quotation.get();
            if (q.getStatus() == Quotation.QuotationStatus.SENT) {
                q.setStatus(Quotation.QuotationStatus.VIEWED);
                q.setViewedDate(LocalDateTime.now());
                quotationRepository.save(q);
            }
        }
    }

    public void acceptQuotation(Long quotationId) {
        Optional<Quotation> quotation = quotationRepository.findById(quotationId);
        if (quotation.isPresent()) {
            Quotation q = quotation.get();

            if (q.isExpired()) {
                throw new RuntimeException("Quotation has expired");
            }

            if (q.getStatus() == Quotation.QuotationStatus.SENT ||
                q.getStatus() == Quotation.QuotationStatus.VIEWED) {
                q.setStatus(Quotation.QuotationStatus.ACCEPTED);
                q.setAcceptedDate(LocalDateTime.now());
                quotationRepository.save(q);
            } else {
                throw new RuntimeException("Quotation cannot be accepted in current status");
            }
        } else {
            throw new RuntimeException("Quotation not found with id: " + quotationId);
        }
    }

    public Event convertQuotationToEvent(Long quotationId) {
        Optional<Quotation> quotation = quotationRepository.findById(quotationId);
        if (quotation.isPresent()) {
            Quotation q = quotation.get();

            if (!q.canBeConverted()) {
                throw new RuntimeException("Quotation cannot be converted to event");
            }

            // Create event from quotation
            Event event = new Event();
            event.setCustomer(q.getCustomer());
            event.setEventType("From Quotation"); // This would be set based on quotation details
            event.setFinalAmount(q.getFinalAmount());
            event.setStatus(Event.EventStatus.BOOKED);

            Event savedEvent = eventService.createEvent(event);

            // Update quotation status
            q.setStatus(Quotation.QuotationStatus.CONVERTED);
            q.setEvent(savedEvent);
            quotationRepository.save(q);

            return savedEvent;
        } else {
            throw new RuntimeException("Quotation not found with id: " + quotationId);
        }
    }

    public void processExpiredQuotations() {
        List<Quotation> expiredQuotations = quotationRepository.findExpiredQuotations(LocalDateTime.now());
        for (Quotation quotation : expiredQuotations) {
            quotation.setStatus(Quotation.QuotationStatus.EXPIRED);
            quotationRepository.save(quotation);
        }
    }

    public List<Quotation> getQuotationsExpiringBetween(LocalDateTime startDate, LocalDateTime endDate) {
        return quotationRepository.findQuotationsExpiringBetween(startDate, endDate);
    }

    public void deleteQuotation(Long id) {
        Optional<Quotation> quotation = quotationRepository.findById(id);
        if (quotation.isPresent()) {
            Quotation q = quotation.get();
            if (q.getStatus() == Quotation.QuotationStatus.DRAFT) {
                quotationRepository.deleteById(id);
            } else {
                throw new RuntimeException("Cannot delete quotation that has been sent");
            }
        } else {
            throw new RuntimeException("Quotation not found with id: " + id);
        }
    }
}
