package com.STPManagement.controller;

import com.STPManagement.entity.Staff;
import com.STPManagement.entity.StaffAssignment;
import com.STPManagement.service.StaffService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/staff")
@CrossOrigin(origins = "*")
public class StaffController {

    @Autowired
    private StaffService staffService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<Staff>> getAllActiveStaff() {
        List<Staff> staff = staffService.getAllActiveStaff();
        return ResponseEntity.ok(staff);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Staff> getStaffById(@PathVariable Long id) {
        Optional<Staff> staff = staffService.getStaffById(id);
        return staff.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Staff> getStaffByEmployeeId(@PathVariable String employeeId) {
        Optional<Staff> staff = staffService.getStaffByEmployeeId(employeeId);
        return staff.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/role/{role}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<Staff>> getStaffByRole(@PathVariable Staff.StaffRole role) {
        List<Staff> staff = staffService.getStaffByRole(role);
        return ResponseEntity.ok(staff);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> createStaff(@Valid @RequestBody Staff staff) {
        try {
            Staff savedStaff = staffService.createStaff(staff);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedStaff);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> updateStaff(@PathVariable Long id, @Valid @RequestBody Staff staff) {
        try {
            Staff updatedStaff = staffService.updateStaff(id, staff);
            return ResponseEntity.ok(updatedStaff);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> deactivateStaff(@PathVariable Long id) {
        try {
            staffService.deactivateStaff(id);
            return ResponseEntity.ok("Staff member deactivated successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/available/{eventDate}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<List<Staff>> getAvailableStaffForDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate eventDate) {
        List<Staff> staff = staffService.getAvailableStaffForDate(eventDate);
        return ResponseEntity.ok(staff);
    }

    @GetMapping("/available/{role}/{eventDate}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<List<Staff>> getAvailableStaffByRoleForDate(
            @PathVariable Staff.StaffRole role,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate eventDate) {
        List<Staff> staff = staffService.getAvailableStaffByRoleForDate(role, eventDate);
        return ResponseEntity.ok(staff);
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<Staff>> searchStaff(@RequestParam String searchTerm) {
        List<Staff> staff = staffService.searchStaff(searchTerm);
        return ResponseEntity.ok(staff);
    }

    @GetMapping("/{id}/availability/{eventDate}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<Boolean> checkStaffAvailability(
            @PathVariable Long id,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate eventDate) {
        boolean isAvailable = staffService.isStaffAvailable(id, eventDate);
        return ResponseEntity.ok(isAvailable);
    }

    @GetMapping("/{id}/assignments")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<StaffAssignment>> getStaffAssignments(@PathVariable Long id) {
        List<StaffAssignment> assignments = staffService.getStaffAssignments(id);
        return ResponseEntity.ok(assignments);
    }

    @GetMapping("/{id}/assignment-count/{year}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Long> getStaffAssignmentCount(@PathVariable Long id, @PathVariable int year) {
        Long count = staffService.getStaffAssignmentCount(id, year);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/check-email")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Boolean> checkEmailExists(@RequestParam String email) {
        boolean exists = staffService.isEmailExists(email);
        return ResponseEntity.ok(exists);
    }

    @GetMapping("/check-employee-id")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Boolean> checkEmployeeIdExists(@RequestParam String employeeId) {
        boolean exists = staffService.isEmployeeIdExists(employeeId);
        return ResponseEntity.ok(exists);
    }
}
