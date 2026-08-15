package com.mario.main.controller;

import com.mario.main.model.Package;
import com.mario.main.repository.PackageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/client/packages")
public class ClientPackageController {

    @Autowired
    private PackageRepository packageRepository;

    @GetMapping
    public String showClientPackages(
            @RequestParam(value = "category", required = false) String category,
            Model model) {

        List<Package> packages;

        if (category != null && !category.trim().isEmpty() && !"ALL".equalsIgnoreCase(category)) {
            packages = packageRepository.findByCategoryIgnoreCase(category.trim());
        } else {
            packages = packageRepository.findAll();
        }

        model.addAttribute("packages", packages);
        model.addAttribute("selectedCategory", category != null ? category : "ALL");

        return "ClientPackages";
    }
}