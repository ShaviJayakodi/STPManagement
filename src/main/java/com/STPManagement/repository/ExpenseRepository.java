package com.STPManagement.repository;

import com.STPManagement.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByCategory(String category);

    List<Expense> findByEventId(Long eventId);

    @Query("SELECT e FROM Expense e WHERE e.expenseDateTime BETWEEN :startDate AND :endDate")
    List<Expense> findExpensesBetweenDates(@Param("startDate") LocalDateTime startDate,
                                          @Param("endDate") LocalDateTime endDate);

    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.expenseDateTime BETWEEN :startDate AND :endDate")
    BigDecimal getTotalExpensesBetweenDates(@Param("startDate") LocalDateTime startDate,
                                           @Param("endDate") LocalDateTime endDate);

    @Query("SELECT e.category, SUM(e.amount) FROM Expense e WHERE YEAR(e.expenseDateTime) = :year GROUP BY e.category")
    List<Object[]> getExpensesByCategory(@Param("year") int year);

    List<Expense> findByIsReimbursableTrueAndReimbursedFalse();

    @Query("SELECT DISTINCT e.category FROM Expense e")
    List<String> findDistinctCategories();
}
