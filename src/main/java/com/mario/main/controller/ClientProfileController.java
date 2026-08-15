package com.mario.main.controller;

import com.mario.main.model.Booking;
import com.mario.main.model.Review;
import com.mario.main.model.User;
import com.mario.main.repository.BookingRepository;
import com.mario.main.repository.ReviewRepository;
import com.mario.main.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/client/profile")
public class ClientProfileController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @GetMapping
    public String showProfile(HttpSession session, Model model) {
        User sessionUser = (User) session.getAttribute("loggedUser");

        if (sessionUser == null) {
            sessionUser = userRepository.findAll().stream().findFirst().orElse(null);
        }

        if (sessionUser == null) {
            return "redirect:/client";
        }

        User currentUser = userRepository.findById(sessionUser.getId()).orElse(sessionUser);

        // Fetch all bookings associated with the user
        List<Booking> allBookings = bookingRepository.findByCustomerEmail(currentUser.getEmail());

        LocalDate today = LocalDate.now();

        // Filter: Keep ONLY active, non-cancelled, non-expired bookings
        List<Booking> activeBookings = allBookings.stream()
                .filter(b -> b.getBookingStatus() != null && !"CANCELLED".equalsIgnoreCase(b.getBookingStatus().trim()))
                .filter(b -> {
                    if (b.getCheckOutDate() != null && !b.getCheckOutDate().trim().isEmpty()) {
                        try {
                            LocalDate endDate = parseFlexibleDate(b.getCheckOutDate().trim());
                            return !endDate.isBefore(today); // Keep if end date is today or in the future
                        } catch (Exception e) {
                            return true; // Keep if date parsing fails to prevent hiding valid rows
                        }
                    }
                    return true;
                })
                .collect(Collectors.toList());

        long totalReviews = reviewRepository.countByCustomerEmail(currentUser.getEmail());

        model.addAttribute("user", currentUser);
        model.addAttribute("bookings", activeBookings);
        model.addAttribute("totalBookings", allBookings.size());
        model.addAttribute("activeBookings", activeBookings.size());
        model.addAttribute("totalReviews", totalReviews);

        return "ClientProfile";
    }

    // HANDLER FOR CANCEL BOOKING
    @GetMapping("/booking/cancel/{id}")
    public String cancelBooking(@PathVariable("id") Long bookingId, RedirectAttributes redirectAttributes) {
        Booking booking = bookingRepository.findById(bookingId).orElse(null);
        
        if (booking != null) {
            booking.setBookingStatus("CANCELLED");
            bookingRepository.save(booking);
            redirectAttributes.addFlashAttribute("successMsg", "Booking cancelled successfully!");
        } else {
            redirectAttributes.addFlashAttribute("errorMsg", "Booking not found or could not be cancelled.");
        }
        
        return "redirect:/client/profile";
    }

    // HANDLER FOR UPDATING PROFILE INFO (Selective Update)
    @PostMapping("/update-info")
    public String updatePersonalInfo(@RequestParam(value = "username", required = false) String username,
                                     @RequestParam(value = "email", required = false) String email,
                                     @RequestParam(value = "phone", required = false) String phone,
                                     HttpSession session, 
                                     RedirectAttributes redirectAttributes) {
        User sessionUser = (User) session.getAttribute("loggedUser");

        if (sessionUser != null) {
            User currentUser = userRepository.findById(sessionUser.getId()).orElse(null);
            if (currentUser != null) {

                // Update Username if provided
                if (username != null && !username.trim().isEmpty()) {
                    User existing = userRepository.findByUsername(username.trim());
                    if (existing != null && !existing.getId().equals(currentUser.getId())) {
                        redirectAttributes.addFlashAttribute("errorMsg", "User ID (Username) is already taken!");
                        return "redirect:/client/profile";
                    }
                    currentUser.setUsername(username.trim());
                }

                // Update Email if provided
                if (email != null && !email.trim().isEmpty()) {
                    currentUser.setEmail(email.trim());
                }

                // Update Phone if provided
                if (phone != null && !phone.trim().isEmpty()) {
                    currentUser.setPhone(phone.trim());
                }

                userRepository.save(currentUser);
                session.setAttribute("loggedUser", currentUser);
                redirectAttributes.addFlashAttribute("successMsg", "Profile details updated successfully!");
            }
        }
        return "redirect:/client/profile";
    }

    // HANDLER FOR CHANGING PASSWORD
    @PostMapping("/change-password")
    public String changePassword(@RequestParam("currentPassword") String currentPassword,
                                 @RequestParam("newPassword") String newPassword,
                                 @RequestParam("confirmPassword") String confirmPassword,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        User sessionUser = (User) session.getAttribute("loggedUser");

        if (sessionUser != null) {
            User currentUser = userRepository.findById(sessionUser.getId()).orElse(null);
            if (currentUser != null) {
                if (!currentUser.getPassword().equals(currentPassword)) {
                    redirectAttributes.addFlashAttribute("errorMsg", "Current password does not match!");
                    return "redirect:/client/profile";
                }
                if (!newPassword.equals(confirmPassword)) {
                    redirectAttributes.addFlashAttribute("errorMsg", "New passwords do not match!");
                    return "redirect:/client/profile";
                }
                currentUser.setPassword(newPassword);
                userRepository.save(currentUser);
                redirectAttributes.addFlashAttribute("successMsg", "Password updated successfully!");
            }
        }
        return "redirect:/client/profile";
    }

    // HANDLER FOR ADDING REVIEWS
    @PostMapping("/review/add")
    public String addBookingReview(@RequestParam("bookingId") Long bookingId,
                                   @RequestParam("rating") int rating,
                                   @RequestParam("comment") String comment,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        User sessionUser = (User) session.getAttribute("loggedUser");
        Booking booking = bookingRepository.findById(bookingId).orElse(null);

        if (sessionUser != null && booking != null) {
            Review review = new Review();
            review.setCustomerName(sessionUser.getUsername());
            review.setCustomerEmail(sessionUser.getEmail());
            review.setTargetType(booking.getItemType());
            review.setTargetName(booking.getItemName());
            review.setRating(rating);
            review.setReviewText(comment);
            review.setSubmissionDate(LocalDate.now().toString());
            review.setApproved(false);

            reviewRepository.save(review);
            redirectAttributes.addFlashAttribute("successMsg", "Thank you! Your review has been submitted.");
        }
        return "redirect:/client/profile";
    }

    // Utility helper to handle common date formats safely
    private LocalDate parseFlexibleDate(String dateStr) {
        try {
            return LocalDate.parse(dateStr); // Default YYYY-MM-DD
        } catch (Exception e) {
            try {
                return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            } catch (Exception ex) {
                return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("dd-MM-yyyy"));
            }
        }
    }
}