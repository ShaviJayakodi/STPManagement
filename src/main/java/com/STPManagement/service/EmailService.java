package com.STPManagement.service;

import com.STPManagement.entity.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private TemplateEngine templateEngine;

    @Value("${app.company.name}")
    private String companyName;

    @Value("${app.company.email}")
    private String companyEmail;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public void sendWelcomeEmail(Customer customer) throws MessagingException {
        Context context = new Context(Locale.ENGLISH);
        context.setVariable("customerName", customer.getFullName());
        context.setVariable("customerId", customer.getCustomerId());
        context.setVariable("companyName", companyName);

        String content = templateEngine.process("email/welcome", context);

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        helper.setFrom(fromEmail);
        helper.setTo(customer.getEmailAddress());
        helper.setSubject("Welcome to " + companyName);
        helper.setText(content, true);

        mailSender.send(message);
    }

    public void sendEventConfirmationEmail(Event event) throws MessagingException {
        Context context = new Context(Locale.ENGLISH);
        context.setVariable("customerName", event.getCustomer().getFullName());
        context.setVariable("eventType", event.getEventType());
        context.setVariable("eventDateTime", event.getEventDateTime().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")));
        context.setVariable("venue", event.getVenue());
        context.setVariable("finalAmount", event.getFinalAmount());
        context.setVariable("advancePayment", event.getAdvancePayment());
        context.setVariable("outstandingBalance", event.getOutstandingBalance());
        context.setVariable("companyName", companyName);
        context.setVariable("companyEmail", companyEmail);

        String content = templateEngine.process("email/event-confirmation", context);

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        helper.setFrom(fromEmail);
        helper.setTo(event.getCustomer().getEmailAddress());
        helper.setSubject("Event Confirmation - " + event.getEventType());
        helper.setText(content, true);

        mailSender.send(message);
    }

    public void sendPaymentConfirmationEmail(Payment payment) throws MessagingException {
        Context context = new Context(Locale.ENGLISH);
        context.setVariable("customerName", payment.getEvent().getCustomer().getFullName());
        context.setVariable("receiptNumber", payment.getReceiptNumber());
        context.setVariable("paymentAmount", payment.getAmount());
        context.setVariable("paymentMethod", payment.getMethod().toString());
        context.setVariable("paymentDate", payment.getPaymentDateTime().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")));
        context.setVariable("eventType", payment.getEvent().getEventType());
        context.setVariable("outstandingBalance", payment.getEvent().getOutstandingBalance());
        context.setVariable("companyName", companyName);

        String content = templateEngine.process("email/payment-confirmation", context);

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        helper.setFrom(fromEmail);
        helper.setTo(payment.getEvent().getCustomer().getEmailAddress());
        helper.setSubject("Payment Confirmation - Receipt #" + payment.getReceiptNumber());
        helper.setText(content, true);

        // Attach receipt PDF if available
        if (payment.getReceiptPath() != null) {
            helper.addAttachment("Receipt_" + payment.getReceiptNumber() + ".pdf",
                               new java.io.File(payment.getReceiptPath()));
        }

        mailSender.send(message);
    }

    public void sendPaymentReminderEmail(Event event) throws MessagingException {
        Context context = new Context(Locale.ENGLISH);
        context.setVariable("customerName", event.getCustomer().getFullName());
        context.setVariable("eventType", event.getEventType());
        context.setVariable("eventDateTime", event.getEventDateTime().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")));
        context.setVariable("outstandingBalance", event.getOutstandingBalance());
        context.setVariable("companyName", companyName);
        context.setVariable("companyEmail", companyEmail);

        String content = templateEngine.process("email/payment-reminder", context);

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        helper.setFrom(fromEmail);
        helper.setTo(event.getCustomer().getEmailAddress());
        helper.setSubject("Payment Reminder - " + event.getEventType());
        helper.setText(content, true);

        mailSender.send(message);
    }

    public void sendQuotationEmail(Quotation quotation) throws MessagingException {
        Context context = new Context(Locale.ENGLISH);
        context.setVariable("customerName", quotation.getCustomer().getFullName());
        context.setVariable("quotationNumber", quotation.getQuotationNumber());
        context.setVariable("finalAmount", quotation.getFinalAmount());
        context.setVariable("validUntil", quotation.getValidUntil().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
        context.setVariable("companyName", companyName);
        context.setVariable("companyEmail", companyEmail);

        String content = templateEngine.process("email/quotation", context);

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        helper.setFrom(fromEmail);
        helper.setTo(quotation.getCustomer().getEmailAddress());
        helper.setSubject("Quotation #" + quotation.getQuotationNumber() + " - " + companyName);
        helper.setText(content, true);

        // Attach quotation PDF
        if (quotation.getPdfPath() != null) {
            helper.addAttachment("Quotation_" + quotation.getQuotationNumber() + ".pdf",
                               new java.io.File(quotation.getPdfPath()));
        }

        mailSender.send(message);
    }

    public void sendEventStatusUpdateEmail(Event event) throws MessagingException {
        Context context = new Context(Locale.ENGLISH);
        context.setVariable("customerName", event.getCustomer().getFullName());
        context.setVariable("eventType", event.getEventType());
        context.setVariable("status", event.getStatus().toString());
        context.setVariable("eventDateTime", event.getEventDateTime().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")));
        context.setVariable("companyName", companyName);

        String content = templateEngine.process("email/status-update", context);

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        helper.setFrom(fromEmail);
        helper.setTo(event.getCustomer().getEmailAddress());
        helper.setSubject("Event Status Update - " + event.getEventType());
        helper.setText(content, true);

        mailSender.send(message);
    }
}
