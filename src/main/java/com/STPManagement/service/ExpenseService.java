package com.STPManagement.service;

import com.STPManagement.entity.Expense;
import com.STPManagement.entity.Event;
import com.STPManagement.repository.ExpenseRepository;
import com.STPManagement.repository.EventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ExpenseService {

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private EventRepository eventRepository;

    public List<Expense> getAllExpenses() {
        return expenseRepository.findAll();
    }

    public Optional<Expense> getExpenseById(Long id) {
        return expenseRepository.findById(id);
    }

    public List<Expense> getExpensesByCategory(String category) {
        return expenseRepository.findByCategory(category);
    }

    public List<Expense> getExpensesByEventId(Long eventId) {
        return expenseRepository.findByEventId(eventId);
    }

    public Expense createExpense(Expense expense) {
        // Validate event if provided
        if (expense.getEvent() != null && expense.getEvent().getId() != null) {
            Optional<Event> event = eventRepository.findById(expense.getEvent().getId());
            if (!event.isPresent()) {
                throw new RuntimeException("Event not found");
            }
            expense.setEvent(event.get());
        }

        return expenseRepository.save(expense);
    }

    public Expense updateExpense(Long id, Expense expense) {
        Optional<Expense> existingExpense = expenseRepository.findById(id);
        if (existingExpense.isPresent()) {
            Expense existing = existingExpense.get();
            existing.setCategory(expense.getCategory());
            existing.setDescription(expense.getDescription());
            existing.setAmount(expense.getAmount());
            existing.setExpenseDateTime(expense.getExpenseDateTime());
            existing.setReceiptReference(expense.getReceiptReference());
            existing.setPaymentMethod(expense.getPaymentMethod());
            existing.setVendorInfo(expense.getVendorInfo());
            existing.setNotes(expense.getNotes());
            existing.setIsReimbursable(expense.getIsReimbursable());
            existing.setReimbursed(expense.getReimbursed());

            // Update event if changed
            if (expense.getEvent() != null && expense.getEvent().getId() != null) {
                Optional<Event> event = eventRepository.findById(expense.getEvent().getId());
                if (event.isPresent()) {
                    existing.setEvent(event.get());
                }
            }

            return expenseRepository.save(existing);
        }
        throw new RuntimeException("Expense not found with id: " + id);
    }

    public void deleteExpense(Long id) {
        if (expenseRepository.existsById(id)) {
            expenseRepository.deleteById(id);
        } else {
            throw new RuntimeException("Expense not found with id: " + id);
        }
    }

    public List<Expense> getExpensesBetweenDates(LocalDateTime startDate, LocalDateTime endDate) {
        return expenseRepository.findExpensesBetweenDates(startDate, endDate);
    }

    public BigDecimal getTotalExpensesBetweenDates(LocalDateTime startDate, LocalDateTime endDate) {
        BigDecimal total = expenseRepository.getTotalExpensesBetweenDates(startDate, endDate);
        return total != null ? total : BigDecimal.ZERO;
    }

    public List<Object[]> getExpensesByCategory(int year) {
        return expenseRepository.getExpensesByCategory(year);
    }

    public List<Expense> getPendingReimbursements() {
        return expenseRepository.findByIsReimbursableTrueAndReimbursedFalse();
    }

    public List<String> getDistinctCategories() {
        return expenseRepository.findDistinctCategories();
    }

    public void markReimbursed(Long expenseId) {
        Optional<Expense> expense = expenseRepository.findById(expenseId);
        if (expense.isPresent()) {
            Expense e = expense.get();
            if (!e.getIsReimbursable()) {
                throw new RuntimeException("Expense is not marked as reimbursable");
            }
            e.setReimbursed(true);
            expenseRepository.save(e);
        } else {
            throw new RuntimeException("Expense not found with id: " + expenseId);
        }
    }

    public BigDecimal calculateEventProfitability(Long eventId) {
        Optional<Event> event = eventRepository.findById(eventId);
        if (event.isPresent()) {
            Event e = event.get();
            BigDecimal revenue = e.getFinalAmount() != null ? e.getFinalAmount() : BigDecimal.ZERO;

            List<Expense> eventExpenses = getExpensesByEventId(eventId);
            BigDecimal totalExpenses = eventExpenses.stream()
                    .map(Expense::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            return revenue.subtract(totalExpenses);
        }
        throw new RuntimeException("Event not found with id: " + eventId);
    }

    public void uploadReceiptFile(Long expenseId, String filePath) {
        Optional<Expense> expense = expenseRepository.findById(expenseId);
        if (expense.isPresent()) {
            Expense e = expense.get();
            e.setReceiptFilePath(filePath);
            expenseRepository.save(e);
        } else {
            throw new RuntimeException("Expense not found with id: " + expenseId);
        }
    }
}
