package com.example.pet_care.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.NoArgsConstructor;

@Entity
@Table
@NoArgsConstructor

public class Pet {

    @Id
    @GeneratedValue(strategy= GenerationType.SEQUENCE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Owner owner;

    @NotNull
    @NotBlank
    private String name;

    @Enumerated(EnumType.STRING)
    @NotNull
    private Sex sex;


    //find out what i am gonna do with the deletedAt timestamp









}
