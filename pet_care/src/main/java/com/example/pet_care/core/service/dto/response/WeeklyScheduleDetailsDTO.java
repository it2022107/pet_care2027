package com.example.pet_care.core.service.dto.response;

import com.example.pet_care.core.service.dto.request.DailyScheduleDTO;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.List;

//Basically is the schedule details of the vet. When vet requests to see his schedule this is what should be returned
//This is what is returned from the service layer to the controllers
@RequiredArgsConstructor
@Getter
@Setter
public class WeeklyScheduleDetailsDTO {

    private final List<DailyScheduleDetailsDTO> dailySchedules;





}
