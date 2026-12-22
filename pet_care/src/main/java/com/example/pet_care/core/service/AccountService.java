package com.example.pet_care.core.service;

import com.example.pet_care.core.model.*;
import com.example.pet_care.core.repository.*;
import com.example.pet_care.core.service.dto.response.AdminAccountDTO;
import com.example.pet_care.core.service.dto.request.AdminRegistrationDTO;
import com.example.pet_care.core.service.dto.response.OwnerAccountDTO;
import com.example.pet_care.core.service.dto.request.OwnerRegistrationDTO;
import com.example.pet_care.core.service.dto.response.VetAccountDTO;
import com.example.pet_care.core.service.dto.request.VetRegistrationDTO;
import com.example.pet_care.core.service.fileStorage.FileStorageService;
import com.example.pet_care.core.service.fileStorage.FileTypes;
import com.example.pet_care.core.service.fileStorage.StorageKeys;
import com.example.pet_care.core.service.fileStorage.StoredFileCleanup;
import com.example.pet_care.core.service.mapper.AdminMapper;
import com.example.pet_care.core.service.mapper.OwnerMapper;
import com.example.pet_care.core.service.mapper.VetMapper;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashSet;
import java.util.List;

@Service
//1 owner mporei na einai kai vet! Me to idio email! Kai to antitheto!
//Gia ayto stin prwti selida pou vlepei o xristis, kaleitai na dialeksei metaksy twn:
//Log in as a vet, Log in as an owner, log in as admin.
//Ta username olwn omws twn xristwn einai apolytws monadika.

@RequiredArgsConstructor
public class AccountService {

    private final OwnerRepository ownerRepository;
    private final VetRepository vetRepository;
    private final AdminRepository adminRepository;
    private final AppUserRepository appUserRepository;

    private final ServiceTypeRepository serviceTypeRepository;
    private final VetDocumentRepository vetDocumentRepository;

    private final PasswordEncoder passwordEncoder;

    private final FileStorageService fileStorageService;

    private final StoredFileCleanup storedFileCleanup;

    private final OwnerMapper ownerMapper;
    private final VetMapper vetMapper;
    private final AdminMapper adminMapper;

    @Transactional
    public OwnerAccountDTO registerOwner(OwnerRegistrationDTO dto, MultipartFile photo) {

        //Normalized once and used for both the checks and the saved owner, so they can never differ.
        String username = InputNormalizer.normalize(dto.getUsername());
        String email = InputNormalizer.normalize(dto.getEmail());

        if (appUserRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username is taken");
        }

        if (ownerRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Owner with such email already exists");
        }

        //FileTypes is a class that reads the start of the file to verify its extension. This method returns the type of the file and throws exception when the file is neither jpg or png
        String photoExtension = FileTypes.imageExtension(photo);

        String passwordHash = passwordEncoder.encode(dto.getPassword());

        Owner owner = new Owner(
                username,
                passwordHash,
                email,
                dto.getPhoneNumber(),
                dto.getFirstName(),
                dto.getLastName(),
                dto.getBirthdate(),
                dto.getAddress(),
                dto.getPostalCode()
        );

        try {
            owner = ownerRepository.saveAndFlush(owner);
        } catch (DataIntegrityViolationException e) {
            //Someone took the username or email between the checks above and this save.
            throw translateUniqueViolation(e, "Owner with such email already exists");
        }

        if (photoExtension != null) {
            String key = StorageKeys.profilePhoto(owner.getId(), photoExtension);
            fileStorageService.store(photo, key);
            storedFileCleanup.deleteFileIfRolledBack(key);
            owner.setProfilePhotoPath(key);
        }

        //Converted last, so that hasProfilePhoto is correct.
        return ownerMapper.toAccount(owner);

    }

