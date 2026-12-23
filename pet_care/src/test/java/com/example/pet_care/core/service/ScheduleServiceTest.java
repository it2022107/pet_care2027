package com.example.pet_care.core.service;

import com.example.pet_care.core.model.Days;
import com.example.pet_care.core.model.Vet;
import com.example.pet_care.core.model.WorkingHours;
import com.example.pet_care.core.repository.VetRepository;
import com.example.pet_care.core.repository.WorkingHoursRepository;
import com.example.pet_care.core.service.dto.request.DailyScheduleDTO;
import com.example.pet_care.core.service.dto.request.WeeklyScheduleDTO;
import com.example.pet_care.core.service.dto.response.DailyScheduleDetailsDTO;
import com.example.pet_care.core.service.dto.response.WeeklyScheduleDetailsDTO;
import com.example.pet_care.core.service.mapper.ScheduleMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ScheduleServiceTest {

    private static final Long VET_ID = 1L;

    private final VetRepository vetRepository = mock(VetRepository.class);
    private final WorkingHoursRepository workingHoursRepository = mock(WorkingHoursRepository.class);
    private final Vet vet = mock(Vet.class);

    private final ScheduleService scheduleService =
            new ScheduleService(vetRepository, workingHoursRepository, new ScheduleMapper());

    @BeforeEach
    void setUp() {
        when(vetRepository.findByIdForUpdate(VET_ID)).thenReturn(Optional.of(vet));
        when(workingHoursRepository.saveAll(anyList())).thenAnswer(call -> call.getArgument(0));
    }

    @Test
    void addSchedule_savesEveryShiftForTheVet() {
        scheduleService.addSchedule(VET_ID, week(
                shift(Days.MONDAY, "09:00", "13:00"),
                shift(Days.TUESDAY, "10:00", "14:00")));

        verify(workingHoursRepository).saveAll(ArgumentMatchers.<List<WorkingHours>>argThat(saved -> {
            assertThat(saved)
                    .extracting(WorkingHours::getVet, WorkingHours::getDayOfTheWeek,
                            WorkingHours::getStartTime, WorkingHours::getEndTime)
                    .containsExactly(
                            tuple(vet, Days.MONDAY, LocalTime.of(9, 0), LocalTime.of(13, 0)),
                            tuple(vet, Days.TUESDAY, LocalTime.of(10, 0), LocalTime.of(14, 0)));
            return true;
        }));
    }

    @Test
    void addSchedule_acceptsSplitShift_andReturnsShiftsInOrder() {
        WeeklyScheduleDetailsDTO result = scheduleService.addSchedule(VET_ID, week(
                shift(Days.TUESDAY, "09:00", "14:00"),
                shift(Days.MONDAY, "17:00", "20:00"),
                shift(Days.MONDAY, "09:00", "13:00")));

        assertThat(result.getDailySchedules())
                .extracting(DailyScheduleDetailsDTO::getDay, DailyScheduleDetailsDTO::getStartTime)
                .containsExactly(
                        tuple(Days.MONDAY, LocalTime.of(9, 0)),
                        tuple(Days.MONDAY, LocalTime.of(17, 0)),
                        tuple(Days.TUESDAY, LocalTime.of(9, 0)));
    }

    @Test
    void addSchedule_acceptsShiftsThatOnlyTouch() {
        WeeklyScheduleDetailsDTO result = scheduleService.addSchedule(VET_ID, week(
                shift(Days.MONDAY, "09:00", "13:00"),
                shift(Days.MONDAY, "13:00", "17:00")));

        assertThat(result.getDailySchedules()).hasSize(2);
    }

    @Test
    void addSchedule_acceptsSameHoursOnDifferentDays() {
        WeeklyScheduleDetailsDTO result = scheduleService.addSchedule(VET_ID, week(
                shift(Days.MONDAY, "09:00", "13:00"),
                shift(Days.TUESDAY, "09:00", "13:00")));

        assertThat(result.getDailySchedules()).hasSize(2);
    }

    @Test
    void addSchedule_rejectsDuplicateShift() {
        assertRejected("Duplicate shift on MONDAY: 09:00-13:00",
                shift(Days.MONDAY, "09:00", "13:00"),
                shift(Days.TUESDAY, "09:00", "13:00"),
                shift(Days.MONDAY, "09:00", "13:00"));
    }

    @Test
    void addSchedule_rejectsOverlappingShifts() {
        assertRejected("Overlapping shifts on MONDAY: 09:00-14:00 and 12:00-18:00",
                shift(Days.MONDAY, "12:00", "18:00"),
                shift(Days.MONDAY, "09:00", "14:00"));
    }

    @Test
    void addSchedule_rejectsShiftInsideAnother() {
        assertRejected("Overlapping shifts on MONDAY: 09:00-18:00 and 10:00-11:00",
                shift(Days.MONDAY, "09:00", "18:00"),
                shift(Days.MONDAY, "10:00", "11:00"));
    }

    @Test
    void addSchedule_rejectsStartAfterEnd() {
        assertRejected("Start time must be before end time on MONDAY: 14:00-09:00",
                shift(Days.MONDAY, "14:00", "09:00"));
    }

    @Test
    void addSchedule_rejectsStartEqualToEnd() {
        assertRejected("Start time must be before end time on MONDAY: 09:00-09:00",
                shift(Days.MONDAY, "09:00", "09:00"));
    }

    @Test
    void addSchedule_rejectsVetThatAlreadyHasASchedule() {
        when(workingHoursRepository.existsByVetId(VET_ID)).thenReturn(true);

        assertRejected("Vet already has a schedule", shift(Days.MONDAY, "09:00", "13:00"));
    }

    @Test
    void addSchedule_rejectsUnknownVet() {
        when(vetRepository.findByIdForUpdate(VET_ID)).thenReturn(Optional.empty());

        assertRejected("Vet not found", shift(Days.MONDAY, "09:00", "13:00"));
    }

    private void assertRejected(String message, DailyScheduleDTO... shifts) {
        assertThatThrownBy(() -> scheduleService.addSchedule(VET_ID, week(shifts)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(message);
        verify(workingHoursRepository, never()).saveAll(anyList());
    }

    private static WeeklyScheduleDTO week(DailyScheduleDTO... shifts) {
        WeeklyScheduleDTO dto = new WeeklyScheduleDTO();
        dto.setDailyScheduleList(List.of(shifts));
        return dto;
    }

    private static DailyScheduleDTO shift(Days day, String start, String end) {
        DailyScheduleDTO dto = new DailyScheduleDTO();
        dto.setDay(day);
        dto.setStartTime(LocalTime.parse(start));
        dto.setEndTime(LocalTime.parse(end));
        return dto;
    }
}
