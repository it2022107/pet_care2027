package com.example.pet_care.core.service;

import com.example.pet_care.core.model.Owner;
import com.example.pet_care.core.model.Pet;
import com.example.pet_care.core.model.Sex;
import com.example.pet_care.core.model.Species;
import com.example.pet_care.core.repository.OwnerRepository;
import com.example.pet_care.core.repository.PetRepository;
import com.example.pet_care.core.service.dto.request.PetRegistrationDTO;
import com.example.pet_care.core.service.dto.response.PetSummaryDTO;
import com.example.pet_care.core.service.fileStorage.FileStorageService;
import com.example.pet_care.core.service.fileStorage.StoredFileCleanup;
import com.example.pet_care.core.service.mapper.PetMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

//deletePet is not tested yet, because it is still a stub.
class PetServiceTest {

    private static final Long OWNER_ID = 1L;
    private static final Long PET_ID = 15L;
    private static final LocalDate BIRTHDATE = LocalDate.of(2020, 5, 1);

    private final PetRepository petRepository = mock(PetRepository.class);
    private final OwnerRepository ownerRepository = mock(OwnerRepository.class);
    private final FileStorageService fileStorageService = mock(FileStorageService.class);
    private final StoredFileCleanup storedFileCleanup = mock(StoredFileCleanup.class);
    private final Owner owner = mock(Owner.class);

    private final PetService petService = new PetService(
            petRepository, ownerRepository, fileStorageService, storedFileCleanup, new PetMapper());

    @BeforeEach
    void setUp() {
        when(ownerRepository.findById(OWNER_ID)).thenReturn(Optional.of(owner));
        when(ownerRepository.existsById(OWNER_ID)).thenReturn(true);
        //The database gives the id on save
        when(petRepository.save(any(Pet.class))).thenAnswer(call -> withId(call.getArgument(0)));
    }

    @Test
    void addPet_withoutPhoto_savesPetWithCleanedName() {
        PetSummaryDTO result = petService.addPet(OWNER_ID, petDto("  Mr   Whiskers "), null);

        assertThat(result).isEqualTo(new PetSummaryDTO(
                PET_ID, "Mr Whiskers", Species.CAT, Sex.MALE, BIRTHDATE, false));

        ArgumentCaptor<Pet> saved = ArgumentCaptor.forClass(Pet.class);
        verify(petRepository).save(saved.capture());
        assertThat(saved.getValue().getOwner()).isSameAs(owner);
        verifyNoInteractions(fileStorageService, storedFileCleanup);
    }

    @Test
    void addPet_treatsEmptyPhotoAsNoPhoto() {
        PetSummaryDTO result = petService.addPet(OWNER_ID, petDto("Rex"), TestFiles.empty());

        assertThat(result.hasPhoto()).isFalse();
        verifyNoInteractions(fileStorageService);
    }

    @Test
    void addPet_withPhoto_storesItAndRegistersCleanup() {
        MockMultipartFile photo = TestFiles.png();

        PetSummaryDTO result = petService.addPet(OWNER_ID, petDto("Rex"), photo);

        assertThat(result.hasPhoto()).isTrue();
        ArgumentCaptor<String> key = ArgumentCaptor.forClass(String.class);
        verify(fileStorageService).store(eq(photo), key.capture());
        assertThat(key.getValue()).startsWith("pet-photos/" + PET_ID + "/").endsWith(".png");
        verify(storedFileCleanup).deleteFileIfRolledBack(key.getValue());
    }

    @Test
    void addPet_rejectsPhotoThatIsNotAnImage() {
        assertThatThrownBy(() -> petService.addPet(OWNER_ID, petDto("Rex"), TestFiles.fakeJpg()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The photo must be a JPG or PNG image");
        verifyNoInteractions(fileStorageService);
    }

    @Test
    void addPet_rejectsUnknownOwner() {
        when(ownerRepository.findById(OWNER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> petService.addPet(OWNER_ID, petDto("Rex"), null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Owner not found");
        verify(petRepository, never()).save(any());
    }

    @Test
    void listOwnerPets_returnsSummaries() {
        when(petRepository.findByOwnerIdAndDeletedAtIsNull(OWNER_ID)).thenReturn(List.of(pet()));

        assertThat(petService.listOwnerPets(OWNER_ID))
                .containsExactly(new PetSummaryDTO(PET_ID, "Rex", Species.DOG, Sex.MALE, BIRTHDATE, false));
    }

    @Test
    void listOwnerPets_rejectsUnknownOwner() {
        when(ownerRepository.existsById(OWNER_ID)).thenReturn(false);

        assertThatThrownBy(() -> petService.listOwnerPets(OWNER_ID))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Owner not found");
    }

    @Test
    void viewPetDetails_returnsOwnedPet() {
        givenOwnedPet(pet());

        assertThat(petService.viewPetDetails(OWNER_ID, PET_ID).name()).isEqualTo("Rex");
    }

    //The repository finds nothing if the pet does not exist, is deleted, or has another owner
    @Test
    void viewPetDetails_rejectsPetThatIsNotFoundForTheOwner() {
        assertThatThrownBy(() -> petService.viewPetDetails(OWNER_ID, PET_ID))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Pet not found");
    }

    @Test
    void loadPetPhoto_returnsStoredFile() {
        Pet pet = pet();
        pet.setPhotoPath("pet-photos/15/a.jpg");
        givenOwnedPet(pet);
        Resource file = new ByteArrayResource(new byte[]{1});
        when(fileStorageService.load("pet-photos/15/a.jpg")).thenReturn(file);

        assertThat(petService.loadPetPhoto(OWNER_ID, PET_ID)).isSameAs(file);
    }

    @Test
    void loadPetPhoto_rejectsPetWithoutPhoto() {
        givenOwnedPet(pet());

        assertThatThrownBy(() -> petService.loadPetPhoto(OWNER_ID, PET_ID))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Pet has no photo");
    }

    @Test
    void loadPetPhoto_rejectsPetThatIsNotFoundForTheOwner() {
        assertThatThrownBy(() -> petService.loadPetPhoto(OWNER_ID, PET_ID))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Pet not found");
        verifyNoInteractions(fileStorageService);
    }

    private void givenOwnedPet(Pet pet) {
        when(petRepository.findByOwnerIdAndIdAndDeletedAtIsNull(OWNER_ID, PET_ID)).thenReturn(Optional.of(pet));
    }

    private Pet pet() {
        return withId(new Pet(owner, "Rex", Species.DOG, Sex.MALE, BIRTHDATE));
    }

    private static Pet withId(Pet pet) {
        ReflectionTestUtils.setField(pet, "id", PET_ID);
        return pet;
    }

    private static PetRegistrationDTO petDto(String name) {
        PetRegistrationDTO dto = new PetRegistrationDTO();
        dto.setName(name);
        dto.setSpecies(Species.CAT);
        dto.setSex(Sex.MALE);
        dto.setBirthdate(BIRTHDATE);
        return dto;
    }
}
