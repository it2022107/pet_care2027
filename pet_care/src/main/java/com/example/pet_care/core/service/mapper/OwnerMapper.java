package com.example.pet_care.core.service.mapper;

import com.example.pet_care.core.model.Owner;
import com.example.pet_care.core.service.dto.response.OwnerAccountDTO;
import org.springframework.stereotype.Component;

//Converts Owner entities to the DTOs that the services return to the controllers.
@Component
public class OwnerMapper {

    public OwnerAccountDTO toAccount(Owner owner) {
        return new OwnerAccountDTO(
                owner.getId(),
                owner.getUsername(),
                owner.getEmail(),
                owner.getFirstName(),
                owner.getLastName(),
                owner.getProfilePhotoPath() != null
        );
    }
}
