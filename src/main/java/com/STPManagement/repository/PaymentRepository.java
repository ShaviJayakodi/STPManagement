package com.STPManagement.repository;

import com.STPManagement.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByEventId(Long eventId);

    Optional<Payment> findByReceiptNumber(String receiptNumber);

    @Query("SELECT p FROM Payment p WHERE p.paymentDateTime BETWEEN :startDate AND :endDate")
    List<Payment> findPaymentsBetweenDates(@Param("startDate") LocalDateTime startDate,
                                          @Param("endDate") LocalDateTime endDate);

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE DATE(p.paymentDateTime) = CURRENT_DATE")
    BigDecimal getTodayTotalPayments();

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.paymentDateTime BETWEEN :startDate AND :endDate")
    BigDecimal getTotalPaymentsBetweenDates(@Param("startDate") LocalDateTime startDate,
                                           @Param("endDate") LocalDateTime endDate);

    List<Payment> findByEmailSentFalse();

    @Query("SELECT p FROM Payment p JOIN p.event e WHERE e.customer.id = :customerId ORDER BY p.paymentDateTime DESC")
    List<Payment> findByCustomerId(@Param("customerId") Long customerId);
}
