package com.mario.main.controller;

import com.mario.main.model.Destination;
import com.mario.main.repository.ClientDestinationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/client/destinations")
public class ClientDestinationController {

    @Autowired
    private ClientDestinationRepository destinationRepository;

    @GetMapping
    public String showClientDestinations(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "category", required = false) String category,
            Model model) {

        List<Destination> destinations;

        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        boolean hasCategory = category != null && !category.trim().isEmpty() && !"ALL".equalsIgnoreCase(category);

        if (hasKeyword && hasCategory) {
            destinations = destinationRepository.findByNameContainingIgnoreCaseAndCategoryIgnoreCase(keyword.trim(), category.trim());
        } else if (hasKeyword) {
            destinations = destinationRepository.findByNameContainingIgnoreCase(keyword.trim());
        } else if (hasCategory) {
            destinations = destinationRepository.findByCategoryIgnoreCase(category.trim());
        } else {
            destinations = destinationRepository.findAll();
        }

        model.addAttribute("destinations", destinations);
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedCategory", category != null ? category : "ALL");

        return "ClientDestinations";
    }
}