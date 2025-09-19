package com.STPManagement.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "packages")
public class Package {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Category is required")
    @Column(nullable = false)
    private String category; // Photography Services, Wedding Car Hire Services

    @Column(name = "sub_category")
    private String subCategory; // Wedding, Homecoming, Events

    @NotBlank(message = "Package name is required")
    @Column(name = "package_name", nullable = false)
    private String packageName; // Bronze, Silver, Gold

    @Column(columnDefinition = "TEXT")
    private String description;

    @NotNull(message = "Base price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Base price must be greater than 0")
    @Column(name = "base_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal basePrice;

    @DecimalMin(value = "0.0", message = "Minimum discount cannot be negative")
    @DecimalMax(value = "100.0", message = "Minimum discount cannot exceed 100%")
    @Column(name = "min_discount", precision = 5, scale = 2, columnDefinition = "DECIMAL(5,2) DEFAULT 0.00")
    private BigDecimal minDiscount = BigDecimal.ZERO;

    @DecimalMin(value = "0.0", message = "Maximum discount cannot be negative")
    @DecimalMax(value = "100.0", message = "Maximum discount cannot exceed 100%")
    @Column(name = "max_discount", precision = 5, scale = 2, columnDefinition = "DECIMAL(5,2) DEFAULT 0.00")
    private BigDecimal maxDiscount = BigDecimal.ZERO;

    @Column(columnDefinition = "TEXT")
    private String details;

    @Column(columnDefinition = "TEXT")
    private String terms;

    @Column(name = "is_active", columnDefinition = "BOOLEAN DEFAULT TRUE")
    private Boolean isActive = true;

    @OneToMany(mappedBy = "selectedPackage", fetch = FetchType.LAZY)
    private List<Event> events;

    // Constructors
    public Package() {}

    public Package(String category, String subCategory, String packageName,
                  String description, BigDecimal basePrice) {
        this.category = category;
        this.subCategory = subCategory;
        this.packageName = packageName;
        this.description = description;
        this.basePrice = basePrice;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getSubCategory() { return subCategory; }
    public void setSubCategory(String subCategory) { this.subCategory = subCategory; }

    public String getPackageName() { return packageName; }
    public void setPackageName(String packageName) { this.packageName = packageName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getBasePrice() { return basePrice; }
    public void setBasePrice(BigDecimal basePrice) { this.basePrice = basePrice; }

    public BigDecimal getMinDiscount() { return minDiscount; }
    public void setMinDiscount(BigDecimal minDiscount) { this.minDiscount = minDiscount; }

    public BigDecimal getMaxDiscount() { return maxDiscount; }
    public void setMaxDiscount(BigDecimal maxDiscount) { this.maxDiscount = maxDiscount; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public String getTerms() { return terms; }
    public void setTerms(String terms) { this.terms = terms; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public List<Event> getEvents() { return events; }
    public void setEvents(List<Event> events) { this.events = events; }
}
