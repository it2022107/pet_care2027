package com.example.pet_care.core.repository;

import com.example.pet_care.core.model.Days;
import com.example.pet_care.core.model.WorkingHours;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalTime;
import java.util.List;

public interface WorkingHoursRepository extends JpaRepository<WorkingHours, Long> {


    public List<WorkingHours> findByVetId(Long vetId);

    public boolean existsByVetId(Long vetId);

    public List<WorkingHours> findByVetIdAndDayOfTheWeek(Long vetId, Days day);


    public void deleteByVetId(Long vetId);

}
