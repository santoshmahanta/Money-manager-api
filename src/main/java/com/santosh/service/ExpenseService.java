package com.santosh.service;

import com.santosh.dto.ExpenseDTO;
import com.santosh.entity.CategoryEntity;
import com.santosh.entity.ExpenseEntity;
import com.santosh.entity.ProfileEntity;
import com.santosh.repository.CategoryRepository;
import com.santosh.repository.ExpenseRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final CategoryRepository categoryRepository;
    private final ProfileService profileService;

    public ExpenseService(ExpenseRepository expenseRepository,
                          CategoryRepository categoryRepository,
                          ProfileService profileService) {
        this.expenseRepository = expenseRepository;
        this.categoryRepository = categoryRepository;
        this.profileService = profileService;
    }

    // Convert DTO to Entity
    private ExpenseEntity toEntity(ExpenseDTO dto, ProfileEntity profile, CategoryEntity category) {
        ExpenseEntity entity = new ExpenseEntity();
        entity.setName(dto.getName());
        entity.setIcon(dto.getIcon());
        entity.setAmount(dto.getAmount());
        entity.setDate(dto.getDate());
        entity.setProfile(profile);
        entity.setCategory(category);
        return entity;
    }

    // Convert Entity to DTO
    private ExpenseDTO toDTO(ExpenseEntity entity) {
        ExpenseDTO dto = new ExpenseDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setIcon(entity.getIcon());
        dto.setAmount(entity.getAmount());
        dto.setDate(entity.getDate());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        if (entity.getCategory() != null) {
            dto.setCategoryId(entity.getCategory().getId());
            dto.setCategoryName(entity.getCategory().getName());
        } else {
            dto.setCategoryId(null);
            dto.setCategoryName("N/A");
        }

        return dto;
    }

    // Save single expense
    public ExpenseDTO saveExpense(ExpenseDTO dto, Long profileId) {
        ProfileEntity profile = profileService.getProfileById(profileId);

        CategoryEntity category = null;
        if (dto.getCategoryId() != null) {
            category = categoryRepository.findById(dto.getCategoryId()).orElse(null);
        }

        ExpenseEntity entity = toEntity(dto, profile, category);
        ExpenseEntity saved = expenseRepository.save(entity);
        return toDTO(saved);
    }

    // Save multiple expenses
    public List<ExpenseDTO> saveExpenses(List<ExpenseDTO> dtos, Long profileId) {
        List<ExpenseDTO> savedList = new ArrayList<>();
        for (ExpenseDTO dto : dtos) {
            savedList.add(saveExpense(dto, profileId));
        }
        return savedList;
    }

    // Update expense
    public ExpenseDTO updateExpense(Long id, ExpenseDTO dto, Long profileId) {
        ExpenseEntity existing = expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found with id: " + id));

        ProfileEntity profile = profileService.getProfileById(profileId);

        CategoryEntity category = null;
        if (dto.getCategoryId() != null) {
            category = categoryRepository.findById(dto.getCategoryId()).orElse(null);
        }

        existing.setName(dto.getName());
        existing.setIcon(dto.getIcon());
        existing.setAmount(dto.getAmount());
        existing.setDate(dto.getDate());
        existing.setProfile(profile);
        existing.setCategory(category);

        ExpenseEntity updated = expenseRepository.save(existing);
        return toDTO(updated);
    }

    // Get expense by ID
    public ExpenseDTO getExpenseById(Long id) {
        ExpenseEntity entity = expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found with id: " + id));
        return toDTO(entity);
    }

    // Get all expenses by profile
    public List<ExpenseDTO> getAllExpensesByProfile(Long profileId) {
        ProfileEntity profile = profileService.getProfileById(profileId);
        List<ExpenseEntity> expenses = expenseRepository.findByProfile(profile);
        List<ExpenseDTO> dtos = new ArrayList<>();
        for (ExpenseEntity e : expenses) {
            dtos.add(toDTO(e));
        }
        return dtos;
    }
 // Filter expenses by date range and keyword for current logged-in user
    public List<ExpenseDTO> filterExpenses(LocalDate startDate, LocalDate endDate, String keyword) {
        ProfileEntity profile = profileService.getCurrentProfile();

        List<ExpenseEntity> list = expenseRepository
                .findByProfileIdAndDateBetweenAndNameContainingIgnoreCase(
                        profile.getId(),
                        startDate,
                        endDate,
                        keyword
                );

        List<ExpenseDTO> dtos = new ArrayList<>();
        for (ExpenseEntity e : list) {
            dtos.add(toDTO(e));
        }
        return dtos; 
    }
    //Notification
    public List<ExpenseDTO> getExpensesForUserOnDate(Long profileId,LocalDate date){
    	List<ExpenseEntity> list=expenseRepository.findByprofileIdAndDate(profileId, date);
    	return list.stream().map(this::toDTO).toList();
    	
    }


    // Delete expense
    public void deleteExpense(Long id) {
        ExpenseEntity existing = expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found with id: " + id));
        expenseRepository.delete(existing);
    }

    // Get latest 5 expenses for current user
    public List<ExpenseDTO> getLatest5ExpensesForCurrentUser() {
        ProfileEntity profile = profileService.getCurrentProfile();
        List<ExpenseEntity> list = expenseRepository.findTop5ByProfileIdOrderByDateDesc(profile.getId());
        List<ExpenseDTO> dtos = new ArrayList<>();
        for (ExpenseEntity e : list) {
            dtos.add(toDTO(e));
        }
        return dtos;
    }

    // Get total expenses for current user
    public BigDecimal getTotalExpenseForCurrentUser() {
        ProfileEntity profile = profileService.getCurrentProfile();
        List<ExpenseEntity> expenses = expenseRepository.findByProfile(profile);
        BigDecimal total = BigDecimal.ZERO;
        for (ExpenseEntity e : expenses) {
            if (e.getAmount() != null) {
                total = total.add(e.getAmount());
            }
        }
        return total;
    }

    // Get current month expenses for logged-in user
    public List<ExpenseDTO> getCurrentMonthExpensesForCurrentUser() {
        ProfileEntity profile = profileService.getCurrentProfile();

        LocalDate now = LocalDate.now();
        LocalDate startDate = now.withDayOfMonth(1);
        LocalDate endDate = now.withDayOfMonth(now.lengthOfMonth());

        List<ExpenseEntity> list = expenseRepository.findByProfileIdAndDateBetween(
                profile.getId(), startDate, endDate
        );

        List<ExpenseDTO> dtos = new ArrayList<>();
        for (ExpenseEntity e : list) {
            dtos.add(toDTO(e));
        }
        return dtos;
    }
}
