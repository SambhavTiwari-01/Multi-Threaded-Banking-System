
package com.banking.controller;

import com.banking.service.CustomerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.sql.SQLException;

@Controller
public class RegistrationController {

    private final CustomerService customerService;

    public RegistrationController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // Display registration page
    @GetMapping("/register")
    public String showRegistrationPage() {
        return "register";
    }

    // Process customer registration
    @PostMapping("/register")
    public String registerCustomer(
            @RequestParam String customerCode,
            @RequestParam String email,
            @RequestParam String password,
            Model model) {

        try {
            boolean registered = customerService.registerCustomer(
                    customerCode,
                    email,
                    password
            );

            if (registered) {
                return "redirect:/login?registered=true";
            }

            model.addAttribute(
                    "error",
                    "Invalid customer details or account already registered."
            );

            return "register";

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());
            return "register";

        } catch (SQLException e) {

            model.addAttribute(
                    "error",
                    "Registration could not be completed. Please try again."
            );

            return "register";
        }
    }
}
