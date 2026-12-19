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
public class TransferController {

    private final TransactionService transactionService;
    private final CustomerDashboardDAO dashboardDAO;

    public TransferController(
            TransactionService transactionService,
            CustomerDashboardDAO dashboardDAO) {

        this.transactionService = transactionService;
        this.dashboardDAO = dashboardDAO;
    }

    @GetMapping("/transfer")
    public String showTransferPage() {
        return "transfer";
    }

    @PostMapping("/transfer")
    public String transferMoney(
            @RequestParam String sourceAccount,
            @RequestParam String destinationAccount,
            @RequestParam BigDecimal amount,
            Authentication authentication,
            Model model) {

        try {

            // Validate source account
            if (sourceAccount == null || sourceAccount.trim().isEmpty()) {
                model.addAttribute(
                        "error",
                        "Source account cannot be empty."
                );
                return "transfer";
            }

            // Validate destination account
            if (destinationAccount == null ||
                    destinationAccount.trim().isEmpty()) {

                model.addAttribute(
                        "error",
                        "Destination account cannot be empty."
                );
                return "transfer";
            }

            String source = sourceAccount.trim();
            String destination = destinationAccount.trim();

            // Validate amount
            if (amount == null ||
                    amount.compareTo(BigDecimal.ZERO) <= 0) {

                model.addAttribute(
                        "error",
                        "Amount must be greater than zero."
                );
                return "transfer";
            }

            // Validate decimal places
            if (amount.scale() > 2) {
                model.addAttribute(
                        "error",
                        "Amount cannot have more than two decimal places."
                );
                return "transfer";
            }

            // Prevent same-account transfer
            if (source.equals(destination)) {
                model.addAttribute(
                        "error",
                        "Source and destination accounts cannot be the same."
                );
                return "transfer";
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
                return "transfer";
            }

            // Verify source account ownership
            boolean sourceOwned = customer.accounts().stream()
                    .anyMatch(account ->
                            account.accountNumber().equals(source));

            if (!sourceOwned) {
                model.addAttribute(
                        "error",
                        "You are not authorized to use this source account."
                );
                return "transfer";
            }

            // Verify destination account ownership
            boolean destinationOwned = customer.accounts().stream()
                    .anyMatch(account ->
                            account.accountNumber().equals(destination));

            if (!destinationOwned) {
                model.addAttribute(
                        "error",
                        "You can only transfer money to your own accounts."
                );
                return "transfer";
            }

            // Generate unique transaction ID
            String transactionId = "WEB_" +
                    UUID.randomUUID().toString().replace("-", "");

            // Execute transfer
            transactionService.transfer(
                    transactionId,
                    source,
                    destination,
                    amount
            );

            model.addAttribute(
                    "success",
                    "Transfer successful! Transaction ID: "
                            + transactionId
            );

        } catch (BankingException e) {

            model.addAttribute("error", e.getMessage());

        } catch (SQLException e) {

            model.addAttribute(
                    "error",
                    "Unable to access customer information."
            );
        }

        return "transfer";
    }
}
