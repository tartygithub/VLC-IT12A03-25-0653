package com.example.excelapp.controller;

import com.example.excelapp.model.User;
import com.example.excelapp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;

    @Autowired
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error", required = false) String error,
                            @RequestParam(value = "logout", required = false) String logout,
                            Model model) {
        if (error != null) {
            model.addAttribute("errorMessage", "Invalid username or password.");
        }
        if (logout != null) {
            model.addAttribute("successMessage", "You have been logged out successfully.");
        }
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@RequestParam("username") String username,
                               @RequestParam("password") String password,
                               @RequestParam("fullName") String fullName,
                               @RequestParam("email") String email,
                               RedirectAttributes redirectAttributes) {
        try {
            if (username.trim().isEmpty() || password.trim().isEmpty() || fullName.trim().isEmpty() || email.trim().isEmpty()) {
                throw new IllegalArgumentException("All fields are mandatory and cannot be blank!");
            }
            userService.registerNewUser(username, password, fullName, email);
            redirectAttributes.addFlashAttribute("successMessage", "Account created successfully! Please login.");
            return "redirect:/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/register";
        }
    }

    @GetMapping("/profile")
    public String profilePage(Model model, Authentication authentication) {
        if (authentication == null) {
            return "redirect:/login";
        }
        String currentPrincipalName = authentication.getName();
        User user = userService.findByUsername(currentPrincipalName).orElse(null);
        if (user != null) {
            model.addAttribute("user", user);
        } else {
            // Under LDAP or mock mode, user details might not exist in database. Provide empty or default mock values.
            User mockUser = new User();
            mockUser.setUsername(currentPrincipalName);
            mockUser.setFullName("LDAP User / Mock User");
            mockUser.setEmail("ldap@example.com");
            model.addAttribute("user", mockUser);
        }
        return "profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@RequestParam("fullName") String fullName,
                                @RequestParam("email") String email,
                                @RequestParam(value = "newPassword", required = false) String newPassword,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        if (authentication == null) {
            return "redirect:/login";
        }
        String currentPrincipalName = authentication.getName();
        try {
            if (fullName.trim().isEmpty() || email.trim().isEmpty()) {
                throw new IllegalArgumentException("Full Name and Email are mandatory!");
            }
            userService.updateUser(currentPrincipalName, fullName, email, newPassword);
            redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/profile";
    }
}
