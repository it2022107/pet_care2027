package com.example.pet_care.core.service;

import com.example.pet_care.core.model.Owner;
import com.example.pet_care.core.model.Pet;
import com.example.pet_care.core.repository.OwnerRepository;
import com.example.pet_care.core.repository.PetRepository;
import com.example.pet_care.core.service.dto.request.PetRegistrationDTO;
import com.example.pet_care.core.service.dto.response.PetSummaryDTO;
import com.example.pet_care.core.service.fileStorage.FileStorageService;
import com.example.pet_care.core.service.fileStorage.FileTypes;
import com.example.pet_care.core.service.fileStorage.StorageKeys;
import com.example.pet_care.core.service.fileStorage.StoredFileCleanup;
import com.example.pet_care.core.service.mapper.PetMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PetService {

    private final PetRepository petRepository;

    private final OwnerRepository ownerRepository;

    private final FileStorageService fileStorageService;

    private final StoredFileCleanup storedFileCleanup;

    private final PetMapper petMapper;

    @Transactional
    public PetSummaryDTO addPet(Long ownerId, PetRegistrationDTO petRegistrationDTO, MultipartFile petPhoto) {

        //First check that the owner actually exists, so that a pet can be added to their list of pets
        Owner owner = ownerRepository.findById(ownerId)
                 .orElseThrow(() -> new IllegalArgumentException("Owner not found"));

        String name = InputNormalizer.clean(petRegistrationDTO.getName()); //removes extra spaces from the string

        Pet pet = new Pet(
                owner,
                name,
                petRegistrationDTO.getSpecies(),
                petRegistrationDTO.getSex(),
                petRegistrationDTO.getBirthdate()
        );

        petRepository.save(pet);

        String photoExtension = FileTypes.imageExtension(petPhoto);

        if (photoExtension != null) { //browser may send a blank image instead of null so checking if the photoExtension instead is nullable


            String key = StorageKeys.petPhoto(pet.getId(), photoExtension);
            fileStorageService.store(petPhoto, key);
            storedFileCleanup.deleteFileIfRolledBack(key); //if storing the object failed or was rolledback but the image was stored, then remove the image too
            pet.setPhotoPath(key);
        }

        //Converted last, so that hasPhoto is correct.
        return petMapper.toSummary(pet);

    }


    public List<PetSummaryDTO> listOwnerPets(Long ownerId) {
        //Check if the owner exists
        if (!ownerRepository.existsById(ownerId)) {
            throw new IllegalArgumentException("Owner not found");
        }

        return petRepository.findByOwnerIdAndDeletedAtIsNull(ownerId).stream()
                .map(petMapper::toSummary)
                .toList();

    }


    //Returns only the basic details for now.
    //It will return PetDetailsDTO when the vet notes and vaccinations can be loaded.
    public PetSummaryDTO viewPetDetails(Long ownerId, Long petId) {
        return petMapper.toSummary(getOwnedPet(ownerId, petId));
    }

    public Resource loadPetPhoto(Long ownerId, Long petId) {
        Pet pet = getOwnedPet(ownerId, petId);
        if (pet.getPhotoPath() == null) {
            throw new IllegalArgumentException("Pet has no photo");
        }
        return fileStorageService.load(pet.getPhotoPath());
    }



    //For use inside the service only: returns the entity.
    //Same message if the pet does not exist, is deleted, or belongs to another owner,
    //so that nobody can find out which pet ids exist.
    private Pet getOwnedPet(Long ownerId, Long petId) {
        return petRepository.findByOwnerIdAndIdAndDeletedAtIsNull(ownerId, petId)
                .orElseThrow(() -> new IllegalArgumentException("Pet not found"));
    }


    /* Delete pets. Will check this later. As of now, the logic is Delete makes the pet not visible to the owenr
    However, owner and vet can still see the Appointments made for the pet. NOTES and vaccinations cannot be viewed.
    Owners and Vets can only see that an appointment took place with {$petName}. All else gets deleted.

     */
    /* it still has to cancel open appointments and delete the doses, plans, notes and descriptions before calling pet.markDeleted(), all in one @Transactional method.*/
    @Transactional
    public Optional<Pet> deletePet(Long ownerId, Long petId) {
       Pet pet = getOwnedPet(ownerId, petId);

       return null;
    }

}
