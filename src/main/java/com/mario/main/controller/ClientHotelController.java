package com.mario.main.controller;

import com.mario.main.model.Booking;
import com.mario.main.model.Hotel;
import com.mario.main.model.User;
import com.mario.main.repository.BookingRepository;
import com.mario.main.repository.HotelRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/client/hotels")
public class ClientHotelController {

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @GetMapping
    public String showClientHotels(
            @RequestParam(value = "destinationId", required = false) Long destinationId,
            Model model) {

        List<Hotel> hotels;

        if (destinationId != null) {
            hotels = hotelRepository.findByDestinationId(destinationId);
        } else {
            hotels = hotelRepository.findAll();
        }

        model.addAttribute("hotels", hotels);
        return "ClientHotels";
    }

    @GetMapping("/book")
    public String processHotelBooking(
            @RequestParam("hotelId") Long hotelId,
            @RequestParam("acType") String acType,
            @RequestParam("bedType") String bedType,
            @RequestParam("checkIn") String checkIn,
            @RequestParam("checkOut") String checkOut,
            @RequestParam("nights") int nights,
            @RequestParam("totalPrice") double totalPrice,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        User loggedUser = (User) session.getAttribute("loggedUser");

        if (loggedUser == null) {
            redirectAttributes.addFlashAttribute("errorMsg", "Please log in to complete your booking.");
            return "redirect:/client/hotels";
        }

        Hotel hotel = hotelRepository.findById(hotelId).orElse(null);
        if (hotel == null) {
            redirectAttributes.addFlashAttribute("errorMsg", "Selected hotel was not found.");
            return "redirect:/client/hotels";
        }

        try {
            Booking booking = new Booking();
            booking.setCustomerName(loggedUser.getFullName() != null ? loggedUser.getFullName() : loggedUser.getUsername());
            booking.setCustomerEmail(loggedUser.getEmail());
            booking.setCustomerPhone(loggedUser.getPhone());
            booking.setItemType("Hotel");
            booking.setItemName(hotel.getName() + " (" + acType + " - " + bedType + ")");
            booking.setCheckInDate(checkIn);
            booking.setCheckOutDate(checkOut);
            booking.setTotalAmount(totalPrice);
            booking.setBookingStatus("CONFIRMED");

            bookingRepository.save(booking);

            redirectAttributes.addFlashAttribute("successMsg", "Hotel reservation confirmed successfully!");
            return "redirect:/client/profile";
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to confirm reservation: " + e.getMessage());
            return "redirect:/client/hotels";
        }
    }
}