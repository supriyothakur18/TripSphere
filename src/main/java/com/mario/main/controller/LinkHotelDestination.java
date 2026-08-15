package com.mario.main.controller;

import com.mario.main.model.Destination;
import com.mario.main.model.Hotel;
import com.mario.main.repository.DestinationRepository;
import com.mario.main.repository.HotelRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/link-hotel-destination")
public class LinkHotelDestination {

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private DestinationRepository destinationRepository;

    
    @GetMapping
    public String showLinkPage(Model model) {
        model.addAttribute("hotels", hotelRepository.findAll());
        model.addAttribute("destinations", destinationRepository.findAll());
        return "link-hotel-destination";
    }

   
    @PostMapping("/save")
    public String linkHotelToDestination(@RequestParam("hotelId") Long hotelId, 
                                         @RequestParam("destinationId") Long destinationId) {
        Hotel hotel = hotelRepository.findById(hotelId).orElse(null);
        Destination destination = destinationRepository.findById(destinationId).orElse(null);

        if (hotel != null && destination != null) {
            hotel.setDestination(destination);
            hotelRepository.save(hotel);
        }

        return "redirect:/admin/link-hotel-destination";
    }

   
    @GetMapping("/unlink/{id}")
    public String unlinkHotel(@PathVariable("id") Long hotelId) {
        Hotel hotel = hotelRepository.findById(hotelId).orElse(null);
        if (hotel != null) {
            hotel.setDestination(null);
            hotelRepository.save(hotel);
        }
        return "redirect:/admin/link-hotel-destination";
    }
}