package com.example.pet_care.core.repository;

import com.example.pet_care.core.model.VaccinationPlan;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VaccinationPlanRepository extends JpaRepository<VaccinationPlan, Long> {
}
