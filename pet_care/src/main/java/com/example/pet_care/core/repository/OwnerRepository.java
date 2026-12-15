package com.example.pet_care.core.repository;

import com.example.pet_care.core.model.Owner;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OwnerRepository extends JpaRepository<Owner, Long> {


    public boolean existsByEmail(String email);

    public Optional<Owner> findByEmail(String email);


}
