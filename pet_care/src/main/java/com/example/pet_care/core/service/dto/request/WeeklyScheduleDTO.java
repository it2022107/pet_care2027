package com.example.pet_care.core.service.dto.request;

import com.example.pet_care.core.model.Days;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class WeeklyScheduleDTO {

    @NotEmpty
    private List<@NotNull @Valid DailyScheduleDTO> dailyScheduleList; //@Valid is needed as this is a list of objects
    //Without it, dailyScheduleDTO objects could be null, as Spring would not look for any annotations inside the objects



}
