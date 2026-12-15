package com.example.pet_care.core.repository;

import com.example.pet_care.core.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    public boolean existsByUsername(String username);
}
