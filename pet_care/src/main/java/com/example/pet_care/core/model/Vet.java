package com.example.pet_care.core.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Entity
//Email is unique among vets only (an owner may use the same email). Named, see AppUser.
@Table (
        name = "vet",
        uniqueConstraints = @UniqueConstraint(name = Vet.UNIQUE_EMAIL, columnNames = "email")
)

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Vet extends Member {

    public static final String UNIQUE_EMAIL = "uk_vet_email";

    //Changed only through verify() and reject(), so no setter.
    @Enumerated(EnumType.STRING)
    @NotNull
    //its default value should be pending.
    private VetVerificationStatus verificationStatus = VetVerificationStatus.PENDING;

    //a vet can examine N species. A species can be examined by N vets
    //No setter: replacing the whole set breaks Hibernate's tracking. Use addSpecies/removeSpecies.
    @Getter(AccessLevel.NONE)
    @ElementCollection(targetClass = Species.class)
    @CollectionTable(name = "vet_species", joinColumns = @JoinColumn(name = "vet_id"))
    @Enumerated(EnumType.STRING)
    @NotEmpty
    //it is a set so as to not have the same species twice
    private Set<Species> species = new HashSet<>();

    //a vet offers N service types. A service type is offered by N vets.
    //Hibernate creates the link table vet_service_type (vet_id, service_type_id).
    //No setter, same reason as species. Use addServiceType/removeServiceType.
    @Getter(AccessLevel.NONE)
    @ManyToMany
    @JoinTable(name = "vet_service_type",
            joinColumns = @JoinColumn(name = "vet_id"),
            inverseJoinColumns = @JoinColumn(name = "service_type_id"))
    @NotEmpty
    private Set<ServiceType> serviceTypes = new HashSet<>();

    public Vet(String username, String passwordHash, String email, String phoneNumber,
               String firstName, String lastName, LocalDate birthdate,
               String address, String postalCode, Set<Species> species, Set<ServiceType> serviceTypes) {
        super(username, passwordHash, email, phoneNumber, firstName, lastName, birthdate, address, postalCode);
        this.species.addAll(species);
        this.serviceTypes.addAll(serviceTypes);
    }

    //Read-only view. Changes go through addSpecies/removeSpecies.
    public Set<Species> getSpecies() {
        return Collections.unmodifiableSet(species);
    }

    public void addSpecies(Species s) {
        species.add(s);
    }

    public void removeSpecies(Species s) {
        species.remove(s);
    }

    public boolean treats(Species s) {
        return species.contains(s);
    }

    public Set<ServiceType> getServiceTypes() {
        return Collections.unmodifiableSet(serviceTypes);
    }

    public void addServiceType(ServiceType serviceType) {
        serviceTypes.add(serviceType);
    }

    public void removeServiceType(ServiceType serviceType) {
        serviceTypes.remove(serviceType);
    }
//Tha to xrisimopoiisoume sto booking. Gia na emfanizontai oi katalliloi ktiniatroi gia kathe serviceType
    public boolean offers(ServiceType serviceType) {
        return serviceTypes.stream().anyMatch(st -> st.getId().equals(serviceType.getId()));
    }

    public void verify() {
        verificationStatus = VetVerificationStatus.VERIFIED;
    }

    public void reject() {
        verificationStatus = VetVerificationStatus.REJECTED;
    }
}
