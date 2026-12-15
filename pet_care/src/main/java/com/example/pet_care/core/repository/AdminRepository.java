package com.example.pet_care.core.repository;

import com.example.pet_care.core.model.Admin;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminRepository extends JpaRepository<Admin, Long> {

    public Optional<Admin> findByUsername(String username);

    public boolean existsByUsername(String username);
}
