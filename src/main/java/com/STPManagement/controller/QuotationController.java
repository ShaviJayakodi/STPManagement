package com.STPManagement.controller;

import com.STPManagement.entity.Quotation;
import com.STPManagement.entity.Event;
import com.STPManagement.service.QuotationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/quotations")
@CrossOrigin(origins = "*")
public class QuotationController {

    @Autowired
    private QuotationService quotationService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF', 'READ_ONLY')")
    public ResponseEntity<List<Quotation>> getAllQuotations() {
        List<Quotation> quotations = quotationService.getAllQuotations();
        return ResponseEntity.ok(quotations);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF', 'READ_ONLY')")
    public ResponseEntity<Quotation> getQuotationById(@PathVariable Long id) {
        Optional<Quotation> quotation = quotationService.getQuotationById(id);
        return quotation.map(ResponseEntity::ok)
                       .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/number/{quotationNumber}")
    public ResponseEntity<Quotation> getQuotationByNumber(@PathVariable String quotationNumber) {
        Optional<Quotation> quotation = quotationService.getQuotationByNumber(quotationNumber);
        return quotation.map(ResponseEntity::ok)
                       .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF', 'READ_ONLY')")
    public ResponseEntity<List<Quotation>> getQuotationsByCustomerId(@PathVariable Long customerId) {
        List<Quotation> quotations = quotationService.getQuotationsByCustomerId(customerId);
        return ResponseEntity.ok(quotations);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<?> createQuotation(@Valid @RequestBody Quotation quotation) {
        try {
            Quotation savedQuotation = quotationService.createQuotation(quotation);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedQuotation);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<?> updateQuotation(@PathVariable Long id, @Valid @RequestBody Quotation quotation) {
        try {
            Quotation updatedQuotation = quotationService.updateQuotation(id, quotation);
            return ResponseEntity.ok(updatedQuotation);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/send")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<?> sendQuotation(@PathVariable Long id) {
        try {
            quotationService.sendQuotation(id);
            return ResponseEntity.ok("Quotation sent successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/number/{quotationNumber}/viewed")
    public ResponseEntity<String> markQuotationViewed(@PathVariable String quotationNumber) {
        quotationService.markQuotationViewed(quotationNumber);
        return ResponseEntity.ok("Quotation marked as viewed");
    }

    @PostMapping("/{id}/accept")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<?> acceptQuotation(@PathVariable Long id) {
        try {
            quotationService.acceptQuotation(id);
            return ResponseEntity.ok("Quotation accepted successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/convert-to-event")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<?> convertQuotationToEvent(@PathVariable Long id) {
        try {
            Event event = quotationService.convertQuotationToEvent(id);
            return ResponseEntity.ok(event);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> deleteQuotation(@PathVariable Long id) {
        try {
            quotationService.deleteQuotation(id);
            return ResponseEntity.ok("Quotation deleted successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/expiring")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<Quotation>> getQuotationsExpiringBetween(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<Quotation> quotations = quotationService.getQuotationsExpiringBetween(startDate, endDate);
        return ResponseEntity.ok(quotations);
    }

    @PostMapping("/process-expired")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<String> processExpiredQuotations() {
        quotationService.processExpiredQuotations();
        return ResponseEntity.ok("Expired quotations processed successfully");
    }
}
