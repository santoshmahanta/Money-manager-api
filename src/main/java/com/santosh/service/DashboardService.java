package com.santosh.service;

import com.santosh.dto.ExpenseDTO;
import com.santosh.dto.IncomeDTO;
import com.santosh.dto.RecentTransactionDTO;
import com.santosh.entity.ProfileEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final IncomeService incomeService;
    private final ExpenseService expenseService;
    private final ProfileService profileService;

    public DashboardService(IncomeService incomeService,
                            ExpenseService expenseService,
                            ProfileService profileService) {
        this.incomeService = incomeService;
        this.expenseService = expenseService;
        this.profileService = profileService;
    }

    public Map<String, Object> getDashboardData() {
        ProfileEntity profile = profileService.getCurrentProfile();
        Map<String, Object> returnValue = new LinkedHashMap<>();

        // Latest 5 incomes and expenses
        List<IncomeDTO> latestIncomes = incomeService.getLatest5IncomesForCurrentUser();
        List<ExpenseDTO> latestExpenses = expenseService.getLatest5ExpensesForCurrentUser();

        // Merge into RecentTransactionDTO
        List<RecentTransactionDTO> recentTransactions = new ArrayList<>();

        for (IncomeDTO income : latestIncomes) {
            RecentTransactionDTO dto = new RecentTransactionDTO();
            dto.setId(income.getId());
            dto.setProfileId(profile.getId());
            dto.setType("INCOME");
            dto.setName(income.getName());
            dto.setIcon(income.getIcon());
            dto.setAmount(income.getAmount());
            dto.setDate(income.getDate());
            dto.setCreatedAt(income.getCreatedAt());
            dto.setUpdatedAt(income.getUpdatedAt());
            dto.setSourceOrCategory(income.getSource());
            recentTransactions.add(dto);
        }

        for (ExpenseDTO expense : latestExpenses) {
            RecentTransactionDTO dto = new RecentTransactionDTO();
            dto.setId(expense.getId());
            dto.setProfileId(profile.getId());
            dto.setType("EXPENSE");
            dto.setName(expense.getName());
            dto.setIcon(expense.getIcon());
            dto.setAmount(expense.getAmount());
            dto.setDate(expense.getDate());
            dto.setCreatedAt(expense.getCreatedAt());
            dto.setUpdatedAt(expense.getUpdatedAt());
            dto.setSourceOrCategory(expense.getCategoryName());
            recentTransactions.add(dto);
        }

        // Sort by date desc, then createdAt desc if dates are equal
        recentTransactions.sort((a, b) -> {
            int cmp = 0;
            if (a.getDate() != null && b.getDate() != null) {
                cmp = b.getDate().compareTo(a.getDate());
            }
            if (cmp == 0 && a.getCreatedAt() != null && b.getCreatedAt() != null) {
                cmp = b.getCreatedAt().compareTo(a.getCreatedAt());
            }
            return cmp;
        });

        // Add aggregated data
        BigDecimal totalIncome = incomeService.getTotalIncomeForCurrentUser();
        BigDecimal totalExpense = expenseService.getTotalExpenseForCurrentUser();
        BigDecimal totalBalance = totalIncome.subtract(totalExpense);

        returnValue.put("recentTransactions", recentTransactions);
        returnValue.put("totalIncome", totalIncome);
        returnValue.put("totalExpense", totalExpense);
        returnValue.put("totalBalance", totalBalance);
        returnValue.put("recent5Incomes", latestIncomes);
        returnValue.put("recent5Expenses", latestExpenses);

        return returnValue;
    }
}
 