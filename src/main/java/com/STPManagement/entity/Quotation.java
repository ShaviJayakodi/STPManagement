package com.STPManagement.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "quotations")
public class Quotation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id")
    private Event event;

    @Column(name = "quotation_number", unique = true)
    private String quotationNumber;

    @Column(name = "package_details", columnDefinition = "TEXT")
    private String packageDetails;

    @NotNull(message = "Total amount is required")
    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "discount_percent", precision = 5, scale = 2, columnDefinition = "DECIMAL(5,2) DEFAULT 0.00")
    private BigDecimal discountPercent = BigDecimal.ZERO;

    @Column(name = "final_amount", precision = 10, scale = 2)
    private BigDecimal finalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "VARCHAR(20) DEFAULT 'DRAFT'")
    private QuotationStatus status = QuotationStatus.DRAFT;

    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;

    @Column(name = "valid_until")
    private LocalDateTime validUntil;

    @Column(name = "sent_date")
    private LocalDateTime sentDate;

    @Column(name = "viewed_date")
    private LocalDateTime viewedDate;

    @Column(name = "accepted_date")
    private LocalDateTime acceptedDate;

    @Column(name = "pdf_path")
    private String pdfPath;

    @Column(name = "email_sent", columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean emailSent = false;

    @Column(name = "created_by")
    private String createdBy;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "terms_conditions", columnDefinition = "TEXT")
    private String termsConditions;

    // Enum for Quotation Status
    public enum QuotationStatus {
        DRAFT, SENT, VIEWED, ACCEPTED, REJECTED, EXPIRED, CONVERTED
    }

    // Constructors
    public Quotation() {
        this.createdDate = LocalDateTime.now();
        this.quotationNumber = generateQuotationNumber();
        this.validUntil = LocalDateTime.now().plusDays(30); // Default 30 days validity
    }

    private String generateQuotationNumber() {
        return "QUO" + System.currentTimeMillis();
    }

    @PreUpdate
    public void calculateFinalAmount() {
        if (totalAmount != null && discountPercent != null) {
            if (discountPercent.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal discountAmount = totalAmount.multiply(discountPercent.divide(new BigDecimal("100"), 2, java.math.RoundingMode.HALF_UP));
                this.finalAmount = totalAmount.subtract(discountAmount);
            } else {
                this.finalAmount = totalAmount;
            }
        }
    }

    @PrePersist
    public void prePersist() {
        calculateFinalAmount();
    }

    // Business Logic Methods
    public boolean isExpired() {
        return validUntil != null && LocalDateTime.now().isAfter(validUntil);
    }

    public boolean canBeConverted() {
        return status == QuotationStatus.ACCEPTED && !isExpired();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public Event getEvent() { return event; }
    public void setEvent(Event event) { this.event = event; }

    public String getQuotationNumber() { return quotationNumber; }
    public void setQuotationNumber(String quotationNumber) { this.quotationNumber = quotationNumber; }

    public String getPackageDetails() { return packageDetails; }
    public void setPackageDetails(String packageDetails) { this.packageDetails = packageDetails; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
        calculateFinalAmount();
    }

    public BigDecimal getDiscountPercent() { return discountPercent; }
    public void setDiscountPercent(BigDecimal discountPercent) {
        this.discountPercent = discountPercent;
        calculateFinalAmount();
    }

    public BigDecimal getFinalAmount() { return finalAmount; }
    public void setFinalAmount(BigDecimal finalAmount) { this.finalAmount = finalAmount; }

    public QuotationStatus getStatus() { return status; }
    public void setStatus(QuotationStatus status) { this.status = status; }

    public LocalDateTime getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDateTime createdDate) { this.createdDate = createdDate; }

    public LocalDateTime getValidUntil() { return validUntil; }
    public void setValidUntil(LocalDateTime validUntil) { this.validUntil = validUntil; }

    public LocalDateTime getSentDate() { return sentDate; }
    public void setSentDate(LocalDateTime sentDate) { this.sentDate = sentDate; }

    public LocalDateTime getViewedDate() { return viewedDate; }
    public void setViewedDate(LocalDateTime viewedDate) { this.viewedDate = viewedDate; }

    public LocalDateTime getAcceptedDate() { return acceptedDate; }
    public void setAcceptedDate(LocalDateTime acceptedDate) { this.acceptedDate = acceptedDate; }

    public String getPdfPath() { return pdfPath; }
    public void setPdfPath(String pdfPath) { this.pdfPath = pdfPath; }

    public Boolean getEmailSent() { return emailSent; }
    public void setEmailSent(Boolean emailSent) { this.emailSent = emailSent; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getTermsConditions() { return termsConditions; }
    public void setTermsConditions(String termsConditions) { this.termsConditions = termsConditions; }
}
