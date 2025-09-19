package com.STPManagement.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "customers")
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Full name is required")
    @Size(max = 100)
    @Column(name = "full_name", nullable = false)
    private String fullName;

    @NotBlank(message = "Primary contact is required")
    @Size(max = 20)
    @Column(name = "primary_contact", nullable = false)
    private String primaryContact;

    @NotBlank(message = "Email address is required")
    @Email(message = "Invalid email format")
    @Size(max = 100)
    @Column(name = "email_address", nullable = false, unique = true)
    private String emailAddress;

    @Size(max = 20)
    @Column(name = "whatsapp_number")
    private String whatsappNumber;

    @NotBlank(message = "Complete address is required")
    @Column(name = "complete_address", nullable = false, columnDefinition = "TEXT")
    private String completeAddress;

    @Column(name = "registration_date", nullable = false)
    private LocalDateTime registrationDate;

    @Column(name = "customer_id", unique = true)
    private String customerId;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Event> events;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Quotation> quotations;

    // Constructors
    public Customer() {
        this.registrationDate = LocalDateTime.now();
        this.customerId = generateCustomerId();
    }

    private String generateCustomerId() {
        return "CUST" + System.currentTimeMillis();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPrimaryContact() { return primaryContact; }
    public void setPrimaryContact(String primaryContact) { this.primaryContact = primaryContact; }

    public String getEmailAddress() { return emailAddress; }
    public void setEmailAddress(String emailAddress) { this.emailAddress = emailAddress; }

    public String getWhatsappNumber() { return whatsappNumber; }
    public void setWhatsappNumber(String whatsappNumber) { this.whatsappNumber = whatsappNumber; }

    public String getCompleteAddress() { return completeAddress; }
    public void setCompleteAddress(String completeAddress) { this.completeAddress = completeAddress; }

    public LocalDateTime getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(LocalDateTime registrationDate) { this.registrationDate = registrationDate; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public List<Event> getEvents() { return events; }
    public void setEvents(List<Event> events) { this.events = events; }

    public List<Quotation> getQuotations() { return quotations; }
    public void setQuotations(List<Quotation> quotations) { this.quotations = quotations; }
}
