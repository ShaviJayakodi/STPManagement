package com.STPManagement.repository;

import com.STPManagement.entity.StaffAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface StaffAssignmentRepository extends JpaRepository<StaffAssignment, Long> {

    List<StaffAssignment> findByStaffId(Long staffId);

    List<StaffAssignment> findByEventId(Long eventId);

    List<StaffAssignment> findByStatus(StaffAssignment.AssignmentStatus status);

    @Query("SELECT sa FROM StaffAssignment sa WHERE sa.event.eventDateTime BETWEEN :startDate AND :endDate")
    List<StaffAssignment> findAssignmentsBetweenDates(@Param("startDate") LocalDateTime startDate,
                                                     @Param("endDate") LocalDateTime endDate);

    @Query("SELECT sa FROM StaffAssignment sa WHERE sa.staff.id = :staffId AND DATE(sa.event.eventDateTime) = :eventDate")
    List<StaffAssignment> findByStaffIdAndEventDate(@Param("staffId") Long staffId,
                                                    @Param("eventDate") java.time.LocalDate eventDate);

    @Query("SELECT COUNT(sa) FROM StaffAssignment sa WHERE sa.staff.id = :staffId AND YEAR(sa.event.eventDateTime) = :year")
    Long countAssignmentsByStaffAndYear(@Param("staffId") Long staffId, @Param("year") int year);
}
