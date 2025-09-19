package com.STPManagement.service;

import com.STPManagement.entity.Package;
import com.STPManagement.repository.PackageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PackageService {

    @Autowired
    private PackageRepository packageRepository;

    public List<Package> getAllActivePackages() {
        return packageRepository.findByIsActiveTrueOrderByCategory();
    }

    public Optional<Package> getPackageById(Long id) {
        return packageRepository.findById(id);
    }

    public List<Package> getPackagesByCategory(String category) {
        return packageRepository.findByCategoryAndIsActiveTrue(category);
    }

    public List<Package> getPackagesByCategoryAndSubCategory(String category, String subCategory) {
        return packageRepository.findByCategoryAndSubCategoryAndIsActiveTrue(category, subCategory);
    }

    public Package savePackage(Package pkg) {
        validatePackageData(pkg);
        return packageRepository.save(pkg);
    }

    public Package updatePackage(Long id, Package pkg) {
        Optional<Package> existingPackage = packageRepository.findById(id);
        if (existingPackage.isPresent()) {
            Package existing = existingPackage.get();
            existing.setCategory(pkg.getCategory());
            existing.setSubCategory(pkg.getSubCategory());
            existing.setPackageName(pkg.getPackageName());
            existing.setDescription(pkg.getDescription());
            existing.setBasePrice(pkg.getBasePrice());
            existing.setMinDiscount(pkg.getMinDiscount());
            existing.setMaxDiscount(pkg.getMaxDiscount());
            existing.setDetails(pkg.getDetails());
            existing.setTerms(pkg.getTerms());
            existing.setIsActive(pkg.getIsActive());

            validatePackageData(existing);
            return packageRepository.save(existing);
        }
        throw new RuntimeException("Package not found with id: " + id);
    }

    public void deactivatePackage(Long id) {
        Optional<Package> pkg = packageRepository.findById(id);
        if (pkg.isPresent()) {
            Package existing = pkg.get();
            existing.setIsActive(false);
            packageRepository.save(existing);
        } else {
            throw new RuntimeException("Package not found with id: " + id);
        }
    }

    public List<String> getDistinctCategories() {
        return packageRepository.findDistinctCategories();
    }

    public List<String> getSubCategoriesByCategory(String category) {
        return packageRepository.findDistinctSubCategoriesByCategory(category);
    }

    public boolean isDiscountValid(Long packageId, BigDecimal discountPercent) {
        Optional<Package> pkg = packageRepository.findById(packageId);
        if (pkg.isPresent()) {
            Package p = pkg.get();
            return discountPercent.compareTo(p.getMinDiscount()) >= 0 &&
                   discountPercent.compareTo(p.getMaxDiscount()) <= 0;
        }
        return false;
    }

    private void validatePackageData(Package pkg) {
        if (pkg.getMinDiscount().compareTo(pkg.getMaxDiscount()) > 0) {
            throw new RuntimeException("Minimum discount cannot be greater than maximum discount");
        }

        if (pkg.getBasePrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Base price must be greater than zero");
        }

        if (pkg.getMaxDiscount().compareTo(new BigDecimal("100")) > 0) {
            throw new RuntimeException("Maximum discount cannot exceed 100%");
        }
    }

    public void initializeDefaultPackages() {
        // Initialize default packages if none exist
        if (packageRepository.count() == 0) {
            createDefaultPhotographyPackages();
            createDefaultCarHirePackages();
        }
    }

    private void createDefaultPhotographyPackages() {
        // Wedding Photography Packages
        createPackage("Photography Services", "Wedding", "Bronze", "Basic wedding photography package", new BigDecimal("75000"), new BigDecimal("0"), new BigDecimal("10"));
        createPackage("Photography Services", "Wedding", "Silver", "Premium wedding photography package", new BigDecimal("125000"), new BigDecimal("0"), new BigDecimal("15"));
        createPackage("Photography Services", "Wedding", "Gold", "Luxury wedding photography package", new BigDecimal("200000"), new BigDecimal("5"), new BigDecimal("20"));

        // Homecoming Photography Packages
        createPackage("Photography Services", "Homecoming", "Bronze", "Basic homecoming photography", new BigDecimal("50000"), new BigDecimal("0"), new BigDecimal("10"));
        createPackage("Photography Services", "Homecoming", "Silver", "Premium homecoming photography", new BigDecimal("85000"), new BigDecimal("0"), new BigDecimal("15"));
        createPackage("Photography Services", "Homecoming", "Gold", "Luxury homecoming photography", new BigDecimal("120000"), new BigDecimal("5"), new BigDecimal("20"));

        // Event Photography Packages
        createPackage("Photography Services", "Events", "Bronze", "Basic event photography", new BigDecimal("35000"), new BigDecimal("0"), new BigDecimal("10"));
        createPackage("Photography Services", "Events", "Silver", "Premium event photography", new BigDecimal("60000"), new BigDecimal("0"), new BigDecimal("15"));
        createPackage("Photography Services", "Events", "Gold", "Luxury event photography", new BigDecimal("90000"), new BigDecimal("5"), new BigDecimal("20"));
    }

    private void createDefaultCarHirePackages() {
        // Wedding Car Hire Packages
        createPackage("Wedding Car Hire Services", "Luxury Cars", "Bronze", "Standard luxury car hire", new BigDecimal("25000"), new BigDecimal("0"), new BigDecimal("10"));
        createPackage("Wedding Car Hire Services", "Luxury Cars", "Silver", "Premium luxury car hire", new BigDecimal("40000"), new BigDecimal("0"), new BigDecimal("15"));
        createPackage("Wedding Car Hire Services", "Luxury Cars", "Gold", "VIP luxury car hire", new BigDecimal("60000"), new BigDecimal("5"), new BigDecimal("20"));
    }

    private void createPackage(String category, String subCategory, String packageName, String description, BigDecimal basePrice, BigDecimal minDiscount, BigDecimal maxDiscount) {
        Package pkg = new Package();
        pkg.setCategory(category);
        pkg.setSubCategory(subCategory);
        pkg.setPackageName(packageName);
        pkg.setDescription(description);
        pkg.setBasePrice(basePrice);
        pkg.setMinDiscount(minDiscount);
        pkg.setMaxDiscount(maxDiscount);
        pkg.setIsActive(true);
        packageRepository.save(pkg);
    }
}
