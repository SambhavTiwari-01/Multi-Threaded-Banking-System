
package com.banking.controller;

import com.banking.dao.CustomerDashboardDAO;
import com.banking.dao.TransactionHistoryDAO;
import com.banking.model.CustomerDashboard;
import com.banking.model.TransactionSummary;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.sql.SQLException;
import java.util.List;

@Controller
public class DashboardController {

    private final CustomerDashboardDAO dashboardDAO;
    private final TransactionHistoryDAO transactionHistoryDAO;

    public DashboardController(
            CustomerDashboardDAO dashboardDAO,
            TransactionHistoryDAO transactionHistoryDAO) {

        this.dashboardDAO = dashboardDAO;
        this.transactionHistoryDAO = transactionHistoryDAO;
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

            List<TransactionSummary> transactions =
                    transactionHistoryDAO.findRecentTransactions(
                            customer.customerId()
                    );

            model.addAttribute("customer", customer);
            model.addAttribute("transactions", transactions);

            return "dashboard";

        } catch (SQLException e) {

            model.addAttribute(
                    "error",
                    "Unable to retrieve dashboard information."
            );

            return "dashboard";
        }
    }
}
