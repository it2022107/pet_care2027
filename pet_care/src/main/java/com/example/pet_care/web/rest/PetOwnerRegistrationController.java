package com.example.pet_care.web.rest;


import com.example.pet_care.core.model.Owner;
import com.example.pet_care.core.model.Pet;
import com.example.pet_care.core.model.PetOwner;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.time.Month;
import java.util.ArrayList;
import java.util.List;

@Controller
public class PetOwnerRegistrationController {

    @GetMapping("/registerOwner")
    public String showPetOwnerRegistration(final Model model) {

        //work for the dropdown calendar
        List<Integer> days = new ArrayList<>();
        for (int i = 1; i < 31; i++) {
            days.add(i);
        }

        // TODO Possible bug with the months that have 30 days and february, will fix another day
        List<Month> months = List.of(Month.values());

        List<Integer> years = new ArrayList<>();
        for (int i = 2026; i>=1950;i--) {
            years.add(i);
        }

        model.addAttribute("days", days);
        model.addAttribute("months", months);
        model.addAttribute("years", years);


        model.addAttribute("owner", new Owner("",
                "", "",
                "", "", "",
                null,"", "" ));

        return "registerOwner.html";

    }


    @PostMapping("/registerOwner")
    public String processPetOwnerRegistration(@ModelAttribute("petOwner") PetOwner petOwner) {
        return null;
    }

    @GetMapping("/registerPet")
    public String showPetRegistration(final Model model) {

        model.addAttribute("pet", new Pet(null, "", null, null, null));
        return "registerPet";
    }

}
