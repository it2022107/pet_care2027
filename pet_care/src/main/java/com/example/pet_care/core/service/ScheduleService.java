package com.example.pet_care.core.service;

import com.example.pet_care.core.model.Vet;
import com.example.pet_care.core.model.WorkingHours;
import com.example.pet_care.core.repository.VetRepository;
import com.example.pet_care.core.repository.WorkingHoursRepository;
import com.example.pet_care.core.service.dto.request.DailyScheduleDTO;
import com.example.pet_care.core.service.dto.request.WeeklyScheduleDTO;
import com.example.pet_care.core.service.dto.response.WeeklyScheduleDetailsDTO;
import com.example.pet_care.core.service.mapper.ScheduleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ScheduleService {

    private final VetRepository vetRepository;

    private final WorkingHoursRepository workingHoursRepository;

    private final ScheduleMapper scheduleMapper;
    //This is the method for WHEN THE VET REGISTERS FOR THE FIRST TIME AND ADDS HIS/HER SCHEDULE
    //Receives the Id of the vet that requested to add their schedule and the dto passed from the controller layer
    //WeeklyShcedule is a list of DailySchedules
    @Transactional
    public WeeklyScheduleDetailsDTO addSchedule(Long vetId, WeeklyScheduleDTO weeklyScheduleDTO) {

        Vet vet = vetRepository.findById(vetId)
                .orElseThrow(() -> new IllegalArgumentException("Vet not found"));

        List<WorkingHours> workingHoursList = new ArrayList<>();
        //That is the case when a vet double clicks or for some reason the request is being sent twice
        if (workingHoursRepository.existsByVetId(vetId)) {
            throw new IllegalArgumentException("Vet already has a schedule");
        }

        validateShifts(weeklyScheduleDTO.getDailyScheduleList());

        //iterating over each dailySchedule entry on the WeeklySchedule
        //Inserting each workingHours to the workingHoursList, so as to use saveAll and save all the workingHours in one transaction
        for (DailyScheduleDTO dailySchedule : weeklyScheduleDTO.getDailyScheduleList()) {
            WorkingHours workingHours = new WorkingHours(vet, dailySchedule.getDay(), dailySchedule.getStartTime(), dailySchedule.getEndTime());
            workingHoursList.add(workingHours);
        }

        //Pass it to the repository and let it save
        //Then return a DTO with the details for the weekly schedule back to the controllers
        return scheduleMapper.toDetails(workingHoursRepository.saveAll(workingHoursList));



    }
    //not yet implemented. Will be implemented
    public void updateSchedule() {

    }

    //Checks only the shifts of one request with each other. It does not read the database.
    //Rejects shifts that do not start before they end, duplicates, and shifts of the same day that overlap.
    //Shifts that only touch are allowed, e.g. 09:00-13:00 and 13:00-17:00.
    private void validateShifts(List<DailyScheduleDTO> shifts) {
        //Sorted, so that each shift only has to be compared with the previous one
        List<DailyScheduleDTO> sorted = shifts.stream()
                .sorted(Comparator.comparing(DailyScheduleDTO::getDay)
                        .thenComparing(DailyScheduleDTO::getStartTime)
                        .thenComparing(DailyScheduleDTO::getEndTime))
                .toList();

        DailyScheduleDTO previous = null;
        for (DailyScheduleDTO current : sorted) {
            if (!current.getStartTime().isBefore(current.getEndTime())) {
                throw new IllegalArgumentException("Start time must be before end time on "
                        + current.getDay() + ": " + formatHours(current));
            }

            if (previous != null && previous.getDay() == current.getDay()) {
                //A duplicate is also an overlap, so it is checked first to give the clearer message
                if (previous.getStartTime().equals(current.getStartTime())
                        && previous.getEndTime().equals(current.getEndTime())) {
                    throw new IllegalArgumentException("Duplicate shift on "
                            + current.getDay() + ": " + formatHours(current));
                }
                if (current.getStartTime().isBefore(previous.getEndTime())) {
                    throw new IllegalArgumentException("Overlapping shifts on "
                            + current.getDay() + ": " + formatHours(previous) + " and " + formatHours(current));
                }
            }
            previous = current;
        }
    }

    private String formatHours(DailyScheduleDTO shift) {
        return shift.getStartTime() + "-" + shift.getEndTime();
    }
}
