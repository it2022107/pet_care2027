package com.example.pet_care.core.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
//The unique constraint has a fixed name, so AccountService can tell which value was taken
//when the database rejects a registration (see AccountService.translateUniqueViolation).
@Table(uniqueConstraints = @UniqueConstraint(name = AppUser.UNIQUE_USERNAME, columnNames = "username"))
@Inheritance(strategy = InheritanceType.JOINED)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) //required by JPA, not for our own code
public abstract class AppUser {

    public static final String UNIQUE_USERNAME = "uk_app_user_username";

    //id and createdAt are set by Hibernate, so they have no setters.
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Setter
    @NotNull
    @NotBlank
    @Column(nullable = false) //unique: see @Table above
    @Size(max=20)
    private String username;

    //Must always receive an already hashed password, never the raw one.
    @Setter
    @NotNull
    private String passwordHash;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;

    protected AppUser(String username, String passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;
    }
}
