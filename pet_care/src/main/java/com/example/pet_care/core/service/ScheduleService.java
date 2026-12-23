package com.example.pet_care.core.service;

import com.example.pet_care.core.model.Vet;
import com.example.pet_care.core.model.WorkingHours;
import com.example.pet_care.core.repository.VetRepository;
import com.example.pet_care.core.repository.WorkingHoursRepository;
import com.example.pet_care.core.service.dto.request.DailyScheduleDTO;
import com.example.pet_care.core.service.dto.request.WeeklyScheduleDTO;
import com.example.pet_care.core.service.dto.response.DailyScheduleDetailsDTO;
import com.example.pet_care.core.service.dto.response.WeeklyScheduleDetailsDTO;
import com.example.pet_care.core.service.mapper.ScheduleMapper;
import lombok.RequiredArgsConstructor;

import java.time.LocalTime;
import java.util.Optional;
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

        Vet vet = vetRepository.findByIdForUpdate(vetId)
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

    //returns the vet's schedule
    public WeeklyScheduleDetailsDTO getSchedule(Long vetId) {
        Vet vet = vetRepository.findById(vetId)
                .orElseThrow(() -> new IllegalArgumentException("Vet not found"));

        return scheduleMapper.toDetails(workingHoursRepository.findByVetId(vetId));
    }


    //Is for when the vet requests to make changes to his weekly schedule that affect EVERY week's schedule
    //Different than adding a scheduleException -> sick days and vacation
    @Transactional
    public DailyScheduleDetailsDTO updateShift(Long vetId, Long shiftToBeReplacedId, DailyScheduleDTO dailyScheduleDTO) {

        Vet vet = vetRepository.findByIdForUpdate(vetId)
                .orElseThrow(() -> new IllegalArgumentException("Vet not found"));


        WorkingHours shift = workingHoursRepository.findByIdAndVetId(shiftToBeReplacedId, vetId)
                .orElseThrow(() -> new IllegalArgumentException("Shift not found"));



        //Before the setters, so that wrong hours never reach the saved shift
        validateShift(dailyScheduleDTO);

        shift.setDayOfTheWeek(dailyScheduleDTO.getDay());
        shift.setStartTime(dailyScheduleDTO.getStartTime());
        shift.setEndTime(dailyScheduleDTO.getEndTime());


       List<WorkingHours> overlaps = shiftOverlapsWith(vetId, shift);

       if (!overlaps.isEmpty()) {
           shift = mergeShifts(overlaps, shift);

       }

       return scheduleMapper.toDailyDetails(workingHoursRepository.save(shift));

    }


    //Returns the vet's saved shifts that overlap with the new shift. The list is empty if there are none.
    //When a shift is edited, it is skipped by its id, so that it does not overlap with itself.
    //A shift that is not saved yet has no id, so nothing is skipped.
    //Shifts that only touch do not overlap, e.g. 09:00-13:00 and 13:00-17:00.
    private List<WorkingHours> shiftOverlapsWith(Long vetId, WorkingHours shift) {
        return workingHoursRepository.findByVetIdAndDayOfTheWeek(vetId, shift.getDayOfTheWeek()).stream()
                .filter(saved -> !saved.getId().equals(shift.getId()))
                .filter(saved -> saved.getStartTime().isBefore(shift.getEndTime())
                        && shift.getStartTime().isBefore(saved.getEndTime()))
                .toList();
    }

    //merging shifts happens when a vet makes a change to a shift, and the new shift is in between the start time and end time of other shifts.
    //Then, the shifts get merged into one
    private WorkingHours mergeShifts(List<WorkingHours> overlappingShifts, WorkingHours newShift) {

        List<WorkingHours> sorted = overlappingShifts.stream()
                .sorted(Comparator.comparing(WorkingHours::getStartTime))
                .toList();

        LocalTime earliestOverlappingStartTime = sorted.getFirst().getStartTime();
        LocalTime proposedShiftStartTime = newShift.getStartTime(); //is the start time of the shift that the vet submitted
        LocalTime newShiftStartTime; //Is the new start time that will be applied, when the overlapping rows get deleted

        LocalTime latestOverlappingEndTime = sorted.getLast().getEndTime();
        LocalTime proposedShiftEndTime = newShift.getEndTime();
        LocalTime newShiftEndTime;

        if (earliestOverlappingStartTime.isAfter(proposedShiftStartTime)) {
            newShiftStartTime = proposedShiftStartTime;

        }
        else {
            newShiftStartTime = earliestOverlappingStartTime;
        }

        if (latestOverlappingEndTime.isAfter(proposedShiftEndTime)) {
            newShiftEndTime = latestOverlappingEndTime;

        }
        else {
            newShiftEndTime = proposedShiftEndTime;
        }

        workingHoursRepository.deleteAll(overlappingShifts);

        newShift.setStartTime(newShiftStartTime);
        newShift.setEndTime(newShiftEndTime);
        return newShift;
    }

    //For when a vet wants to delete a shift or many shifts. Vet presses delete when on his schedule page.
    public void deleteSchedule(Long vetId, WeeklyScheduleDTO weeklyscheduleDTO) {

    }



    public void addScheduleException() {

    }

    //Checks one shift by itself: it must start before it ends.
    private void validateShift(DailyScheduleDTO shift) {
        if (!shift.getStartTime().isBefore(shift.getEndTime())) {
            throw new IllegalArgumentException("Start time must be before end time on "
                    + shift.getDay() + ": " + formatHours(shift));
        }
    }

    //Checks every shift by itself and then the shifts of one request with each other. It does not read the database.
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
            validateShift(current);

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
