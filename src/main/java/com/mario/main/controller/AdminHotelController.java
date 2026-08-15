package com.mario.main.controller;

import com.mario.main.model.Hotel;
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
@RequestMapping("/admin/hotels")
public class AdminHotelController {

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private DestinationRepository destinationRepository;

    @Autowired
    private PackageRepository packageRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @GetMapping
    public String listHotels(Model model) {
        model.addAttribute("hotels", hotelRepository.findAll());
        model.addAttribute("destinations", destinationRepository.findAll());
        model.addAttribute("hotel", new Hotel());
        return "admin-hotels";
    }

    @PostMapping("/save")
    public String saveHotel(@ModelAttribute("hotel") Hotel hotel, RedirectAttributes redirectAttributes) {
        try {
            hotelRepository.save(hotel);
            redirectAttributes.addFlashAttribute("successMsg", "Hotel saved successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to save hotel: " + e.getMessage());
        }
        return "redirect:/admin/hotels";
    }

    @GetMapping("/edit/{id}")
    public String editHotelForm(@PathVariable("id") Long id, Model model) {
        Hotel existingHotel = hotelRepository.findById(id).orElse(new Hotel());
        model.addAttribute("hotel", existingHotel);
        model.addAttribute("hotels", hotelRepository.findAll());
        model.addAttribute("destinations", destinationRepository.findAll());
        return "admin-hotels";
    }

    @GetMapping("/delete/{id}")
    @Transactional
    public String deleteHotel(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            Hotel hotel = hotelRepository.findById(id).orElse(null);

            if (hotel != null) {
                // Detach hotel reference from packages
                packageRepository.findAll().forEach(pkg -> {
                    if (pkg.getHotel() != null && pkg.getHotel().getId().equals(id)) {
                        pkg.setHotel(null);
                        packageRepository.save(pkg);
                    }
                });

                // Remove linked bookings
                bookingRepository.findAll().forEach(booking -> {
                    if (booking.getItemName() != null && 
                       (booking.getItemName().equalsIgnoreCase(hotel.getName()) || 
                        booking.getItemName().contains("#" + id))) {
                        bookingRepository.delete(booking);
                    }
                });

                hotelRepository.deleteById(id);
                redirectAttributes.addFlashAttribute("successMsg", "Hotel deleted successfully!");
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", "Hotel not found!");
            }
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("errorMsg", "Could not delete hotel: " + e.getMessage());
        }
        return "redirect:/admin/hotels";
    }
}