package com.STPManagement.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "staff")
public class Staff {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Full name is required")
    @Column(name = "full_name", nullable = false)
    private String fullName;

    @NotBlank(message = "Contact details are required")
    @Column(name = "contact_details", nullable = false)
    private String contactDetails;

    @Email(message = "Invalid email format")
    @Column(name = "email_address")
    private String emailAddress;

    @NotBlank(message = "Role is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StaffRole role;

    @NotNull(message = "Hire date is required")
    @Column(name = "hire_date", nullable = false)
    private LocalDate hireDate;

    @Column(columnDefinition = "TEXT")
    private String skills;

    @Column(name = "availability_schedule", columnDefinition = "TEXT")
    private String availabilitySchedule;

    @Column(name = "rate_or_salary", precision = 10, scale = 2)
    private BigDecimal rateOrSalary;

    @Column(name = "emergency_contact", nullable = false)
    private String emergencyContact;

    @Column(name = "is_active", columnDefinition = "BOOLEAN DEFAULT TRUE")
    private Boolean isActive = true;

    @Column(name = "address", columnDefinition = "TEXT")
    private String address;

    @Column(name = "nic_number")
    private String nicNumber;

    @Column(name = "employee_id", unique = true)
    private String employeeId;

    @OneToMany(mappedBy = "staff", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<StaffAssignment> assignments;

    // Enum for Staff Roles
    public enum StaffRole {
        PHOTOGRAPHER("Photographer"),
        ASSISTANT_PHOTOGRAPHER("Assistant Photographer"),
        DRIVER("Driver"),
        EVENT_COORDINATOR("Event Coordinator"),
        ADMIN("Administrator"),
        MANAGER("Manager"),
        VIDEOGRAPHER("Videographer"),
        MAKEUP_ARTIST("Makeup Artist"),
        DECORATOR("Decorator");

        private final String displayName;

        StaffRole(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    // Constructors
    public Staff() {
        this.hireDate = LocalDate.now();
        this.employeeId = generateEmployeeId();
    }

    private String generateEmployeeId() {
        return "EMP" + System.currentTimeMillis();
    }

    // Business Logic Methods
    public boolean isAvailableForEvent(LocalDate eventDate) {
        // This would check against assignments and availability schedule
        // Implementation would depend on how you want to track availability
        return isActive && assignments.stream()
                .noneMatch(assignment -> assignment.getEvent().getEventDateTime().toLocalDate().equals(eventDate));
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getContactDetails() { return contactDetails; }
    public void setContactDetails(String contactDetails) { this.contactDetails = contactDetails; }

    public String getEmailAddress() { return emailAddress; }
    public void setEmailAddress(String emailAddress) { this.emailAddress = emailAddress; }

    public StaffRole getRole() { return role; }
    public void setRole(StaffRole role) { this.role = role; }

    public LocalDate getHireDate() { return hireDate; }
    public void setHireDate(LocalDate hireDate) { this.hireDate = hireDate; }

    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }

    public String getAvailabilitySchedule() { return availabilitySchedule; }
    public void setAvailabilitySchedule(String availabilitySchedule) { this.availabilitySchedule = availabilitySchedule; }

    public BigDecimal getRateOrSalary() { return rateOrSalary; }
    public void setRateOrSalary(BigDecimal rateOrSalary) { this.rateOrSalary = rateOrSalary; }

    public String getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getNicNumber() { return nicNumber; }
    public void setNicNumber(String nicNumber) { this.nicNumber = nicNumber; }

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public List<StaffAssignment> getAssignments() { return assignments; }
    public void setAssignments(List<StaffAssignment> assignments) { this.assignments = assignments; }
}
