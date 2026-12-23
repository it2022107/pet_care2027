package com.example.pet_care.core.repository;

import com.example.pet_care.core.model.Vet;
import com.example.pet_care.core.model.VetVerificationStatus;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface VetRepository extends JpaRepository<Vet, Long> {

    public boolean existsByEmail(String email);

    public Optional<Vet> findByEmail(String email);

    public List<Vet> findByVerificationStatus(VetVerificationStatus vetverificationStatus);

    //Locks the vet's row until the transaction ends, so that two requests cannot change the same vet's schedule at once.
    //Must be called inside a @Transactional method.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Vet v where v.id = :vetId")
    public Optional<Vet> findByIdForUpdate(@Param("vetId") Long vetId);


}