    @Transactional
    public VetAccountDTO registerVet(VetRegistrationDTO dto, MultipartFile photo,
                           MultipartFile idCard, MultipartFile license, MultipartFile degree) {

        //Normalized once and used for both the checks and the saved vet, so they can never differ.
        String username = InputNormalizer.normalize(dto.getUsername());
        String email = InputNormalizer.normalize(dto.getEmail());

        if (appUserRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username is taken");
        }

        if (vetRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Vet with such email already exists");

        }

        String photoExtension = FileTypes.imageExtension(photo);

        //The 3 identification documents are required (spec 2.3): pdf, jpg or png.
        //Checked before anything is saved, so a missing or wrong file rejects the registration right away.
        String idCardExtension = FileTypes.documentExtension(idCard);
        String licenseExtension = FileTypes.documentExtension(license);
        String degreeExtension = FileTypes.documentExtension(degree);

        //findAllById silently skips ids that don't exist.
        //if any id was not found, the registration is rejected.
        List<ServiceType> serviceTypes = serviceTypeRepository.findAllById(dto.getServiceTypeIds());
        if (serviceTypes.size() != dto.getServiceTypeIds().size()) {
            throw new IllegalArgumentException("Unknown service type");
        }

        String passwordHash = passwordEncoder.encode(dto.getPassword());

        Vet vet = new Vet(
                username,
                passwordHash,
                email,
                dto.getPhoneNumber(),
                dto.getFirstName(),
                dto.getLastName(),
                dto.getBirthdate(),
                dto.getAddress(),
                dto.getPostalCode(),
                dto.getSpecies(),
                new HashSet<>(serviceTypes)
        );

        try {
            vet = vetRepository.saveAndFlush(vet);
        } catch (DataIntegrityViolationException e) {
            //Someone took the username or email between the checks above and this save.
            throw translateUniqueViolation(e, "Vet with such email already exists");
        }

        if (photoExtension != null) {
            String key = StorageKeys.profilePhoto(vet.getId(), photoExtension);
            fileStorageService.store(photo, key);
            storedFileCleanup.deleteFileIfRolledBack(key);
            vet.setProfilePhotoPath(key);
        }

        storeVetDocument(vet, VetDocumentType.ID_CARD, idCard, idCardExtension);
        storeVetDocument(vet, VetDocumentType.LICENSE, license, licenseExtension);
        storeVetDocument(vet, VetDocumentType.DEGREE, degree, degreeExtension);

        //Converted last, so that hasProfilePhoto is correct.
        return vetMapper.toAccount(vet);

    }

    @Transactional
    public AdminAccountDTO registerAdmin(AdminRegistrationDTO dto) {

        //Normalized once and used for both the check and the saved admin, so they can never differ.
        String username = InputNormalizer.normalize(dto.getUsername());

        if (appUserRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username is taken");
        }

        String password = passwordEncoder.encode(dto.getPassword());

        Admin admin = new Admin(
                username,
                password
        );

        try {
           admin = adminRepository.saveAndFlush(admin);
        } catch (DataIntegrityViolationException e) {
            throw (translateUniqueViolation(e, "Username is taken"));
        }

        return adminMapper.toAccount(admin);
    }

    //Stores one identification document and saves its VetDocument row.
    //The vet must already be saved, because the key contains the vet's id.
    //If the registration fails later, the file is deleted by StoredFileCleanup
    //and the VetDocument row is undone by the rollback.
    private void storeVetDocument(Vet vet, VetDocumentType type, MultipartFile file, String extension) {
        String key = StorageKeys.vetDocument(vet.getId(), type, extension);
        fileStorageService.store(file, key);
        storedFileCleanup.deleteFileIfRolledBack(key);
        vetDocumentRepository.save(new VetDocument(vet, type, key, FileTypes.contentType(extension)));
    }

    //The existsBy... checks give the normal error messages. But if two people register with the same
    //username (or email) at the same moment, both pass the checks, and the database rejects the second
    //save with a DataIntegrityViolationException. This turns that into the same message the checks give.
    //The constraint names are fixed in AppUser, Owner and Vet (@Table uniqueConstraints).
    //Any other database error is returned unchanged.
    private RuntimeException translateUniqueViolation(DataIntegrityViolationException e, String emailTakenMessage) {
        String constraint = violatedConstraint(e);
        if (AppUser.UNIQUE_USERNAME.equalsIgnoreCase(constraint)) {
            return new IllegalArgumentException("Username is taken");
        }
        if (Owner.UNIQUE_EMAIL.equalsIgnoreCase(constraint) || Vet.UNIQUE_EMAIL.equalsIgnoreCase(constraint)) {
            return new IllegalArgumentException(emailTakenMessage);
        }
        return e;
    }

    //Name of the database constraint that was violated, or null if it is not known.
    private static String violatedConstraint(DataIntegrityViolationException e) {
        for (Throwable cause = e; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException cve) {
                return cve.getConstraintName();
            }
        }
        return null;
    }

}


