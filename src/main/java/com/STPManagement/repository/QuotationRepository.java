package com.STPManagement.repository;

import com.STPManagement.entity.Quotation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface QuotationRepository extends JpaRepository<Quotation, Long> {

    List<Quotation> findByCustomerId(Long customerId);

    List<Quotation> findByStatus(Quotation.QuotationStatus status);

    Optional<Quotation> findByQuotationNumber(String quotationNumber);

    @Query("SELECT q FROM Quotation q WHERE q.validUntil < :currentDate AND q.status NOT IN ('EXPIRED', 'CONVERTED', 'REJECTED')")
    List<Quotation> findExpiredQuotations(@Param("currentDate") LocalDateTime currentDate);

    @Query("SELECT q FROM Quotation q WHERE q.validUntil BETWEEN :startDate AND :endDate AND q.status = 'SENT'")
    List<Quotation> findQuotationsExpiringBetween(@Param("startDate") LocalDateTime startDate,
                                                  @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(q) FROM Quotation q WHERE q.status = 'CONVERTED' AND YEAR(q.acceptedDate) = :year")
    Long countConvertedQuotationsByYear(@Param("year") int year);

    List<Quotation> findByEmailSentFalse();
}
