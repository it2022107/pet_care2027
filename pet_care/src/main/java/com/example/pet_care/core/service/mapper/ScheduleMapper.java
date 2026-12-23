package com.example.pet_care.core.service.mapper;


import com.example.pet_care.core.model.WorkingHours;
import com.example.pet_care.core.service.dto.request.DailyScheduleDTO;
import com.example.pet_care.core.service.dto.request.WeeklyScheduleDTO;
import com.example.pet_care.core.service.dto.response.DailyScheduleDetailsDTO;
import com.example.pet_care.core.service.dto.response.WeeklyScheduleDetailsDTO;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class ScheduleMapper {

    public WeeklyScheduleDetailsDTO toDetails(List<WorkingHours> workingHours) {
        List<DailyScheduleDetailsDTO> dailySchedules = workingHours.stream().sorted(
                Comparator.comparing(WorkingHours:: getDayOfTheWeek).thenComparing(WorkingHours::getStartTime))
                .map(this::toDailyDetails).toList();

        return new WeeklyScheduleDetailsDTO(dailySchedules);
    }

    public DailyScheduleDetailsDTO toDailyDetails(WorkingHours hours) {
        return new DailyScheduleDetailsDTO(
                hours.getId(),
                hours.getDayOfTheWeek(),
                hours.getStartTime(),
                hours.getEndTime()
        );



    }



}
