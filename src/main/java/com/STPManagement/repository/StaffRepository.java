package com.STPManagement.repository;

import com.STPManagement.entity.Staff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface StaffRepository extends JpaRepository<Staff, Long> {

    List<Staff> findByRole(Staff.StaffRole role);

    List<Staff> findByIsActiveTrue();

    Optional<Staff> findByEmployeeId(String employeeId);

    Optional<Staff> findByEmailAddress(String emailAddress);

    @Query("SELECT s FROM Staff s WHERE s.isActive = true AND s.id NOT IN " +
           "(SELECT sa.staff.id FROM StaffAssignment sa WHERE DATE(sa.event.eventDateTime) = :eventDate)")
    List<Staff> findAvailableStaffForDate(@Param("eventDate") LocalDate eventDate);

    @Query("SELECT s FROM Staff s WHERE s.role = :role AND s.isActive = true AND s.id NOT IN " +
           "(SELECT sa.staff.id FROM StaffAssignment sa WHERE DATE(sa.event.eventDateTime) = :eventDate)")
    List<Staff> findAvailableStaffByRoleForDate(@Param("role") Staff.StaffRole role,
                                               @Param("eventDate") LocalDate eventDate);

    @Query("SELECT s FROM Staff s WHERE " +
           "LOWER(s.fullName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "s.contactDetails LIKE CONCAT('%', :searchTerm, '%') OR " +
           "s.employeeId LIKE CONCAT('%', :searchTerm, '%')")
    List<Staff> searchStaff(@Param("searchTerm") String searchTerm);
}
