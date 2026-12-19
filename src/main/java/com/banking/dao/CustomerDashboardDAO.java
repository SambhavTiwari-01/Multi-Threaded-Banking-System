
package com.banking.dao;

import com.banking.config.DBConnection;
import com.banking.model.AccountSummary;
import com.banking.model.CustomerDashboard;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Repository
public class CustomerDashboardDAO {

    public CustomerDashboard findDashboardByEmail(String email)
            throws SQLException {

        String sql = """
                SELECT
                    c.customer_id,
                    c.customer_code,
                    c.full_name,
                    c.email,
                    a.account_number,
                    a.account_type,
                    a.currency,
                    a.balance,
                    a.status AS account_status
                FROM customer c
                LEFT JOIN account a
                    ON c.customer_id = a.customer_id
                WHERE c.email = ?
                AND c.status = 'ACTIVE'
                ORDER BY a.account_number
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                CustomerDashboard dashboard = null;
                List<AccountSummary> accounts = new ArrayList<>();

                while (rs.next()) {

                    if (dashboard == null) {
                        dashboard = new CustomerDashboard(
                                rs.getLong("customer_id"),
                                rs.getString("customer_code"),
                                rs.getString("full_name"),
                                rs.getString("email"),
                                accounts
                        );
                    }

                    String accountNumber =
                            rs.getString("account_number");

                    if (accountNumber != null) {
                        accounts.add(new AccountSummary(
                                accountNumber,
                                rs.getString("account_type"),
                                rs.getString("currency"),
                                rs.getBigDecimal("balance"),
                                rs.getString("account_status")
                        ));
                    }
                }

                return dashboard;
            }
        }
    }
}

