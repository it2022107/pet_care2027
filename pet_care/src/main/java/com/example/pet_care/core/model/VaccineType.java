package com.example.pet_care.core.model;

import lombok.Getter;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

import static com.example.pet_care.core.model.VaccinationRoute.*;

//This is an enumeration. Contains all the vaccines for each pet. All the possible vaccinationRoutes for each pet and vaccine.
@Getter
public enum VaccineType {

    //Dogs
    CANINE_RABIES("Rabies", Species.DOG, EnumSet.of(SUBCUTANEOUS, INTRAMUSCULAR)),
    CANINE_DISTEMPER("Distemper", Species.DOG, EnumSet.of(SUBCUTANEOUS, INTRAMUSCULAR)),
    CANINE_ADENOVIRUS("Adenovirus (Hepatitis)", Species.DOG, EnumSet.of(SUBCUTANEOUS, INTRAMUSCULAR)),
    CANINE_PARVOVIRUS("Parvovirus", Species.DOG, EnumSet.of(SUBCUTANEOUS, INTRAMUSCULAR)),
    CANINE_PARAINFLUENZA("Parainfluenza", Species.DOG, EnumSet.of(SUBCUTANEOUS, INTRAMUSCULAR, INTRANASAL)),
    CANINE_LEPTOSPIROSIS("Leptospirosis", Species.DOG, EnumSet.of(SUBCUTANEOUS, INTRAMUSCULAR)),
    CANINE_BORDETELLA("Bordetella (Kennel cough)", Species.DOG, EnumSet.of(INTRANASAL, ORAL, SUBCUTANEOUS)),
    CANINE_LEISHMANIASIS("Leishmaniasis", Species.DOG, EnumSet.of(SUBCUTANEOUS)),
    CANINE_LYME("Lyme disease", Species.DOG, EnumSet.of(SUBCUTANEOUS)),
    CANINE_INFLUENZA("Canine influenza", Species.DOG, EnumSet.of(SUBCUTANEOUS)),
    CANINE_HERPESVIRUS("Canine herpesvirus", Species.DOG, EnumSet.of(SUBCUTANEOUS)),
    CANINE_MELANOMA("Melanoma", Species.DOG, EnumSet.of(TRANSDERMAL)),

    //Cats
    FELINE_PANLEUKOPENIA("Panleukopenia", Species.CAT, EnumSet.of(SUBCUTANEOUS, INTRAMUSCULAR, INTRANASAL)),
    FELINE_HERPESVIRUS("Herpesvirus (Rhinotracheitis)", Species.CAT, EnumSet.of(SUBCUTANEOUS, INTRAMUSCULAR, INTRANASAL)),
    FELINE_CALICIVIRUS("Calicivirus", Species.CAT, EnumSet.of(SUBCUTANEOUS, INTRAMUSCULAR, INTRANASAL)),
    FELINE_RABIES("Rabies", Species.CAT, EnumSet.of(SUBCUTANEOUS, INTRAMUSCULAR)),
    FELINE_LEUKEMIA("Feline leukemia (FeLV)", Species.CAT, EnumSet.of(SUBCUTANEOUS, TRANSDERMAL)),
    FELINE_CHLAMYDIA("Chlamydia felis", Species.CAT, EnumSet.of(SUBCUTANEOUS, INTRAMUSCULAR)),
    FELINE_BORDETELLA("Bordetella", Species.CAT, EnumSet.of(INTRANASAL)),
    FELINE_FIP("Feline infectious peritonitis (FIP)", Species.CAT, EnumSet.of(INTRANASAL)),

    //Parrots
    AVIAN_POLYOMAVIRUS("Avian polyomavirus", Species.PARROT, EnumSet.of(SUBCUTANEOUS, INTRAMUSCULAR)),
    PACHECOS_DISEASE("Pacheco's disease", Species.PARROT, EnumSet.of(SUBCUTANEOUS, INTRAMUSCULAR));

    private final String name;
    private final Species species;
    private final Set<VaccinationRoute> vaccinationRoutes;

    VaccineType(String name, Species species, Set<VaccinationRoute> vaccinationRoutes) {
        this.name = name;
        this.species = species;
        this.vaccinationRoutes = Collections.unmodifiableSet(vaccinationRoutes);
    }

}
