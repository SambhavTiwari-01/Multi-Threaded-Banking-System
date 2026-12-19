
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
            CustomerDashboard customer =
                    dashboardDAO.findDashboardByEmail(
                            authentication.getName()
                    );

            if (customer == null ||
                    customer.accounts().stream().noneMatch(
                            account -> account.accountNumber()
                                    .equals(accountNumber.trim()))) {

                model.addAttribute(
                        "error",
                        "Invalid account number."
                );

                return "withdraw";
            }

            String transactionId = "WEB_" +
                    UUID.randomUUID().toString().replace("-", "");

            transactionService.withdraw(
                    transactionId,
                    accountNumber.trim(),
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

