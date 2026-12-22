package com.example.pet_care.core.service;

import com.example.pet_care.core.model.*;
import com.example.pet_care.core.repository.*;
import com.example.pet_care.core.service.dto.request.AdminRegistrationDTO;
import com.example.pet_care.core.service.dto.request.OwnerRegistrationDTO;
import com.example.pet_care.core.service.dto.request.VetRegistrationDTO;
import com.example.pet_care.core.service.dto.response.AdminAccountDTO;
import com.example.pet_care.core.service.dto.response.OwnerAccountDTO;
import com.example.pet_care.core.service.dto.response.VetAccountDTO;
import com.example.pet_care.core.service.fileStorage.FileStorageService;
import com.example.pet_care.core.service.fileStorage.StoredFileCleanup;
import com.example.pet_care.core.service.mapper.AdminMapper;
import com.example.pet_care.core.service.mapper.OwnerMapper;
import com.example.pet_care.core.service.mapper.VetMapper;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.startsWith;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class AccountServiceTest {

    private static final Long USER_ID = 42L;

    private final OwnerRepository ownerRepository = mock(OwnerRepository.class);
    private final VetRepository vetRepository = mock(VetRepository.class);
    private final AdminRepository adminRepository = mock(AdminRepository.class);
    private final AppUserRepository appUserRepository = mock(AppUserRepository.class);
    private final ServiceTypeRepository serviceTypeRepository = mock(ServiceTypeRepository.class);
    private final VetDocumentRepository vetDocumentRepository = mock(VetDocumentRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final FileStorageService fileStorageService = mock(FileStorageService.class);
    private final StoredFileCleanup storedFileCleanup = mock(StoredFileCleanup.class);

    private final AccountService accountService = new AccountService(
            ownerRepository, vetRepository, adminRepository, appUserRepository,
            serviceTypeRepository, vetDocumentRepository, passwordEncoder,
            fileStorageService, storedFileCleanup,
            new OwnerMapper(), new VetMapper(), new AdminMapper());

    @BeforeEach
    void setUp() {
        when(passwordEncoder.encode("password123")).thenReturn("HASH");
        //The database gives the id on save
        when(ownerRepository.saveAndFlush(any())).thenAnswer(call -> withId(call.getArgument(0)));
        when(vetRepository.saveAndFlush(any())).thenAnswer(call -> withId(call.getArgument(0)));
        when(adminRepository.saveAndFlush(any())).thenAnswer(call -> withId(call.getArgument(0)));
        when(serviceTypeRepository.findAllById(Set.of(1L, 2L))).thenReturn(List.of(
                new ServiceType("Checkup", 30), new ServiceType("Vaccination", 15)));
    }

    // ---- Owner ----

    @Test
    void registerOwner_normalizesLoginDataAndHashesPassword() {
        OwnerAccountDTO result = accountService.registerOwner(ownerDto(), null);

        assertThat(result).isEqualTo(new OwnerAccountDTO(
                USER_ID, "nikos", "nikos@gmail.com", "Nikos", "Papadopoulos", false));

        ArgumentCaptor<Owner> saved = ArgumentCaptor.forClass(Owner.class);
        verify(ownerRepository).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getPasswordHash()).isEqualTo("HASH");
        verifyNoInteractions(fileStorageService);
    }

    @Test
    void registerOwner_withPhoto_storesItAndRegistersCleanup() {
        MultipartFile photo = TestFiles.jpg();

        OwnerAccountDTO result = accountService.registerOwner(ownerDto(), photo);

        assertThat(result.hasProfilePhoto()).isTrue();
        ArgumentCaptor<String> key = ArgumentCaptor.forClass(String.class);
        verify(fileStorageService).store(eq(photo), key.capture());
        assertThat(key.getValue()).startsWith("profile-photos/" + USER_ID + "/").endsWith(".jpg");
        verify(storedFileCleanup).deleteFileIfRolledBack(key.getValue());
    }

    @Test
    void registerOwner_rejectsTakenUsername() {
        when(appUserRepository.existsByUsername("nikos")).thenReturn(true);

        assertOwnerRejected("Username is taken", null);
    }

    @Test
    void registerOwner_rejectsTakenEmail() {
        when(ownerRepository.existsByEmail("nikos@gmail.com")).thenReturn(true);

        assertOwnerRejected("Owner with such email already exists", null);
    }

    @Test
    void registerOwner_allowsEmailThatAVetUses() {
        when(vetRepository.existsByEmail("nikos@gmail.com")).thenReturn(true);

        assertThat(accountService.registerOwner(ownerDto(), null).email()).isEqualTo("nikos@gmail.com");
    }

    @Test
    void registerOwner_rejectsPhotoThatIsNotAnImage() {
        assertOwnerRejected("The photo must be a JPG or PNG image", TestFiles.fakeJpg());
    }

    //Two people register at the same moment: the checks pass, but the database rejects the second save
    @Test
    void registerOwner_translatesUniqueViolationsFromTheDatabase() {
        doThrow(uniqueViolation(AppUser.UNIQUE_USERNAME), uniqueViolation(Owner.UNIQUE_EMAIL))
                .when(ownerRepository).saveAndFlush(any());

        assertThatThrownBy(() -> accountService.registerOwner(ownerDto(), null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Username is taken");
        assertThatThrownBy(() -> accountService.registerOwner(ownerDto(), null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Owner with such email already exists");
    }

    @Test
    void registerOwner_doesNotHideOtherDatabaseErrors() {
        DataIntegrityViolationException error = uniqueViolation("some_other_constraint");
        doThrow(error).when(ownerRepository).saveAndFlush(any());

        assertThatThrownBy(() -> accountService.registerOwner(ownerDto(), null)).isSameAs(error);
    }

    // ---- Vet ----

    @Test
    void registerVet_savesPendingVetAndItsDocuments() {
        VetAccountDTO result = accountService.registerVet(
                vetDto(), null, TestFiles.pdf(), TestFiles.jpg(), TestFiles.png());

        assertThat(result).isEqualTo(new VetAccountDTO(USER_ID, "maria", "maria@gmail.com",
                "Maria", "Georgiou", false, VetVerificationStatus.PENDING));

        ArgumentCaptor<Vet> vet = ArgumentCaptor.forClass(Vet.class);
        verify(vetRepository).saveAndFlush(vet.capture());
        assertThat(vet.getValue().getPasswordHash()).isEqualTo("HASH");
        assertThat(vet.getValue().getSpecies()).containsExactlyInAnyOrder(Species.CAT, Species.DOG);
        assertThat(vet.getValue().getServiceTypes()).hasSize(2);

        ArgumentCaptor<VetDocument> documents = ArgumentCaptor.forClass(VetDocument.class);
        verify(vetDocumentRepository, times(3)).save(documents.capture());
        assertThat(documents.getAllValues())
                .extracting(VetDocument::getType, VetDocument::getContentType)
                .containsExactlyInAnyOrder(
                        tuple(VetDocumentType.ID_CARD, "application/pdf"),
                        tuple(VetDocumentType.LICENSE, "image/jpeg"),
                        tuple(VetDocumentType.DEGREE, "image/png"));

        //Every stored file must also be removed if the registration is rolled back
        for (VetDocument document : documents.getAllValues()) {
            verify(fileStorageService).store(any(), eq(document.getFilepath()));
            verify(storedFileCleanup).deleteFileIfRolledBack(document.getFilepath());
        }
    }

    @Test
    void registerVet_withPhoto_storesIt() {
        MultipartFile photo = TestFiles.png();

        VetAccountDTO result = accountService.registerVet(
                vetDto(), photo, TestFiles.pdf(), TestFiles.pdf(), TestFiles.pdf());

        assertThat(result.hasProfilePhoto()).isTrue();
        verify(fileStorageService).store(eq(photo), startsWith("profile-photos/" + USER_ID + "/"));
        verify(storedFileCleanup).deleteFileIfRolledBack(startsWith("profile-photos/" + USER_ID + "/"));
    }

    @Test
    void registerVet_rejectsTakenUsername() {
        when(appUserRepository.existsByUsername("maria")).thenReturn(true);

        assertVetRejected("Username is taken", TestFiles.pdf());
    }

    @Test
    void registerVet_rejectsTakenEmail() {
        when(vetRepository.existsByEmail("maria@gmail.com")).thenReturn(true);

        assertVetRejected("Vet with such email already exists", TestFiles.pdf());
    }

    @Test
    void registerVet_rejectsMissingDocument() {
        assertVetRejected("A required document is missing", null);
    }

    @Test
    void registerVet_rejectsDocumentOfWrongType() {
        assertVetRejected("Documents must be PDF, JPG or PNG files", TestFiles.fakeJpg());
    }

    @Test
    void registerVet_rejectsUnknownServiceType() {
        when(serviceTypeRepository.findAllById(Set.of(1L, 2L)))
                .thenReturn(List.of(new ServiceType("Checkup", 30)));

        assertVetRejected("Unknown service type", TestFiles.pdf());
    }

    @Test
    void registerVet_translatesEmailViolationFromTheDatabase() {
        doThrow(uniqueViolation(Vet.UNIQUE_EMAIL)).when(vetRepository).saveAndFlush(any());

        assertThatThrownBy(() -> accountService.registerVet(
                vetDto(), null, TestFiles.pdf(), TestFiles.pdf(), TestFiles.pdf()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Vet with such email already exists");
        verifyNoInteractions(fileStorageService);
    }

    // ---- Admin ----

    @Test
    void registerAdmin_normalizesUsernameAndHashesPassword() {
        AdminAccountDTO result = accountService.registerAdmin(adminDto());

        assertThat(result).isEqualTo(new AdminAccountDTO(USER_ID, "boss"));
        ArgumentCaptor<Admin> saved = ArgumentCaptor.forClass(Admin.class);
        verify(adminRepository).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getPasswordHash()).isEqualTo("HASH");
    }

    @Test
    void registerAdmin_rejectsTakenUsername() {
        when(appUserRepository.existsByUsername("boss")).thenReturn(true);

        assertThatThrownBy(() -> accountService.registerAdmin(adminDto()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Username is taken");
        verify(adminRepository, never()).saveAndFlush(any());
    }

    // ---- Helpers ----

    private void assertOwnerRejected(String message, MultipartFile photo) {
        assertThatThrownBy(() -> accountService.registerOwner(ownerDto(), photo))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(message);
        verify(ownerRepository, never()).saveAndFlush(any());
        verify(fileStorageService, never()).store(any(), anyString());
    }

    private void assertVetRejected(String message, MultipartFile degree) {
        assertThatThrownBy(() -> accountService.registerVet(
                vetDto(), null, TestFiles.pdf(), TestFiles.pdf(), degree))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(message);
        verify(vetRepository, never()).saveAndFlush(any());
        verify(fileStorageService, never()).store(any(), anyString());
    }

    private static DataIntegrityViolationException uniqueViolation(String constraint) {
        return new DataIntegrityViolationException("rejected",
                new ConstraintViolationException("rejected", new SQLException(), constraint));
    }

    private static <T extends AppUser> T withId(T user) {
        ReflectionTestUtils.setField(user, "id", USER_ID);
        return user;
    }

    private static OwnerRegistrationDTO ownerDto() {
        OwnerRegistrationDTO dto = new OwnerRegistrationDTO();
        dto.setUsername(" Nikos ");
        dto.setPassword("password123");
        dto.setEmail("Nikos@Gmail.com");
        dto.setPhoneNumber("6900000000");
        dto.setFirstName("Nikos");
        dto.setLastName("Papadopoulos");
        dto.setBirthdate(LocalDate.of(1990, 1, 1));
        dto.setAddress("Test street 1");
        dto.setPostalCode("11111");
        return dto;
    }

    private static VetRegistrationDTO vetDto() {
        VetRegistrationDTO dto = new VetRegistrationDTO();
        dto.setUsername("Maria");
        dto.setPassword("password123");
        dto.setEmail("Maria@gmail.com");
        dto.setPhoneNumber("6900000001");
        dto.setFirstName("Maria");
        dto.setLastName("Georgiou");
        dto.setBirthdate(LocalDate.of(1985, 1, 1));
        dto.setAddress("Test street 2");
        dto.setPostalCode("22222");
        dto.setSpecies(Set.of(Species.CAT, Species.DOG));
        dto.setServiceTypeIds(Set.of(1L, 2L));
        return dto;
    }

    private static AdminRegistrationDTO adminDto() {
        AdminRegistrationDTO dto = new AdminRegistrationDTO();
        dto.setUsername("Boss");
        dto.setPassword("password123");
        return dto;
    }
}
