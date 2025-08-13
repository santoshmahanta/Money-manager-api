package com.santosh.service;

import com.santosh.dto.IncomeDTO;
import com.santosh.entity.IncomeEntity;
import com.santosh.entity.ProfileEntity;
import com.santosh.repository.IncomeRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class IncomeService {

    private final IncomeRepository incomeRepository;
    private final ProfileService profileService;

    public IncomeService(IncomeRepository incomeRepository,
                         ProfileService profileService) {
        this.incomeRepository = incomeRepository;
        this.profileService = profileService;
    }

    // Convert DTO to Entity
    private IncomeEntity toEntity(IncomeDTO dto, ProfileEntity profile) {
        IncomeEntity entity = new IncomeEntity();
        entity.setName(dto.getName());
        entity.setSource(dto.getSource());
        entity.setAmount(dto.getAmount());
        entity.setDate(dto.getDate());
        entity.setProfile(profile);
        return entity;
    }

    // Convert Entity to DTO
    private IncomeDTO toDTO(IncomeEntity entity) {
        IncomeDTO dto = new IncomeDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setSource(entity.getSource());
        dto.setAmount(entity.getAmount());
        dto.setDate(entity.getDate());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }

    // Save single income
    public IncomeDTO saveIncome(IncomeDTO dto, Long profileId) {
        ProfileEntity profile = profileService.getProfileById(profileId);
        IncomeEntity entity = toEntity(dto, profile);
        IncomeEntity saved = incomeRepository.save(entity);
        return toDTO(saved);
    }

    // Save multiple incomes
    public List<IncomeDTO> saveIncomes(List<IncomeDTO> dtos, Long profileId) {
        List<IncomeDTO> savedList = new ArrayList<>();
        for (IncomeDTO dto : dtos) {
            savedList.add(saveIncome(dto, profileId));
        }
        return savedList;
    }

    // Update income
    public IncomeDTO updateIncome(Long id, IncomeDTO dto, Long profileId) {
        IncomeEntity existing = incomeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Income not found with id: " + id));

        ProfileEntity profile = profileService.getProfileById(profileId);

        existing.setName(dto.getName());
        existing.setSource(dto.getSource());
        existing.setAmount(dto.getAmount());
        existing.setDate(dto.getDate());
        existing.setProfile(profile);

        IncomeEntity updated = incomeRepository.save(existing);
        return toDTO(updated);
    }

    // Get income by ID
    public IncomeDTO getIncomeById(Long id) {
        IncomeEntity entity = incomeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Income not found with id: " + id));
        return toDTO(entity);
    }

    // Get all incomes by profile
    public List<IncomeDTO> getAllIncomesByProfile(Long profileId) {
        ProfileEntity profile = profileService.getProfileById(profileId);
        List<IncomeEntity> incomes = incomeRepository.findByProfile(profile);
        List<IncomeDTO> dtos = new ArrayList<>();
        for (IncomeEntity e : incomes) {
            dtos.add(toDTO(e));
        }
        return dtos;
    }

    // Delete income
    public void deleteIncome(Long id) {
        IncomeEntity existing = incomeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Income not found with id: " + id));
        incomeRepository.delete(existing);
    }

    // Get latest 5 incomes for current user
    public List<IncomeDTO> getLatest5IncomesForCurrentUser() {
        ProfileEntity profile = profileService.getCurrentProfile();
        List<IncomeEntity> list = incomeRepository.findTop5ByProfileIdOrderByDateDesc(profile.getId());
        List<IncomeDTO> dtos = new ArrayList<>();
        for (IncomeEntity e : list) {
            dtos.add(toDTO(e));
        }
        return dtos;
    }

    // Get total income for current user
    public BigDecimal getTotalIncomeForCurrentUser() {
        ProfileEntity profile = profileService.getCurrentProfile();
        List<IncomeEntity> incomes = incomeRepository.findByProfile(profile);
        BigDecimal total = BigDecimal.ZERO;
        for (IncomeEntity e : incomes) {
            if (e.getAmount() != null) {
                total = total.add(e.getAmount());
            }
        }
        return total;
    }
 // Filter incomes by date range and keyword for current logged-in user
    public List<IncomeDTO> filterIncomes(LocalDate startDate, LocalDate endDate, String keyword) {
        ProfileEntity profile = profileService.getCurrentProfile();

        List<IncomeEntity> list = incomeRepository
                .findByProfileIdAndDateBetweenAndNameContainingIgnoreCase(
                        profile.getId(),
                        startDate,
                        endDate,
                        keyword
                );

        List<IncomeDTO> dtos = new ArrayList<>();
        for (IncomeEntity e : list) {
            dtos.add(toDTO(e));
        }
        return dtos;
    }

    // Get current month incomes for logged-in user
    public List<IncomeDTO> getCurrentMonthIncomesForCurrentUser() {
        ProfileEntity profile = profileService.getCurrentProfile();

        LocalDate now = LocalDate.now();
        LocalDate startDate = now.withDayOfMonth(1);
        LocalDate endDate = now.withDayOfMonth(now.lengthOfMonth());

        List<IncomeEntity> list = incomeRepository.findByProfileIdAndDateBetween(
                profile.getId(), startDate, endDate
        );

        List<IncomeDTO> dtos = new ArrayList<>();
        for (IncomeEntity e : list) {
            dtos.add(toDTO(e));
        }
        return dtos;
    }
}
