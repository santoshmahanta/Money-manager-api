package com.santosh.controller;

import com.santosh.dto.ExpenseDTO;
import com.santosh.dto.FilterDTO;
import com.santosh.dto.IncomeDTO;
import com.santosh.service.ExpenseService;
import com.santosh.service.IncomeService;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/filter")
public class FilterController {

    private final ExpenseService expenseService;
    private final IncomeService incomeService;

    public FilterController(ExpenseService expenseService, IncomeService incomeService) {
        this.expenseService = expenseService;
        this.incomeService = incomeService;
    }

    @PostMapping
    public ResponseEntity<?> filterTransactions(@RequestBody FilterDTO filter) {

        // Prepare dates
        LocalDate startDate = filter.getStartDate() != null ? filter.getStartDate() : LocalDate.MIN;
        LocalDate endDate = filter.getEndDate() != null ? filter.getEndDate() : LocalDate.now();

        // Keyword for search
        String keyword = filter.getKeyword() != null ? filter.getKeyword() : "";

        // Sort field and direction
        String sortField = filter.getSortField() != null ? filter.getSortField() : "date";
        Sort.Direction direction = "desc".equalsIgnoreCase(filter.getSortOrder()) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Sort sort = Sort.by(direction, sortField);

        if ("income".equalsIgnoreCase(filter.getType())) {
            List<IncomeDTO> incomes = incomeService.filterIncomes(startDate, endDate, keyword, sort);
            return ResponseEntity.ok(incomes);
        } else if ("expense".equalsIgnoreCase(filter.getType())) {
            List<ExpenseDTO> expenses = expenseService.filterExpenses(startDate, endDate, keyword, sort);
            return ResponseEntity.ok(expenses);
        } else {
            return ResponseEntity.badRequest().body("Invalid type: must be 'income' or 'expense'");
        }
    }
}
 