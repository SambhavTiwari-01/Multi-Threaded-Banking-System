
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
            CustomerDashboard customer =
                    dashboardDAO.findDashboardByEmail(
                            authentication.getName()
                    );

            if (customer == null ||
                    customer.accounts().stream().noneMatch(
                            account -> account.accountNumber()
                                    .equals(sourceAccount.trim()))) {

                model.addAttribute(
                        "error",
                        "Invalid source account."
                );

                return "transfer";
            }

            String transactionId = "WEB_" +
                    UUID.randomUUID().toString().replace("-", "");

            transactionService.transfer(
                    transactionId,
                    sourceAccount.trim(),
                    destinationAccount.trim(),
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

