package com.example.pet_care.core.service.mapper;

import com.example.pet_care.core.model.Admin;
import com.example.pet_care.core.service.dto.response.AdminAccountDTO;
import org.springframework.stereotype.Component;

//Converts Admin entities to the DTOs that the services return to the controllers.
@Component
public class AdminMapper {

    public AdminAccountDTO toAccount(Admin admin) {
        return new AdminAccountDTO(admin.getId(), admin.getUsername());
    }
}
