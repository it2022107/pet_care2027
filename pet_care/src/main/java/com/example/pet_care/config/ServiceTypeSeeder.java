package com.example.pet_care.config;

import com.example.pet_care.core.model.ServiceType;
import com.example.pet_care.core.repository.ServiceTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

//Runs once at every startup and inserts the service types of spec 4.3 that are not in the database yet.
//Vets choose from these at sign up, so without them every vet registration fails.
//
//Safe to run many times: a type that already exists (same name) is skipped, never duplicated or changed.
//To add a new type later, add a line to SERVICE_TYPES and restart.
//
//Durations: the spec gives ranges for some types (e.g. Surgery 60–180 min).
//The upper bound is used, so that a booked slot is never too short. Review when the duration logic is decided (spec 7.5, 12).
@Component
@RequiredArgsConstructor
public class ServiceTypeSeeder implements CommandLineRunner {

    //name -> default duration in minutes, in the order of spec 4.3
    private static final Map<String, Integer> SERVICE_TYPES = new LinkedHashMap<>();

    static {
        SERVICE_TYPES.put("General checkup", 30);
        SERVICE_TYPES.put("Vaccination", 20);                 // 15–20
        SERVICE_TYPES.put("Sick visit / consultation", 30);
        SERVICE_TYPES.put("Follow-up", 20);                   // 15–20
        SERVICE_TYPES.put("Diagnostics", 45);                 // 30–45
        SERVICE_TYPES.put("Minor procedure", 30);
        SERVICE_TYPES.put("Dental care", 60);
        SERVICE_TYPES.put("Surgery", 180);                    // 60–180
        SERVICE_TYPES.put("Emergency", 60);                   // 30–60
        SERVICE_TYPES.put("End-of-life care", 60);            // 45–60
    }

    private final ServiceTypeRepository serviceTypeRepository;

    @Override
    @Transactional
    public void run(String... args) {
        Set<String> existing = serviceTypeRepository.findAll().stream()
                .map(ServiceType::getName)
                .collect(Collectors.toSet());

        SERVICE_TYPES.forEach((name, minutes) -> {
            if (!existing.contains(name)) {
                serviceTypeRepository.save(new ServiceType(name, minutes));
            }
        });
    }
}
