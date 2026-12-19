

package com.banking.dao;

import com.banking.config.DBConnection;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@Repository
public class CustomerDAO {

    // Register customer password
    public boolean registerPassword(
            String customerCode,
            String email,
            String passwordHash) throws SQLException {

        String sql = """
                UPDATE customer
                SET password_hash = ?
                WHERE customer_code = ?
                AND email = ?
                AND status = 'ACTIVE'
                AND password_hash IS NULL
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, passwordHash);
            ps.setString(2, customerCode);
            ps.setString(3, email);

            return ps.executeUpdate() == 1;
        }
    }

    // Find customer for login
    public UserDetails findByEmail(String email) throws SQLException {

        String sql = """
                SELECT email, password_hash
                FROM customer
                WHERE email = ?
                AND status = 'ACTIVE'
                AND password_hash IS NOT NULL
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String customerEmail = rs.getString("email");
                    String passwordHash = rs.getString("password_hash");

                    return User.withUsername(customerEmail)
                            .password(passwordHash)
                            .roles("CUSTOMER")
                            .build();
                }
            }
        }

        return null;
    }
}
