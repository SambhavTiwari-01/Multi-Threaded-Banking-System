package com.banking.controller;

import com.banking.dao.CustomerDashboardDAO;
import com.banking.exception.BankingException;
import com.banking.model.CustomerDashboard;
import com.banking.service.TransactionService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.UUID;

@Controller
public class WithdrawalController {

    private final TransactionService transactionService;
    private final CustomerDashboardDAO dashboardDAO;

    public WithdrawalController(
            TransactionService transactionService,
            CustomerDashboardDAO dashboardDAO) {

        this.transactionService = transactionService;
        this.dashboardDAO = dashboardDAO;
    }

    @GetMapping("/withdraw")
    public String showWithdrawalPage() {
        return "withdraw";
    }

    @PostMapping("/withdraw")
    public String withdrawMoney(
            @RequestParam String accountNumber,
            @RequestParam BigDecimal amount,
            Authentication authentication,
            Model model) {

        try {

            // Validate account number
            if (accountNumber == null || accountNumber.trim().isEmpty()) {
                model.addAttribute(
                        "error",
                        "Account number cannot be empty."
                );
                return "withdraw";
            }

            String account = accountNumber.trim();

            // Validate amount
            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                model.addAttribute(
                        "error",
                        "Amount must be greater than zero."
                );
                return "withdraw";
            }

            // Validate decimal places
            if (amount.scale() > 2) {
                model.addAttribute(
                        "error",
                        "Amount cannot have more than two decimal places."
                );
                return "withdraw";
            }

            // Retrieve authenticated customer
            CustomerDashboard customer =
                    dashboardDAO.findDashboardByEmail(
                            authentication.getName()
                    );

            if (customer == null) {
                model.addAttribute(
                        "error",
                        "Customer information not found."
                );
                return "withdraw";
            }

            // Verify account ownership
            boolean accountOwned = customer.accounts().stream()
                    .anyMatch(a ->
                            a.accountNumber().equals(account));

            if (!accountOwned) {
                model.addAttribute(
                        "error",
                        "Invalid account number or unauthorized access."
                );
                return "withdraw";
            }

            // Generate unique transaction ID
            String transactionId = "WEB_" +
                    UUID.randomUUID().toString().replace("-", "");

            // Execute withdrawal
            transactionService.withdraw(
                    transactionId,
                    account,
                    amount
            );

            model.addAttribute(
                    "success",
                    "Withdrawal successful! Transaction ID: "
                            + transactionId
            );

        } catch (BankingException e) {

            model.addAttribute("error", e.getMessage());

        } catch (SQLException e) {

            model.addAttribute(
                    "error",
                    "Unable to access account information."
            );
        }

        return "withdraw";
    }
}
