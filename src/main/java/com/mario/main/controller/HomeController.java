package com.mario.main.controller;

import com.mario.main.model.Package;
import com.mario.main.model.User;
import com.mario.main.repository.DestinationRepository;
import com.mario.main.repository.HotelRepository;
import com.mario.main.repository.PackageRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    @Autowired
    private PackageRepository packageRepository;

    @Autowired
    private DestinationRepository destinationRepository;

    @Autowired
    private HotelRepository hotelRepository;

    @GetMapping({"/", "/index", "/client", "/client/home"})
    public String showHomePage(HttpSession session, Model model) {
        User loggedUser = (User) session.getAttribute("loggedUser");
        model.addAttribute("loggedUser", loggedUser);

        // Fetch all packages and limit to 6 popular packages
        List<Package> popularPackages = packageRepository.findAll().stream()
                .limit(6)
                .toList();

        // Pass 6 popular packages to both index and client views
        model.addAttribute("packages", popularPackages);
        model.addAttribute("destinations", destinationRepository.findAll());
        model.addAttribute("hotels", hotelRepository.findAll());

        return "ClientHome";
    }
}