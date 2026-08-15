package com.mario.main.controller;

import com.mario.main.model.Booking;
import com.mario.main.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/bookings")
public class AdminBookingController {

    @Autowired
    private BookingRepository bookingRepository;

   
    @GetMapping
    public String listBookings(Model model) {
        model.addAttribute("bookings", bookingRepository.findAll());
        return "admin-bookings";
    }

    
    @PostMapping("/update-status/{id}")
    public String updateStatus(@PathVariable("id") Long id, @RequestParam("status") String status) {
        Booking booking = bookingRepository.findById(id).orElse(null);
        if (booking != null) {
            booking.setBookingStatus(status);
            bookingRepository.save(booking);
        }
        return "redirect:/admin/bookings";
    }

    
    @GetMapping("/delete/{id}")
    public String deleteBooking(@PathVariable("id") Long id) {
        bookingRepository.deleteById(id);
        return "redirect:/admin/bookings";
    }
    
 
    @GetMapping("/accept/{id}")
    public String acceptBooking(@PathVariable("id") Long id) {
        Booking booking = bookingRepository.findById(id).orElse(null);
        if (booking != null) {
            booking.setBookingStatus("CONFIRMED");
            bookingRepository.save(booking);
        }
        return "redirect:/admin/bookings";
    }

   
    @GetMapping("/reject/{id}")
    public String rejectBooking(@PathVariable("id") Long id) {
        Booking booking = bookingRepository.findById(id).orElse(null);
        if (booking != null) {
            booking.setBookingStatus("CANCELLED");
            bookingRepository.save(booking);
        }
        return "redirect:/admin/bookings";
    }
}