package com.example.pet_care.core.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

//An uploaded document is not edited. To replace it, delete it and upload a new one.
@Entity
@Table
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VetDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(nullable = false)
    private Vet vet;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VetDocumentType type;

    @NotNull
    @Column(nullable = false)
    private String filepath;

    @NotNull
    @Column(nullable = false)
    private String contentType; // image/jpg, image/png, application/pdf

    public VetDocument(Vet vet, VetDocumentType type, String filepath, String contentType) {
        this.vet = vet;
        this.type = type;
        this.filepath = filepath;
        this.contentType = contentType;
    }
}
