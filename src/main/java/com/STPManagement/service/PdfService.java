package com.STPManagement.service;

import com.STPManagement.entity.*;
import com.itextpdf.html2pdf.HtmlConverter;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
public class PdfService {

    @Autowired
    private TemplateEngine templateEngine;

    @Value("${app.file.upload-dir}")
    private String uploadDir;

    @Value("${app.company.name}")
    private String companyName;

    @Value("${app.company.email}")
    private String companyEmail;

    @Value("${app.company.phone}")
    private String companyPhone;

    public String generatePaymentReceipt(Payment payment) throws IOException {
        Context context = new Context(Locale.ENGLISH);
        context.setVariable("companyName", companyName);
        context.setVariable("companyEmail", companyEmail);
        context.setVariable("companyPhone", companyPhone);
        context.setVariable("receiptNumber", payment.getReceiptNumber());
        context.setVariable("customerName", payment.getEvent().getCustomer().getFullName());
        context.setVariable("customerContact", payment.getEvent().getCustomer().getPrimaryContact());
        context.setVariable("eventType", payment.getEvent().getEventType());
        context.setVariable("eventDateTime", payment.getEvent().getEventDateTime().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")));
        context.setVariable("paymentAmount", payment.getAmount());
        context.setVariable("paymentMethod", payment.getMethod().toString());
        context.setVariable("paymentDate", payment.getPaymentDateTime().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")));
        context.setVariable("referenceNumber", payment.getReferenceNumber());
        context.setVariable("finalAmount", payment.getEvent().getFinalAmount());
        context.setVariable("totalPaid", payment.getEvent().getAdvancePayment());
        context.setVariable("outstandingBalance", payment.getEvent().getOutstandingBalance());

        String html = templateEngine.process("pdf/payment-receipt", context);

        // Create directory if it doesn't exist
        Path uploadPath = Paths.get(uploadDir, "receipts");
        Files.createDirectories(uploadPath);

        String fileName = "Receipt_" + payment.getReceiptNumber() + ".pdf";
        String filePath = uploadPath.resolve(fileName).toString();

        try (FileOutputStream fos = new FileOutputStream(filePath)) {
            HtmlConverter.convertToPdf(html, fos);
        }

        return filePath;
    }

    public String generateQuotationPdf(Quotation quotation) throws IOException {
        Context context = new Context(Locale.ENGLISH);
        context.setVariable("companyName", companyName);
        context.setVariable("companyEmail", companyEmail);
        context.setVariable("companyPhone", companyPhone);
        context.setVariable("quotationNumber", quotation.getQuotationNumber());
        context.setVariable("customerName", quotation.getCustomer().getFullName());
        context.setVariable("customerEmail", quotation.getCustomer().getEmailAddress());
        context.setVariable("customerContact", quotation.getCustomer().getPrimaryContact());
        context.setVariable("customerAddress", quotation.getCustomer().getCompleteAddress());
        context.setVariable("createdDate", quotation.getCreatedDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
        context.setVariable("validUntil", quotation.getValidUntil().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
        context.setVariable("packageDetails", quotation.getPackageDetails());
        context.setVariable("totalAmount", quotation.getTotalAmount());
        context.setVariable("discountPercent", quotation.getDiscountPercent());
        context.setVariable("finalAmount", quotation.getFinalAmount());
        context.setVariable("termsConditions", quotation.getTermsConditions());
        context.setVariable("notes", quotation.getNotes());

        String html = templateEngine.process("pdf/quotation", context);

        // Create directory if it doesn't exist
        Path uploadPath = Paths.get(uploadDir, "quotations");
        Files.createDirectories(uploadPath);

        String fileName = "Quotation_" + quotation.getQuotationNumber() + ".pdf";
        String filePath = uploadPath.resolve(fileName).toString();

        try (FileOutputStream fos = new FileOutputStream(filePath)) {
            HtmlConverter.convertToPdf(html, fos);
        }

        return filePath;
    }

    public byte[] generateEventReport(Event event) throws IOException {
        Context context = new Context(Locale.ENGLISH);
        context.setVariable("companyName", companyName);
        context.setVariable("event", event);
        context.setVariable("customer", event.getCustomer());
        context.setVariable("generatedDate", java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")));

        String html = templateEngine.process("pdf/event-report", context);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        HtmlConverter.convertToPdf(html, outputStream);
        return outputStream.toByteArray();
    }

    public byte[] generateFinancialReport(String reportType, Object reportData) throws IOException {
        Context context = new Context(Locale.ENGLISH);
        context.setVariable("companyName", companyName);
        context.setVariable("reportType", reportType);
        context.setVariable("reportData", reportData);
        context.setVariable("generatedDate", java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")));

        String html = templateEngine.process("pdf/financial-report", context);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        HtmlConverter.convertToPdf(html, outputStream);
        return outputStream.toByteArray();
    }

    public byte[] generateCustomerReport(Customer customer) throws IOException {
        Context context = new Context(Locale.ENGLISH);
        context.setVariable("companyName", companyName);
        context.setVariable("customer", customer);
        context.setVariable("generatedDate", java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")));

        String html = templateEngine.process("pdf/customer-report", context);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        HtmlConverter.convertToPdf(html, outputStream);
        return outputStream.toByteArray();
    }

    // Simple PDF generation without HTML template (fallback method)
    public byte[] generateSimplePdf(String title, String content) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        try (PdfWriter writer = new PdfWriter(outputStream);
             PdfDocument pdf = new PdfDocument(writer);
             Document document = new Document(pdf)) {

            document.add(new Paragraph(title).setBold().setFontSize(16));
            document.add(new Paragraph(content));

        }

        return outputStream.toByteArray();
    }
}
