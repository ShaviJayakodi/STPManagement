package com.STPManagement.controller;

import com.STPManagement.entity.Package;
import com.STPManagement.service.PackageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/packages")
@CrossOrigin(origins = "*")
public class PackageController {

    @Autowired
    private PackageService packageService;

    @GetMapping
    public ResponseEntity<List<Package>> getAllActivePackages() {
        List<Package> packages = packageService.getAllActivePackages();
        return ResponseEntity.ok(packages);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Package> getPackageById(@PathVariable Long id) {
        Optional<Package> pkg = packageService.getPackageById(id);
        return pkg.map(ResponseEntity::ok)
                  .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<Package>> getPackagesByCategory(@PathVariable String category) {
        List<Package> packages = packageService.getPackagesByCategory(category);
        return ResponseEntity.ok(packages);
    }

    @GetMapping("/category/{category}/subcategory/{subCategory}")
    public ResponseEntity<List<Package>> getPackagesByCategoryAndSubCategory(
            @PathVariable String category, @PathVariable String subCategory) {
        List<Package> packages = packageService.getPackagesByCategoryAndSubCategory(category, subCategory);
        return ResponseEntity.ok(packages);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> createPackage(@Valid @RequestBody Package pkg) {
        try {
            Package savedPackage = packageService.savePackage(pkg);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedPackage);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> updatePackage(@PathVariable Long id, @Valid @RequestBody Package pkg) {
        try {
            Package updatedPackage = packageService.updatePackage(id, pkg);
            return ResponseEntity.ok(updatedPackage);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> deactivatePackage(@PathVariable Long id) {
        try {
            packageService.deactivatePackage(id);
            return ResponseEntity.ok("Package deactivated successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> getDistinctCategories() {
        List<String> categories = packageService.getDistinctCategories();
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/categories/{category}/subcategories")
    public ResponseEntity<List<String>> getSubCategoriesByCategory(@PathVariable String category) {
        List<String> subCategories = packageService.getSubCategoriesByCategory(category);
        return ResponseEntity.ok(subCategories);
    }

    @GetMapping("/validate-discount")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<Boolean> validateDiscount(@RequestParam Long packageId,
                                                   @RequestParam java.math.BigDecimal discountPercent) {
        boolean isValid = packageService.isDiscountValid(packageId, discountPercent);
        return ResponseEntity.ok(isValid);
    }

    @PostMapping("/initialize-defaults")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> initializeDefaultPackages() {
        packageService.initializeDefaultPackages();
        return ResponseEntity.ok("Default packages initialized successfully");
    }
}
