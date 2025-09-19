package com.STPManagement.controller;

import com.STPManagement.entity.Customer;
import com.STPManagement.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "*")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF', 'READ_ONLY')")
    public ResponseEntity<List<Customer>> getAllCustomers() {
        List<Customer> customers = customerService.getAllCustomers();
        return ResponseEntity.ok(customers);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF', 'READ_ONLY')")
    public ResponseEntity<Customer> getCustomerById(@PathVariable Long id) {
        Optional<Customer> customer = customerService.getCustomerById(id);
        return customer.map(ResponseEntity::ok)
                      .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/customer-id/{customerId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF', 'READ_ONLY')")
    public ResponseEntity<Customer> getCustomerByCustomerId(@PathVariable String customerId) {
        Optional<Customer> customer = customerService.getCustomerByCustomerId(customerId);
        return customer.map(ResponseEntity::ok)
                      .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<?> createCustomer(@Valid @RequestBody Customer customer) {
        try {
            Customer savedCustomer = customerService.saveCustomer(customer);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedCustomer);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<?> updateCustomer(@PathVariable Long id, @Valid @RequestBody Customer customer) {
        try {
            Customer updatedCustomer = customerService.updateCustomer(id, customer);
            return ResponseEntity.ok(updatedCustomer);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> deleteCustomer(@PathVariable Long id) {
        try {
            customerService.deleteCustomer(id);
            return ResponseEntity.ok("Customer deleted successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF', 'READ_ONLY')")
    public ResponseEntity<Page<Customer>> searchCustomers(@RequestParam String searchTerm, Pageable pageable) {
        Page<Customer> customers = customerService.searchCustomers(searchTerm, pageable);
        return ResponseEntity.ok(customers);
    }

    @GetMapping("/recent")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF', 'READ_ONLY')")
    public ResponseEntity<List<Customer>> getRecentCustomers(@RequestParam(defaultValue = "10") int limit) {
        List<Customer> recentCustomers = customerService.findRecentCustomers(limit);
        return ResponseEntity.ok(recentCustomers);
    }

    @GetMapping("/today-count")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'READ_ONLY')")
    public ResponseEntity<Long> getTodayRegistrationCount() {
        Long count = customerService.getTodayRegistrationCount();
        return ResponseEntity.ok(count);
    }

    @GetMapping("/contact/{contact}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF', 'READ_ONLY')")
    public ResponseEntity<List<Customer>> findByContact(@PathVariable String contact) {
        List<Customer> customers = customerService.findByContact(contact);
        return ResponseEntity.ok(customers);
    }

    @GetMapping("/check-email")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<Boolean> checkEmailExists(@RequestParam String email) {
        boolean exists = customerService.isEmailExists(email);
        return ResponseEntity.ok(exists);
    }
}
