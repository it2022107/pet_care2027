package com.example.pet_care.core.repository;

import com.example.pet_care.core.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
}
