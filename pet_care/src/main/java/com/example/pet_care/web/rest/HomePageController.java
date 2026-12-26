package com.example.pet_care.web.rest;


import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomePageController {


    @GetMapping("/")
    public String showHomePage() {
        return "homepage";
    }

    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }
}
