package com.example.pet_care.core.repository;

import com.example.pet_care.core.model.Pet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PetRepository extends JpaRepository<Pet, Long> {

    public List<Pet> findByOwnerIdAndDeletedAtIsNull(Long ownerId);

    public Optional<Pet> findByOwnerIdAndIdAndDeletedAtIsNull(Long ownerId, Long petId);
}
