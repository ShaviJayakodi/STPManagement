package com.STPManagement.repository;

import com.STPManagement.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByCustomerId(String customerId);

    Optional<Customer> findByEmailAddress(String emailAddress);

    List<Customer> findByPrimaryContactContaining(String contact);

    @Query("SELECT c FROM Customer c WHERE " +
           "LOWER(c.fullName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "c.primaryContact LIKE CONCAT('%', :searchTerm, '%') OR " +
           "LOWER(c.emailAddress) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "c.customerId LIKE CONCAT('%', :searchTerm, '%')")
    Page<Customer> searchCustomers(@Param("searchTerm") String searchTerm, Pageable pageable);

    @Query("SELECT COUNT(c) FROM Customer c WHERE DATE(c.registrationDate) = CURRENT_DATE")
    Long countTodayRegistrations();

    @Query("SELECT c FROM Customer c ORDER BY c.registrationDate DESC")
    List<Customer> findRecentCustomers(Pageable pageable);
}
