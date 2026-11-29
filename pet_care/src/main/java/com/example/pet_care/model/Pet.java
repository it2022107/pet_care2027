package com.example.pet_care.model;


import jakarta.persistence.*;
import lombok.NoArgsConstructor;

@Entity
@Table
@NoArgsConstructor
public class Pet {

    @Id
    @GeneratedValue(strategy= GenerationType.SEQUENCE)
    private Long id;






}
