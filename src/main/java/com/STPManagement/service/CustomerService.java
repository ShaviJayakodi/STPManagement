package com.STPManagement.service;

import com.STPManagement.entity.Customer;
import com.STPManagement.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private EmailService emailService;

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Optional<Customer> getCustomerById(Long id) {
        return customerRepository.findById(id);
    }

    public Optional<Customer> getCustomerByCustomerId(String customerId) {
        return customerRepository.findByCustomerId(customerId);
    }

    public Customer saveCustomer(Customer customer) {
        // Check if email already exists
        if (customer.getId() == null && customerRepository.findByEmailAddress(customer.getEmailAddress()).isPresent()) {
            throw new RuntimeException("Customer with this email already exists");
        }

        Customer savedCustomer = customerRepository.save(customer);

        // Send welcome email
        try {
            emailService.sendWelcomeEmail(savedCustomer);
        } catch (Exception e) {
            // Log error but don't fail the transaction
            System.err.println("Failed to send welcome email: " + e.getMessage());
        }

        return savedCustomer;
    }

    public Customer updateCustomer(Long id, Customer customer) {
        Optional<Customer> existingCustomer = customerRepository.findById(id);
        if (existingCustomer.isPresent()) {
            Customer existing = existingCustomer.get();
            existing.setFullName(customer.getFullName());
            existing.setPrimaryContact(customer.getPrimaryContact());
            existing.setEmailAddress(customer.getEmailAddress());
            existing.setWhatsappNumber(customer.getWhatsappNumber());
            existing.setCompleteAddress(customer.getCompleteAddress());
            return customerRepository.save(existing);
        }
        throw new RuntimeException("Customer not found with id: " + id);
    }

    public void deleteCustomer(Long id) {
        if (customerRepository.existsById(id)) {
            customerRepository.deleteById(id);
        } else {
            throw new RuntimeException("Customer not found with id: " + id);
        }
    }

    public Page<Customer> searchCustomers(String searchTerm, Pageable pageable) {
        return customerRepository.searchCustomers(searchTerm, pageable);
    }

    public List<Customer> findRecentCustomers(int limit) {
        return customerRepository.findRecentCustomers(Pageable.ofSize(limit));
    }

    public Long getTodayRegistrationCount() {
        return customerRepository.countTodayRegistrations();
    }

    public boolean isEmailExists(String email) {
        return customerRepository.findByEmailAddress(email).isPresent();
    }

    public List<Customer> findByContact(String contact) {
        return customerRepository.findByPrimaryContactContaining(contact);
    }
}
