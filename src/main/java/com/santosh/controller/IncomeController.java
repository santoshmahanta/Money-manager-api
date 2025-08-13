package com.santosh.controller;

import com.santosh.dto.IncomeDTO;
import com.santosh.service.IncomeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/incomes")
public class IncomeController {

    private final IncomeService incomeService;

    public IncomeController(IncomeService incomeService) {
        this.incomeService = incomeService;
    }

    // Create single income
    @PostMapping
    public ResponseEntity<IncomeDTO> saveIncome(@RequestBody IncomeDTO dto, @RequestParam Long profileId) {
        IncomeDTO saved = incomeService.saveIncome(dto, profileId);
        return ResponseEntity.ok(saved);
    }

    // Create multiple incomes
    @PostMapping("/batch")
    public ResponseEntity<List<IncomeDTO>> saveIncomes(@RequestBody List<IncomeDTO> dtos,
                                                       @RequestParam Long profileId) {
        List<IncomeDTO> savedList = incomeService.saveIncomes(dtos, profileId);
        return ResponseEntity.ok(savedList);
    }

    // Update income
    @PutMapping("/{id}")
    public ResponseEntity<IncomeDTO> updateIncome(@PathVariable Long id,
                                                  @RequestBody IncomeDTO dto,
                                                  @RequestParam Long profileId) {
        IncomeDTO updated = incomeService.updateIncome(id, dto, profileId);
        return ResponseEntity.ok(updated);
    }

    // Get income by ID
    @GetMapping("/{id}")
    public ResponseEntity<IncomeDTO> getIncomeById(@PathVariable Long id) {
        IncomeDTO dto = incomeService.getIncomeById(id);
        return ResponseEntity.ok(dto);
    }

    // Get all incomes by profile
    @GetMapping
    public ResponseEntity<List<IncomeDTO>> getAllIncomesByProfile(@RequestParam Long profileId) {
        List<IncomeDTO> dtos = incomeService.getAllIncomesByProfile(profileId);
        return ResponseEntity.ok(dtos);
    }

    // Delete income
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteIncome(@PathVariable Long id) {
        incomeService.deleteIncome(id);
        return ResponseEntity.ok("Income deleted successfully.");
    }

    // Get latest 5 incomes for current logged-in user
    @GetMapping("/latest")
    public ResponseEntity<List<IncomeDTO>> getLatest5Incomes() {
        List<IncomeDTO> dtos = incomeService.getLatest5IncomesForCurrentUser();
        return ResponseEntity.ok(dtos);
    }

    // Get total income for current logged-in user
    @GetMapping("/total")
    public ResponseEntity<BigDecimal> getTotalIncome() {
        BigDecimal total = incomeService.getTotalIncomeForCurrentUser();
        return ResponseEntity.ok(total);
    }

    // Get current month incomes for logged-in user
    @GetMapping("/current-month")
    public ResponseEntity<List<IncomeDTO>> getCurrentMonthIncomes() {
        List<IncomeDTO> dtos = incomeService.getCurrentMonthIncomesForCurrentUser();
        return ResponseEntity.ok(dtos);
    }
}
