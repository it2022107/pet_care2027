package com.example.pet_care.core.service.dto.response;

import com.example.pet_care.core.model.Days;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
@AllArgsConstructor
public class DailyScheduleDetailsDTO {

    private Long id;

    private Days day;

    private LocalTime startTime;

    private LocalTime endTime;



}
