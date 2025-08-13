package com.santosh.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.santosh.entity.CategoryEntity;

public interface CategoryRepository extends JpaRepository<CategoryEntity, Long> {

    // select * from categories where profile_id = ?
    List<CategoryEntity> findByProfileId(Long profileId);

    // select * from categories where id = ? and profile_id = ?
    Optional<CategoryEntity> findByIdAndProfileId(Long id, Long profileId);
    
 // select * from tbl_categories where type = ?1 and profile_id = ?2
    List<CategoryEntity> findByTypeAndProfileId(String type, Long profileId);

    // check if category exists by name and profile_id
    Boolean existsByNameAndProfileId(String name, Long profileId);
}
