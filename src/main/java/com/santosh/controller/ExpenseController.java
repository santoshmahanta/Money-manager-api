package com.santosh.controller;

import com.santosh.dto.ExpenseDTO;
import com.santosh.service.ExpenseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    // Create single expense
    @PostMapping
    public ResponseEntity<ExpenseDTO> saveExpense(@RequestBody ExpenseDTO dto, @RequestParam Long profileId) {
        ExpenseDTO saved = expenseService.saveExpense(dto, profileId);
        return ResponseEntity.ok(saved);
    }

    // Create multiple expenses
    @PostMapping("/batch")
    public ResponseEntity<List<ExpenseDTO>> saveExpenses(@RequestBody List<ExpenseDTO> dtos,
                                                         @RequestParam Long profileId) {
        List<ExpenseDTO> savedList = expenseService.saveExpenses(dtos, profileId);
        return ResponseEntity.ok(savedList);
    }

    // Update expense
    @PutMapping("/{id}")
    public ResponseEntity<ExpenseDTO> updateExpense(@PathVariable Long id,
                                                    @RequestBody ExpenseDTO dto,
                                                    @RequestParam Long profileId) {
        ExpenseDTO updated = expenseService.updateExpense(id, dto, profileId);
        return ResponseEntity.ok(updated);
    }

    // Get expense by ID
    @GetMapping("/{id}")
    public ResponseEntity<ExpenseDTO> getExpenseById(@PathVariable Long id) {
        ExpenseDTO dto = expenseService.getExpenseById(id);
        return ResponseEntity.ok(dto);
    }

    // Get all expenses by profile
    @GetMapping
    public ResponseEntity<List<ExpenseDTO>> getAllExpensesByProfile(@RequestParam Long profileId) {
        List<ExpenseDTO> dtos = expenseService.getAllExpensesByProfile(profileId);
        return ResponseEntity.ok(dtos);
    }

    // Delete expense
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteExpense(@PathVariable Long id) {
        expenseService.deleteExpense(id);
        return ResponseEntity.ok("Expense deleted successfully.");
    }

    // Get latest 5 expenses for current logged-in user
    @GetMapping("/latest")
    public ResponseEntity<List<ExpenseDTO>> getLatest5Expenses() {
        List<ExpenseDTO> dtos = expenseService.getLatest5ExpensesForCurrentUser();
        return ResponseEntity.ok(dtos);
    }

    // Get total expenses for current logged-in user
    @GetMapping("/total")
    public ResponseEntity<BigDecimal> getTotalExpense() {
        BigDecimal total = expenseService.getTotalExpenseForCurrentUser();
        return ResponseEntity.ok(total);
    }

    // Get current month expenses for logged-in user
    @GetMapping("/current-month")
    public ResponseEntity<List<ExpenseDTO>> getCurrentMonthExpenses() {
        List<ExpenseDTO> dtos = expenseService.getCurrentMonthExpensesForCurrentUser();
        return ResponseEntity.ok(dtos);
    }
}
