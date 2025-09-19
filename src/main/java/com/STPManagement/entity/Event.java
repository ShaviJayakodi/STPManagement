package com.STPManagement.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "events")
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Event type is required")
    @Column(name = "event_type", nullable = false)
    private String eventType; // Photography Services, Wedding Car Hire Services

    @Column(name = "sub_category")
    private String subCategory; // Wedding, Homecoming, Events

    @Column(name = "event_sub_type")
    private String eventSubType; // Birthday, Opening, Campaign, Other (for Events category)

    @Column(name = "couple_names")
    private String coupleNames; // For Wedding and Homecoming

    @NotNull(message = "Event date and time is required")
    @Column(name = "event_date_time", nullable = false)
    private LocalDateTime eventDateTime;

    @Column(name = "agenda_pdf_path")
    private String agendaPdfPath;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "package_id")
    private Package selectedPackage;

    @Column(name = "base_amount", precision = 10, scale = 2)
    private BigDecimal baseAmount;

    @Column(name = "discount_percent", precision = 5, scale = 2, columnDefinition = "DECIMAL(5,2) DEFAULT 0.00")
    private BigDecimal discountPercent = BigDecimal.ZERO;

    @Column(name = "final_amount", precision = 10, scale = 2)
    private BigDecimal finalAmount;

    @Column(name = "advance_payment", precision = 10, scale = 2, columnDefinition = "DECIMAL(10,2) DEFAULT 0.00")
    private BigDecimal advancePayment = BigDecimal.ZERO;

    @Column(name = "outstanding_balance", precision = 10, scale = 2)
    private BigDecimal outstandingBalance;

    @NotBlank(message = "Venue is required")
    @Column(nullable = false)
    private String venue;

    @Column(name = "salon_name")
    private String salonName;

    @Column(name = "special_requirements", columnDefinition = "TEXT")
    private String specialRequirements;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "VARCHAR(20) DEFAULT 'INQUIRY'")
    private EventStatus status = EventStatus.INQUIRY;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;

    @Column(name = "updated_date")
    private LocalDateTime updatedDate;

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Payment> payments;

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Expense> expenses;

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<StaffAssignment> staffAssignments;

    // Enum for Event Status
    public enum EventStatus {
        INQUIRY, BOOKED, IN_PROGRESS, COMPLETED, CANCELLED
    }

    // Constructors
    public Event() {
        this.createdDate = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedDate = LocalDateTime.now();
        calculateOutstandingBalance();
    }

    @PrePersist
    public void prePersist() {
        if (this.createdDate == null) {
            this.createdDate = LocalDateTime.now();
        }
        calculateAmounts();
    }

    // Business Logic Methods
    public void calculateAmounts() {
        if (selectedPackage != null && selectedPackage.getBasePrice() != null) {
            this.baseAmount = selectedPackage.getBasePrice();

            if (discountPercent != null && discountPercent.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal discountAmount = baseAmount.multiply(discountPercent.divide(new BigDecimal("100"), 2, java.math.RoundingMode.HALF_UP));
                this.finalAmount = baseAmount.subtract(discountAmount);
            } else {
                this.finalAmount = baseAmount;
            }

            calculateOutstandingBalance();
        }
    }

    public void calculateOutstandingBalance() {
        if (finalAmount != null && advancePayment != null) {
            this.outstandingBalance = finalAmount.subtract(advancePayment);
        }
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public String getSubCategory() { return subCategory; }
    public void setSubCategory(String subCategory) { this.subCategory = subCategory; }

    public String getEventSubType() { return eventSubType; }
    public void setEventSubType(String eventSubType) { this.eventSubType = eventSubType; }

    public String getCoupleNames() { return coupleNames; }
    public void setCoupleNames(String coupleNames) { this.coupleNames = coupleNames; }

    public LocalDateTime getEventDateTime() { return eventDateTime; }
    public void setEventDateTime(LocalDateTime eventDateTime) { this.eventDateTime = eventDateTime; }

    public String getAgendaPdfPath() { return agendaPdfPath; }
    public void setAgendaPdfPath(String agendaPdfPath) { this.agendaPdfPath = agendaPdfPath; }

    public Package getSelectedPackage() { return selectedPackage; }
    public void setSelectedPackage(Package selectedPackage) {
        this.selectedPackage = selectedPackage;
        calculateAmounts();
    }

    public BigDecimal getBaseAmount() { return baseAmount; }
    public void setBaseAmount(BigDecimal baseAmount) { this.baseAmount = baseAmount; }

    public BigDecimal getDiscountPercent() { return discountPercent; }
    public void setDiscountPercent(BigDecimal discountPercent) {
        this.discountPercent = discountPercent;
        calculateAmounts();
    }

    public BigDecimal getFinalAmount() { return finalAmount; }
    public void setFinalAmount(BigDecimal finalAmount) { this.finalAmount = finalAmount; }

    public BigDecimal getAdvancePayment() { return advancePayment; }
    public void setAdvancePayment(BigDecimal advancePayment) {
        this.advancePayment = advancePayment;
        calculateOutstandingBalance();
    }

    public BigDecimal getOutstandingBalance() { return outstandingBalance; }
    public void setOutstandingBalance(BigDecimal outstandingBalance) { this.outstandingBalance = outstandingBalance; }

    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }

    public String getSalonName() { return salonName; }
    public void setSalonName(String salonName) { this.salonName = salonName; }

    public String getSpecialRequirements() { return specialRequirements; }
    public void setSpecialRequirements(String specialRequirements) { this.specialRequirements = specialRequirements; }

    public EventStatus getStatus() { return status; }
    public void setStatus(EventStatus status) { this.status = status; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public LocalDateTime getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDateTime createdDate) { this.createdDate = createdDate; }

    public LocalDateTime getUpdatedDate() { return updatedDate; }
    public void setUpdatedDate(LocalDateTime updatedDate) { this.updatedDate = updatedDate; }

    public List<Payment> getPayments() { return payments; }
    public void setPayments(List<Payment> payments) { this.payments = payments; }

    public List<Expense> getExpenses() { return expenses; }
    public void setExpenses(List<Expense> expenses) { this.expenses = expenses; }

    public List<StaffAssignment> getStaffAssignments() { return staffAssignments; }
    public void setStaffAssignments(List<StaffAssignment> staffAssignments) { this.staffAssignments = staffAssignments; }
}
