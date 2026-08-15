package com.mario.main.controller;

import com.mario.main.model.Destination;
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

@Controller
@RequestMapping("/admin/destinations")
public class AdminDestinationController {

    @Autowired
    private DestinationRepository destinationRepository;

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private PackageRepository packageRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @GetMapping
    public String listDestinations(Model model) {
        model.addAttribute("destinations", destinationRepository.findAll());
        model.addAttribute("destination", new Destination());
        return "admin-destinations";
    }

    @PostMapping("/save")
    public String saveDestination(@ModelAttribute("destination") Destination destination) {
        destinationRepository.save(destination);
        return "redirect:/admin/destinations";
    }

    @GetMapping("/edit/{id}")
    public String editDestinationForm(@PathVariable("id") Long id, Model model) {
        Destination destination = destinationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid Destination Id: " + id));
        model.addAttribute("destination", destination);
        model.addAttribute("destinations", destinationRepository.findAll());
        return "admin-destinations";
    }

    @GetMapping("/delete/{id}")
    @Transactional
    public String deleteDestination(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            Destination destination = destinationRepository.findById(id).orElse(null);
            
            if (destination != null) {
                // 1. Detach destination reference from hotels
                hotelRepository.findAll().forEach(hotel -> {
                    if (hotel.getDestination() != null && hotel.getDestination().getId().equals(id)) {
                        hotel.setDestination(null);
                        hotelRepository.save(hotel);
                    }
                });

                // 2. Detach destination reference from packages
                packageRepository.findAll().forEach(pkg -> {
                    if (pkg.getDestination() != null && pkg.getDestination().getId().equals(id)) {
                        pkg.setDestination(null);
                        packageRepository.save(pkg);
                    }
                });

                // 3. Delete any bookings referencing this item
                String namePattern = destination.getName();
                String legacyIdPattern = "Destination Booking #" + id;

                bookingRepository.findAll().forEach(booking -> {
                    if (booking.getItemName() != null && 
                       (booking.getItemName().equalsIgnoreCase(namePattern) || 
                        booking.getItemName().equalsIgnoreCase(legacyIdPattern))) {
                        bookingRepository.delete(booking);
                    }
                });

                // 4. Safely delete the destination
                destinationRepository.deleteById(id);
                redirectAttributes.addFlashAttribute("successMsg", "Destination deleted successfully!");
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", "Destination not found!");
            }
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("errorMsg", "Could not delete destination: " + e.getMessage());
        }
        return "redirect:/admin/destinations";
    }
}