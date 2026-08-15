package com.mario.main.controller;

import com.mario.main.model.Booking;
import com.mario.main.model.Destination;
import com.mario.main.model.Hotel;
import com.mario.main.model.Package;
import com.mario.main.model.User;
import com.mario.main.repository.BookingRepository;
import com.mario.main.repository.DestinationRepository;
import com.mario.main.repository.HotelRepository;
import com.mario.main.repository.PackageRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/client/bookings")
public class ClientBookingController {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private DestinationRepository destinationRepository;

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private PackageRepository packageRepository;

    @GetMapping("/create")
    public String createBooking(@RequestParam(value = "destinationId", required = false) Long destinationId,
                                @RequestParam(value = "hotelId", required = false) Long hotelId,
                                @RequestParam(value = "packageId", required = false) Long packageId,
                                @RequestParam(value = "days", required = false, defaultValue = "1") int days,
                                @RequestParam(value = "nights", required = false, defaultValue = "1") int nights,
                                @RequestParam("totalPrice") double totalPrice,
                                HttpSession session,
                                HttpServletRequest request,
                                RedirectAttributes redirectAttributes) {

        User loggedUser = (User) session.getAttribute("loggedUser");

        if (loggedUser == null) {
            String fullRequestUrl = request.getRequestURI() + "?" + request.getQueryString();
            session.setAttribute("redirectAfterLogin", fullRequestUrl);
            redirectAttributes.addFlashAttribute("errorMsg", "Please log in to complete your booking.");
            return "redirect:/login";
        }

        Booking booking = new Booking();
        booking.setCustomerName(loggedUser.getUsername());
        booking.setCustomerEmail(loggedUser.getEmail());
        booking.setCustomerPhone(loggedUser.getPhone());
        booking.setTotalAmount(totalPrice);
        booking.setBookingStatus("CONFIRMED");
        booking.setCheckInDate(LocalDate.now().toString());

        // FIX: Prioritize Package -> Hotel -> Destination explicitly
        if (packageId != null) {
            Package p = packageRepository.findById(packageId).orElse(null);
            booking.setItemType("Package");
            booking.setItemName(p != null ? p.getTitle() : "Package #" + packageId);
            booking.setCheckOutDate(LocalDate.now().plusDays(p != null ? p.getDurationDays() : days).toString());
        } else if (hotelId != null) {
            Hotel h = hotelRepository.findById(hotelId).orElse(null);
            booking.setItemType("Hotel");
            booking.setItemName(h != null ? h.getName() : "Hotel #" + hotelId);
            booking.setCheckOutDate(LocalDate.now().plusDays(days).toString());
        } else if (destinationId != null) {
            Destination d = destinationRepository.findById(destinationId).orElse(null);
            booking.setItemType("Destination");
            booking.setItemName(d != null ? d.getName() : "Destination #" + destinationId);
            booking.setCheckOutDate(LocalDate.now().plusDays(days).toString());
        }

        bookingRepository.save(booking);

        redirectAttributes.addFlashAttribute("successMsg", "Booking confirmed successfully! View details in your profile.");
        return "redirect:/client/profile";
    }
}