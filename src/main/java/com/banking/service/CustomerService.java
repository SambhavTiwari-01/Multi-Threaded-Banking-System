

package com.banking.service;

import com.banking.dao.CustomerDAO;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.sql.SQLException;

@Service
public class CustomerService {

    private final CustomerDAO customerDAO;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public CustomerService(CustomerDAO customerDAO) {
        this.customerDAO = customerDAO;
    }

    public boolean registerCustomer(
            String customerCode,
            String email,
            String password) throws SQLException {

        if (customerCode == null || customerCode.isBlank()
                || email == null || email.isBlank()
                || password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Enter valid details. Password must contain at least 8 characters."
            );
        }

        String passwordHash = passwordEncoder.encode(password);

        return customerDAO.registerPassword(
                customerCode.trim(),
                email.trim(),
                passwordHash
        );
    }
}
