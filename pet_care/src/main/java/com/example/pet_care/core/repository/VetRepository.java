package com.example.pet_care.core.repository;

import com.example.pet_care.core.model.Vet;
import com.example.pet_care.core.model.VetVerificationStatus;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VetRepository extends JpaRepository<Vet, Long> {

    public boolean existsByEmail(String email);

    public Optional<Vet> findByEmail(String email);

    public List<Vet> findByVerificationStatus(VetVerificationStatus vetverificationStatus);




}
