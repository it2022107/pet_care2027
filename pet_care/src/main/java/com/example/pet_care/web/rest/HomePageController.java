package com.example.pet_care.web.rest;


import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomePageController {


    @GetMapping("/")
    public String showHomePage() {
        return "homepage";
    }

    @GetMapping("/login")
    public String showLoginPage(final Model model) { //model to be used for error message, in the future
        return "login";
    }

    @GetMapping("/logout")
    public String showLogoutPage() {
        return "logout";
    }

    @GetMapping("/profile")
    public String showProfilePage() {
        return "profile";
    }
}
