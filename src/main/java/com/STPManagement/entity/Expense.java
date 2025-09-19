package com.STPManagement.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "expenses")
public class Expense {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Expense category is required")
    @Column(nullable = false)
    private String category; // Equipment, Transportation, Marketing, etc.

    @NotBlank(message = "Expense description is required")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "expense_date_time", nullable = false)
    private LocalDateTime expenseDateTime;

    @Column(name = "receipt_reference")
    private String receiptReference;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id")
    private Event event;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false)
    private PaymentMethod paymentMethod;

    @Column(name = "vendor_info")
    private String vendorInfo;

    @Column(name = "receipt_file_path")
    private String receiptFilePath;

    @Column(name = "created_by")
    private String createdBy;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "is_reimbursable", columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean isReimbursable = false;

    @Column(name = "reimbursed", columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean reimbursed = false;

    // Enum for Payment Methods
    public enum PaymentMethod {
        CASH, CARD, BANK_TRANSFER, CHEQUE, PETTY_CASH
    }

    // Constructors
    public Expense() {
        this.expenseDateTime = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public LocalDateTime getExpenseDateTime() { return expenseDateTime; }
    public void setExpenseDateTime(LocalDateTime expenseDateTime) { this.expenseDateTime = expenseDateTime; }

    public String getReceiptReference() { return receiptReference; }
    public void setReceiptReference(String receiptReference) { this.receiptReference = receiptReference; }

    public Event getEvent() { return event; }
    public void setEvent(Event event) { this.event = event; }

    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getVendorInfo() { return vendorInfo; }
    public void setVendorInfo(String vendorInfo) { this.vendorInfo = vendorInfo; }

    public String getReceiptFilePath() { return receiptFilePath; }
    public void setReceiptFilePath(String receiptFilePath) { this.receiptFilePath = receiptFilePath; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Boolean getIsReimbursable() { return isReimbursable; }
    public void setIsReimbursable(Boolean isReimbursable) { this.isReimbursable = isReimbursable; }

    public Boolean getReimbursed() { return reimbursed; }
    public void setReimbursed(Boolean reimbursed) { this.reimbursed = reimbursed; }
}
