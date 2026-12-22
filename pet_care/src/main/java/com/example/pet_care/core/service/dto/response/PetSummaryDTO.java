package com.example.pet_care.core.service.dto.response;

import com.example.pet_care.core.model.Sex;
import com.example.pet_care.core.model.Species;

import java.time.LocalDate;

//The basic details of a pet, sent from the services to the controllers.
//It has no history: that will be in PetDetailsDTO, used only by PetService.viewPetDetails.
//birthdate is null when the owner does not know it (spec 3.1).
//hasPhoto is used instead of the photo's path, because the path is internal.
public record PetSummaryDTO(
        Long id,
        String name,
        Species species,
        Sex sex,
        LocalDate birthdate,
        boolean hasPhoto
) {
}
