package com.STPManagement.service;

import com.STPManagement.entity.Payment;
import com.STPManagement.entity.Event;
import com.STPManagement.repository.PaymentRepository;
import com.STPManagement.repository.EventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private PdfService pdfService;

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public Optional<Payment> getPaymentById(Long id) {
        return paymentRepository.findById(id);
    }

    public List<Payment> getPaymentsByEventId(Long eventId) {
        return paymentRepository.findByEventId(eventId);
    }

    public Payment recordPayment(Payment payment) {
        // Validate event exists
        if (payment.getEvent() == null || payment.getEvent().getId() == null) {
            throw new RuntimeException("Event is required for payment");
        }

        Optional<Event> event = eventRepository.findById(payment.getEvent().getId());
        if (!event.isPresent()) {
            throw new RuntimeException("Event not found");
        }

        Event eventEntity = event.get();
        payment.setEvent(eventEntity);

        // Validate payment amount
        BigDecimal outstandingBalance = eventEntity.getOutstandingBalance();
        if (payment.getAmount().compareTo(outstandingBalance) > 0) {
            throw new RuntimeException("Payment amount cannot exceed outstanding balance");
        }

        // Save payment
        Payment savedPayment = paymentRepository.save(payment);

        // Update event advance payment and recalculate balance
        BigDecimal newAdvancePayment = eventEntity.getAdvancePayment().add(payment.getAmount());
        eventEntity.setAdvancePayment(newAdvancePayment);
        eventEntity.calculateOutstandingBalance();
        eventRepository.save(eventEntity);

        // Generate receipt PDF
        try {
            String receiptPath = pdfService.generatePaymentReceipt(savedPayment);
            savedPayment.setReceiptPath(receiptPath);
            savedPayment = paymentRepository.save(savedPayment);
        } catch (Exception e) {
            System.err.println("Failed to generate receipt PDF: " + e.getMessage());
        }

        // Send payment confirmation email
        try {
            emailService.sendPaymentConfirmationEmail(savedPayment);
            savedPayment.setEmailSent(true);
            savedPayment = paymentRepository.save(savedPayment);
        } catch (Exception e) {
            System.err.println("Failed to send payment confirmation email: " + e.getMessage());
        }

        return savedPayment;
    }

    public Payment updatePayment(Long id, Payment payment) {
        Optional<Payment> existingPayment = paymentRepository.findById(id);
        if (existingPayment.isPresent()) {
            Payment existing = existingPayment.get();
            existing.setAmount(payment.getAmount());
            existing.setMethod(payment.getMethod());
            existing.setReferenceNumber(payment.getReferenceNumber());
            existing.setNotes(payment.getNotes());
            return paymentRepository.save(existing);
        }
        throw new RuntimeException("Payment not found with id: " + id);
    }

    public void deletePayment(Long id) {
        Optional<Payment> payment = paymentRepository.findById(id);
        if (payment.isPresent()) {
            Payment paymentEntity = payment.get();
            Event event = paymentEntity.getEvent();

            // Update event advance payment
            BigDecimal newAdvancePayment = event.getAdvancePayment().subtract(paymentEntity.getAmount());
            event.setAdvancePayment(newAdvancePayment);
            event.calculateOutstandingBalance();
            eventRepository.save(event);

            paymentRepository.deleteById(id);
        } else {
            throw new RuntimeException("Payment not found with id: " + id);
        }
    }

    public BigDecimal getTodayTotalPayments() {
        BigDecimal total = paymentRepository.getTodayTotalPayments();
        return total != null ? total : BigDecimal.ZERO;
    }

    public BigDecimal getTotalPaymentsBetweenDates(LocalDateTime startDate, LocalDateTime endDate) {
        BigDecimal total = paymentRepository.getTotalPaymentsBetweenDates(startDate, endDate);
        return total != null ? total : BigDecimal.ZERO;
    }

    public List<Payment> getPaymentsByCustomerId(Long customerId) {
        return paymentRepository.findByCustomerId(customerId);
    }

    public Optional<Payment> getPaymentByReceiptNumber(String receiptNumber) {
        return paymentRepository.findByReceiptNumber(receiptNumber);
    }

    public void resendPaymentConfirmation(Long paymentId) {
        Optional<Payment> payment = paymentRepository.findById(paymentId);
        if (payment.isPresent()) {
            try {
                emailService.sendPaymentConfirmationEmail(payment.get());
                Payment p = payment.get();
                p.setEmailSent(true);
                paymentRepository.save(p);
            } catch (Exception e) {
                throw new RuntimeException("Failed to resend payment confirmation: " + e.getMessage());
            }
        } else {
            throw new RuntimeException("Payment not found with id: " + paymentId);
        }
    }
}
