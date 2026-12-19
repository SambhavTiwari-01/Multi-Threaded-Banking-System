
package com.banking.controller;

import com.banking.dao.CustomerDashboardDAO;
import com.banking.model.CustomerDashboard;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.sql.SQLException;

@Controller
public class DashboardController {

    private final CustomerDashboardDAO dashboardDAO;

    public DashboardController(CustomerDashboardDAO dashboardDAO) {
        this.dashboardDAO = dashboardDAO;
    }

    @GetMapping("/dashboard")
    public String showDashboard(
            Authentication authentication,
            Model model) {

        try {
            String email = authentication.getName();

            CustomerDashboard customer =
                    dashboardDAO.findDashboardByEmail(email);

            if (customer == null) {
                return "redirect:/login?error=true";
            }

            model.addAttribute("customer", customer);

            return "dashboard";

        } catch (SQLException e) {
            model.addAttribute(
                    "error",
                    "Unable to retrieve customer information."
            );

            return "dashboard";
        }
    }
}

