package com.santosh.repository;

import java.io.Serializable;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.santosh.entity.ProfileEntity;
import java.util.List;


public interface ProfileRepository extends JpaRepository<ProfileEntity, Serializable> {

	Optional<ProfileEntity> findByEmail(String email);
	Optional<ProfileEntity>  findByActivationToken(String activationToken);
}
