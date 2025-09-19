package com.STPManagement.repository;

import com.STPManagement.entity.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findByCustomerId(Long customerId);

    List<Event> findByStatus(Event.EventStatus status);

    @Query("SELECT e FROM Event e WHERE e.eventDateTime BETWEEN :startDate AND :endDate")
    List<Event> findEventsBetweenDates(@Param("startDate") LocalDateTime startDate,
                                      @Param("endDate") LocalDateTime endDate);

    @Query("SELECT e FROM Event e WHERE e.eventDateTime >= :startDate AND e.eventDateTime < :endDate AND e.status = :status")
    List<Event> findUpcomingEventsByStatus(@Param("startDate") LocalDateTime startDate,
                                          @Param("endDate") LocalDateTime endDate,
                                          @Param("status") Event.EventStatus status);

    @Query("SELECT e FROM Event e WHERE e.outstandingBalance > 0")
    List<Event> findEventsWithOutstandingBalance();

    @Query("SELECT SUM(e.finalAmount) FROM Event e WHERE e.status = 'COMPLETED' AND YEAR(e.eventDateTime) = :year")
    BigDecimal calculateYearlyRevenue(@Param("year") int year);

    @Query("SELECT COUNT(e) FROM Event e WHERE DATE(e.eventDateTime) = CURRENT_DATE")
    Long countTodayEvents();

    Page<Event> findByEventTypeContainingIgnoreCaseOrCoupleNamesContainingIgnoreCaseOrVenueContainingIgnoreCase(
            String eventType, String coupleNames, String venue, Pageable pageable);
}
