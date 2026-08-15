package com.mario.main.controller;

import com.mario.main.model.Review;
import com.mario.main.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/reviews")
public class AdminReviewController {

    @Autowired
    private ReviewRepository reviewRepository;

    @GetMapping
    public String listReviews(Model model) {
        model.addAttribute("reviews", reviewRepository.findAll());
        return "admin-reviews";
    }

    @GetMapping("/approve/{id}")
    public String approveReview(@PathVariable("id") Long id) {
        Review review = reviewRepository.findById(id).orElse(null);
        if (review != null) {
            review.setApproved(true);
            reviewRepository.save(review);
        }
        return "redirect:/admin/reviews";
    }

    @GetMapping("/delete/{id}")
    public String deleteReview(@PathVariable("id") Long id) {
        reviewRepository.deleteById(id);
        return "redirect:/admin/reviews";
    }
}