package com.example.pet_care.core.service.mapper;

import com.example.pet_care.core.model.Vet;
import com.example.pet_care.core.service.dto.response.VetAccountDTO;
import org.springframework.stereotype.Component;

//Converts Vet entities to the DTOs that the services return to the controllers.
@Component
public class VetMapper {

    public VetAccountDTO toAccount(Vet vet) {
        return new VetAccountDTO(
                vet.getId(),
                vet.getUsername(),
                vet.getEmail(),
                vet.getFirstName(),
                vet.getLastName(),
                vet.getProfilePhotoPath() != null,
                vet.getVerificationStatus()
        );
    }
}
