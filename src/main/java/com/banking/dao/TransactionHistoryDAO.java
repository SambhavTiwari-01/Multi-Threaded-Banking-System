

package com.banking.dao;

import com.banking.config.DBConnection;
import com.banking.model.TransactionSummary;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Repository
public class TransactionHistoryDAO {

    public List<TransactionSummary> findRecentTransactions(
            long customerId) throws SQLException {

        String sql = """
                SELECT
                    t.transaction_id,
                    t.txn_type,
                    t.amount,
                    t.status,
                    sa.account_number AS source_account,
                    da.account_number AS destination_account,
                    t.created_at
                FROM transaction_record t

                LEFT JOIN account sa
                    ON t.source_account_id = sa.account_id

                LEFT JOIN account da
                    ON t.destination_account_id = da.account_id

                WHERE sa.customer_id = ?
                   OR da.customer_id = ?

                ORDER BY t.created_at DESC
                LIMIT 10
                """;

        List<TransactionSummary> transactions = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, customerId);
            ps.setLong(2, customerId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    transactions.add(new TransactionSummary(
                            rs.getString("transaction_id"),
                            rs.getString("txn_type"),
                            rs.getBigDecimal("amount"),
                            rs.getString("status"),
                            rs.getString("source_account"),
                            rs.getString("destination_account"),
                            rs.getTimestamp("created_at")
                                    .toLocalDateTime()
                    ));
                }
            }
        }

        return transactions;
    }
}
