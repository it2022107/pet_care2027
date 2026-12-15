package com.example.pet_care.core.repository;

import com.example.pet_care.core.model.VaccinationDose;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VaccinationDoseRepository extends JpaRepository<VaccinationDose, Long> {
}
