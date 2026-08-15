package com.mario.main.controller;

import com.mario.main.model.User;
import com.mario.main.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LoginController {

    @Autowired
    private UserRepository userRepository;

    // FIX FOR 405 ERROR: Handles GET requests to /login
    @GetMapping("/login")
    public String showLoginPage(HttpSession session, RedirectAttributes redirectAttributes) {
        if (session.getAttribute("loggedUser") != null) {
            return "redirect:/client";
        }
        redirectAttributes.addFlashAttribute("errorMsg", "Please sign in to proceed with your booking.");
        return "redirect:/client";
    }

    @PostMapping("/login")
    public String handleLogin(@RequestParam("username") String username,
                              @RequestParam("password") String password,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {

        User user = userRepository.findByUsername(username);

        if (user != null && user.getPassword().equals(password)) {
            session.setAttribute("loggedUser", user);
            
            String redirectUrl = (String) session.getAttribute("redirectAfterLogin");
            if (redirectUrl != null) {
                session.removeAttribute("redirectAfterLogin");
                return "redirect:" + redirectUrl;
            }
            
            return "redirect:/client";
        }

        redirectAttributes.addFlashAttribute("errorMsg", "Invalid Username or Password!");
        return "redirect:/client";
    }

    @PostMapping("/register")
    public String handleRegister(@ModelAttribute User user, RedirectAttributes redirectAttributes) {
        if (userRepository.findByUsername(user.getUsername()) != null) {
            redirectAttributes.addFlashAttribute("errorMsg", "Username already taken!");
            return "redirect:/client";
        }

        userRepository.save(user);
        redirectAttributes.addFlashAttribute("successMsg", "Registration successful! Please sign in.");
        return "redirect:/client";
    }

    @GetMapping("/logout")
    public String handleLogout(HttpSession session) {
        session.invalidate();
        return "redirect:/client";
    }
}