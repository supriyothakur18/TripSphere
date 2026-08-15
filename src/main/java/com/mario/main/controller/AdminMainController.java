package com.mario.main.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminMainController {

    // CHANGE THIS FROM "/" TO "/admin"
    @GetMapping("/admin")
    public String adminHome() {
        return "IndexAdmin"; // Loads templates/IndexAdmin.html
    }
}