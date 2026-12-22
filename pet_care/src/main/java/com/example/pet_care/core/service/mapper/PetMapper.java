package com.example.pet_care.core.service.mapper;

import com.example.pet_care.core.model.Pet;
import com.example.pet_care.core.service.dto.response.PetSummaryDTO;
import org.springframework.stereotype.Component;

//Converts Pet entities to the DTOs that the services return to the controllers.
//It only copies values. Anything that needs the database is loaded by the service first.
@Component
public class PetMapper {
    public PetSummaryDTO toSummary(Pet pet) {
        return new PetSummaryDTO(
                pet.getId(),
                pet.getName(),
                pet.getSpecies(),
                pet.getSex(),
                pet.getBirthdate(),
                pet.getPhotoPath() != null
        );
    }

    //toDetails(...) will be added when the vet notes and vaccinations can be loaded (see PetDetailsDTO).
}
