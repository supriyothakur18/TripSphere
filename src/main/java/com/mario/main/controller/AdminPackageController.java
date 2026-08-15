package com.mario.main.controller;

import com.mario.main.model.Booking;
import com.mario.main.model.Package;
import com.mario.main.repository.BookingRepository;
import com.mario.main.repository.DestinationRepository;
import com.mario.main.repository.HotelRepository;
import com.mario.main.repository.PackageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/packages")
public class AdminPackageController {

    @Autowired
    private PackageRepository packageRepository;

    @Autowired
    private DestinationRepository destinationRepository;

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @GetMapping
    public String listPackages(Model model) {
        model.addAttribute("packageForm", new Package());
        model.addAttribute("packages", packageRepository.findAll());
        model.addAttribute("destinations", destinationRepository.findAll());
        model.addAttribute("hotels", hotelRepository.findAll());
        return "admin-packages";
    }

    @PostMapping("/save")
    public String savePackage(@ModelAttribute("packageForm") Package pkg) {
        packageRepository.save(pkg);
        return "redirect:/admin/packages";
    }

    @GetMapping("/edit/{id}")
    public String editPackage(@PathVariable("id") Long id, Model model) {
        model.addAttribute("packageForm", packageRepository.findById(id).orElse(new Package()));
        model.addAttribute("packages", packageRepository.findAll());
        model.addAttribute("destinations", destinationRepository.findAll());
        model.addAttribute("hotels", hotelRepository.findAll());
        return "admin-packages";
    }

    @GetMapping("/delete/{id}")
    @Transactional
    public String deletePackage(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            Package pkg = packageRepository.findById(id).orElse(null);
            
            if (pkg != null) {
                String namePattern = pkg.getTitle();
                String legacyIdPattern = "Holiday Package #" + id;

                List<Booking> linkedBookings = bookingRepository.findAll().stream()
                        .filter(b -> b.getItemName() != null && 
                                (b.getItemName().equalsIgnoreCase(namePattern) || 
                                 b.getItemName().equalsIgnoreCase(legacyIdPattern)))
                        .toList();

                if (!linkedBookings.isEmpty()) {
                    bookingRepository.deleteAll(linkedBookings);
                }

                packageRepository.deleteById(id);
                redirectAttributes.addFlashAttribute("successMsg", "Package deleted successfully!");
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", "Package not found!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Could not delete package: " + e.getMessage());
        }
        return "redirect:/admin/packages";
    }
}