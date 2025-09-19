package com.STPManagement.service;

import com.STPManagement.entity.Staff;
import com.STPManagement.entity.StaffAssignment;
import com.STPManagement.repository.StaffRepository;
import com.STPManagement.repository.StaffAssignmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class StaffService {

    @Autowired
    private StaffRepository staffRepository;

    @Autowired
    private StaffAssignmentRepository staffAssignmentRepository;

    public List<Staff> getAllActiveStaff() {
        return staffRepository.findByIsActiveTrue();
    }

    public Optional<Staff> getStaffById(Long id) {
        return staffRepository.findById(id);
    }

    public Optional<Staff> getStaffByEmployeeId(String employeeId) {
        return staffRepository.findByEmployeeId(employeeId);
    }

    public List<Staff> getStaffByRole(Staff.StaffRole role) {
        return staffRepository.findByRole(role);
    }

    public Staff createStaff(Staff staff) {
        // Check if email already exists
        if (staff.getEmailAddress() != null &&
            staffRepository.findByEmailAddress(staff.getEmailAddress()).isPresent()) {
            throw new RuntimeException("Staff member with this email already exists");
        }

        return staffRepository.save(staff);
    }

    public Staff updateStaff(Long id, Staff staff) {
        Optional<Staff> existingStaff = staffRepository.findById(id);
        if (existingStaff.isPresent()) {
            Staff existing = existingStaff.get();
            existing.setFullName(staff.getFullName());
            existing.setContactDetails(staff.getContactDetails());
            existing.setEmailAddress(staff.getEmailAddress());
            existing.setRole(staff.getRole());
            existing.setSkills(staff.getSkills());
            existing.setAvailabilitySchedule(staff.getAvailabilitySchedule());
            existing.setRateOrSalary(staff.getRateOrSalary());
            existing.setEmergencyContact(staff.getEmergencyContact());
            existing.setAddress(staff.getAddress());
            existing.setNicNumber(staff.getNicNumber());
            existing.setIsActive(staff.getIsActive());

            return staffRepository.save(existing);
        }
        throw new RuntimeException("Staff member not found with id: " + id);
    }

    public void deactivateStaff(Long id) {
        Optional<Staff> staff = staffRepository.findById(id);
        if (staff.isPresent()) {
            Staff s = staff.get();
            s.setIsActive(false);
            staffRepository.save(s);
        } else {
            throw new RuntimeException("Staff member not found with id: " + id);
        }
    }

    public List<Staff> getAvailableStaffForDate(LocalDate eventDate) {
        return staffRepository.findAvailableStaffForDate(eventDate);
    }

    public List<Staff> getAvailableStaffByRoleForDate(Staff.StaffRole role, LocalDate eventDate) {
        return staffRepository.findAvailableStaffByRoleForDate(role, eventDate);
    }

    public List<Staff> searchStaff(String searchTerm) {
        return staffRepository.searchStaff(searchTerm);
    }

    public boolean isStaffAvailable(Long staffId, LocalDate eventDate) {
        List<StaffAssignment> assignments = staffAssignmentRepository.findByStaffIdAndEventDate(staffId, eventDate);
        return assignments.isEmpty();
    }

    public Long getStaffAssignmentCount(Long staffId, int year) {
        return staffAssignmentRepository.countAssignmentsByStaffAndYear(staffId, year);
    }

    public List<StaffAssignment> getStaffAssignments(Long staffId) {
        return staffAssignmentRepository.findByStaffId(staffId);
    }

    public void validateStaffForRole(Long staffId, Staff.StaffRole requiredRole) {
        Optional<Staff> staff = staffRepository.findById(staffId);
        if (!staff.isPresent()) {
            throw new RuntimeException("Staff member not found");
        }

        Staff s = staff.get();
        if (!s.getIsActive()) {
            throw new RuntimeException("Staff member is inactive");
        }

        if (s.getRole() != requiredRole) {
            throw new RuntimeException("Staff member role does not match required role");
        }
    }

    public boolean isEmailExists(String email) {
        return staffRepository.findByEmailAddress(email).isPresent();
    }

    public boolean isEmployeeIdExists(String employeeId) {
        return staffRepository.findByEmployeeId(employeeId).isPresent();
    }
}
