package com.example.pet_care.core.repository;

import com.example.pet_care.core.model.Days;
import com.example.pet_care.core.model.WorkingHours;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface WorkingHoursRepository extends JpaRepository<WorkingHours, Long> {


    public List<WorkingHours> findByVetId(Long vetId);

    public boolean existsByVetId(Long vetId);

    public List<WorkingHours> findByVetIdAndDayOfTheWeek(Long vetId, Days day);

    public Optional<WorkingHours> findByIdAndVetId(Long id, Long vetId);

    public void deleteByVetId(Long vetId);

}
