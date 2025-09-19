package com.STPManagement.controller;

import com.STPManagement.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportController {

    @Autowired
    private EventService eventService;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private ExpenseService expenseService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private PdfService pdfService;

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'READ_ONLY')")
    public ResponseEntity<Map<String, Object>> getDashboardData() {
        Map<String, Object> dashboard = new HashMap<>();

        dashboard.put("todayEvents", eventService.getTodayEventCount());
        dashboard.put("todayPayments", paymentService.getTodayTotalPayments());
        dashboard.put("todayCustomers", customerService.getTodayRegistrationCount());
        dashboard.put("upcomingEvents", eventService.getUpcomingEvents().size());
        dashboard.put("outstandingBalance", eventService.getEventsWithOutstandingBalance().size());
        dashboard.put("yearlyRevenue", eventService.getYearlyRevenue(LocalDateTime.now().getYear()));

        return ResponseEntity.ok(dashboard);
    }

    @GetMapping("/financial/{year}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getFinancialReport(@PathVariable int year) {
        Map<String, Object> report = new HashMap<>();

        LocalDateTime startOfYear = LocalDateTime.of(year, 1, 1, 0, 0);
        LocalDateTime endOfYear = LocalDateTime.of(year, 12, 31, 23, 59);

        BigDecimal totalRevenue = eventService.getYearlyRevenue(year);
        BigDecimal totalExpenses = expenseService.getTotalExpensesBetweenDates(startOfYear, endOfYear);
        BigDecimal profit = totalRevenue.subtract(totalExpenses);

        report.put("year", year);
        report.put("totalRevenue", totalRevenue);
        report.put("totalExpenses", totalExpenses);
        report.put("profit", profit);
        report.put("expensesByCategory", expenseService.getExpensesByCategory(year));

        return ResponseEntity.ok(report);
    }

    @GetMapping("/financial/{year}/pdf")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<byte[]> generateFinancialReportPdf(@PathVariable int year) {
        try {
            // Get financial data
            Map<String, Object> reportData = new HashMap<>();
            reportData.put("year", year);
            reportData.put("totalRevenue", eventService.getYearlyRevenue(year));

            byte[] pdfData = pdfService.generateFinancialReport("Annual Financial Report " + year, reportData);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "Financial_Report_" + year + ".pdf");

            return ResponseEntity.ok().headers(headers).body(pdfData);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/events/monthly/{year}/{month}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'READ_ONLY')")
    public ResponseEntity<List<com.STPManagement.entity.Event>> getMonthlyEvents(@PathVariable int year, @PathVariable int month) {
        LocalDateTime startOfMonth = LocalDateTime.of(year, month, 1, 0, 0);
        LocalDateTime endOfMonth = startOfMonth.plusMonths(1).minusSeconds(1);

        List<com.STPManagement.entity.Event> events = eventService.getEventsBetweenDates(startOfMonth, endOfMonth);
        return ResponseEntity.ok(events);
    }

    @GetMapping("/pending-payments")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<com.STPManagement.entity.Event>> getPendingPayments() {
        List<com.STPManagement.entity.Event> events = eventService.getEventsWithOutstandingBalance();
        return ResponseEntity.ok(events);
    }
}
