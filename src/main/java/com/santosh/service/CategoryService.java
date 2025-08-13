package com.santosh.service;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.santosh.dto.CategoryDTO;
import com.santosh.entity.CategoryEntity;
import com.santosh.entity.ProfileEntity;
import com.santosh.repository.CategoryRepository;

@Service
public class CategoryService {

    private final ProfileService profileService;
    private final CategoryRepository categoryRepository;

    // Constructor injection (no Lombok)
    public CategoryService(ProfileService profileService, CategoryRepository categoryRepository) {
        this.profileService = profileService;
        this.categoryRepository = categoryRepository;
    }

    // Helper method to convert DTO to Entity
    private CategoryEntity toEntity(CategoryDTO categoryDTO, ProfileEntity profile) {
        CategoryEntity category = new CategoryEntity();
        category.setName(categoryDTO.getName());
        category.setIcon(categoryDTO.getIcon());
        category.setType(categoryDTO.getType());
        category.setProfile(profile);
        return category;
    }

   
    private CategoryDTO toDTO(CategoryEntity entity) {
        if (entity == null) {
            return null;
        }
        
        CategoryDTO dto = new CategoryDTO();
        dto.setId(entity.getId());
        dto.setProfileId(entity.getProfile() != null ? entity.getProfile().getId().toString() : null);
        dto.setName(entity.getName());
        dto.setIcon(entity.getIcon());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        dto.setType(entity.getType());
        
        return dto;
    }
    //save category
    public CategoryDTO saveCategory(CategoryDTO categoryDTO) {
        ProfileEntity profile = profileService.getCurrentProfile();
        
        if (categoryRepository.existsByNameAndProfileId(categoryDTO.getName(), profile.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category with this name already exists");
        }
        
        CategoryEntity newCategory = toEntity(categoryDTO, profile);
        newCategory = categoryRepository.save(newCategory);
        
        return toDTO(newCategory);
    }
//get category for current user
    public List<CategoryDTO> getCategoriesForCurrentUser() {
        ProfileEntity profile = profileService.getCurrentProfile();  // Get currently authenticated user's profile
        List<CategoryEntity> categories = categoryRepository.findByProfileId(profile.getId());  // Fetch categories by profile ID
        return categories.stream()
                         .map(this::toDTO)  // Convert each entity to DTO
                         .toList();
    }
    //get category by type for current user
    public List<CategoryDTO> getCategoriesByTypeForCurrentUser(String type) {
        ProfileEntity profile = profileService.getCurrentProfile();  // Get current user's profile
        List<CategoryEntity> entities = categoryRepository.findByTypeAndProfileId(type, profile.getId());  // Find categories by type and profile ID
        return entities.stream()
                       .map(this::toDTO)  // Convert each entity to DTO
                       .toList();
    }
    //update category
    public CategoryDTO updateCategory(Long categoryId, CategoryDTO dto) {
        ProfileEntity profile = profileService.getCurrentProfile();

        CategoryEntity existingCategory = categoryRepository.findByIdAndProfileId(categoryId, profile.getId())
            .orElseThrow(() -> new RuntimeException("Category not found or not accessible"));

        existingCategory.setName(dto.getName());
        existingCategory.setIcon(dto.getIcon());

        existingCategory = categoryRepository.save(existingCategory);

        return toDTO(existingCategory);
    }

}
 