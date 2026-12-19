
//
//package com.banking.service;
//
//import com.banking.config.DBConnection;
//import com.banking.exception.BankingException;
//
//import java.math.BigDecimal;
//import java.sql.Connection;
//import java.sql.PreparedStatement;
//import java.sql.ResultSet;
//import java.sql.SQLException;
//
//public class TransactionService {
//
//    public void deposit(String transactionId,
//                        String accountNumber,
//                        BigDecimal amount)
//            throws SQLException, BankingException {
//
//        if (amount == null ||
//                amount.compareTo(BigDecimal.ZERO) <= 0) {
//            throw new BankingException(
//                    "Deposit amount must be greater than zero."
//            );
//        }
//
//        String updateSql = """
//                UPDATE account
//                SET balance = balance + ?
//                WHERE account_number = ?
//                  AND status = 'ACTIVE'
//                """;
//
//        String insertSql = """
//                INSERT INTO transaction_record
//                (transaction_id,  destination_account_id, amount,
//                 txn_type,status)
//                VALUES (?, ?, ?, 'DEPOSIT', 'SUCCESS')
//                """;
//
//        try (Connection con = DBConnection.getConnection()) {
//
//            con.setAutoCommit(false);
//
//            try {
//                // Lock and validate the account.
//                String checkSql = """
//                        SELECT account_id
//                        FROM account
//                        WHERE account_number = ?
//                          AND status = 'ACTIVE'
//                        FOR UPDATE
//                        """;
//
//                int accountId;
//
//                try (PreparedStatement ps =
//                             con.prepareStatement(checkSql)) {
//
//                    ps.setString(1, accountNumber);
//
//                    try (ResultSet rs = ps.executeQuery()) {
//
//                        if (!rs.next()) {
//                            throw new BankingException(
//                                    "Account not found or inactive."
//                            );
//                        }
//
//                        accountId = rs.getInt("account_id");
//                    }
//                }
//
//                // Update account balance.
//                try (PreparedStatement ps =
//                             con.prepareStatement(updateSql)) {
//
//                    ps.setBigDecimal(1, amount);
//                    ps.setString(2, accountNumber);
//
//                    if (ps.executeUpdate() != 1) {
//                        throw new BankingException(
//                                "Unable to update account balance."
//                        );
//                    }
//                }
//
//                // Record successful transaction.
//                try (PreparedStatement ps =
//                             con.prepareStatement(insertSql)) {
//
//                    ps.setString(1, transactionId);
//                    ps.setInt(2, accountId);
//                    ps.setBigDecimal(3, amount);
//
//                    ps.executeUpdate();
//                }
//
//                con.commit();
//
//                System.out.println("Deposit Successful!");
//                System.out.println("Amount: ₹" + amount);
//
//            } catch (Exception e) {
//
//                con.rollback();
//
//                if (e instanceof BankingException) {
//                    throw (BankingException) e;
//                }
//
//                if (e instanceof SQLException) {
//                    throw (SQLException) e;
//                }
//
//                throw new SQLException(
//                        "Deposit failed.", e
//                );
//
//            } finally {
//                con.setAutoCommit(true);
//            }
//        }
//    }
//}










package com.banking.service;
import java.sql.Statement;
import com.banking.config.DBConnection;
import com.banking.exception.BankingException;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


@Service
public class TransactionService {

    // ==========================================
    // 1. DEPOSIT METHOD
    // ==========================================

    public void deposit(String transactionId,
                        String accountNumber,
                        BigDecimal amount) throws BankingException {

        // Validate input
        validateInput(transactionId, accountNumber, amount);

        String lockSql = """
                SELECT account_id,balance
                FROM account
                WHERE account_number = ?
                AND status = 'ACTIVE'
                FOR UPDATE
                """;

        String updateSql = """
                UPDATE account
                SET balance = balance + ?,
                    version = version + 1
                WHERE account_id = ?
                """;

        String insertSql = """
                INSERT INTO transaction_record
                (transaction_id, txn_type, source_account_id,
                 destination_account_id, amount, status, completed_at)
                VALUES (?, 'DEPOSIT', NULL, ?, ?, 'SUCCESS', CURRENT_TIMESTAMP(6))
                """;

        Connection con = null;

        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            // Check duplicate transaction ID
//            checkDuplicateTransaction(con, transactionId);
            if (isDuplicateTransaction(
                    con, transactionId, "DEPOSIT",
                    null, accountNumber, amount)) {

                con.rollback();
                System.out.println("Transaction already processed. No changes made.");
                return;
            }

            // Lock account
            long accountId;
            BigDecimal balanceBefore;

            try (PreparedStatement ps = con.prepareStatement(lockSql)) {

                ps.setString(1, accountNumber);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        throw new BankingException(
                                "Account not found or account is inactive");
                    }

                    accountId = rs.getLong("account_id");
                    balanceBefore = rs.getBigDecimal("balance");
                    BigDecimal balanceAfter = balanceBefore.add(amount);

                }
            }

            // Update balance
            try (PreparedStatement ps = con.prepareStatement(updateSql)) {

                ps.setBigDecimal(1, amount);
                ps.setLong(2, accountId);

                int rows = ps.executeUpdate();

                if (rows != 1) {
                    throw new BankingException("Deposit balance update failed");
                }
            }

            BigDecimal balanceAfter = balanceBefore.add(amount);

// Record transaction and retrieve generated primary key
            long txnPkId;

            try (PreparedStatement ps = con.prepareStatement(
                    insertSql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, transactionId);
                ps.setLong(2, accountId);
                ps.setBigDecimal(3, amount);

                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {

                    if (rs.next()) {
                        txnPkId = rs.getLong(1);
                    } else {
                        throw new SQLException("Unable to retrieve transaction ID");
                    }
                }
            }

            insertAudit(
                    con,
                    txnPkId,
                    transactionId,
                    accountId,
                    "CREDIT_POSTED",
                    "SUCCEEDED",
                    balanceBefore,
                    balanceAfter,
                    "Deposit successful"
            );

            // Commit transaction
            con.commit();

            System.out.println("Deposit successful!");
            System.out.println("Transaction ID: " + transactionId);
            System.out.println("Account: " + accountNumber);
            System.out.println("Amount: Rs. " + amount);

        } catch (BankingException e) {

            rollback(con);
            throw e;

        } catch (SQLException e) {

            rollback(con);

            throw new BankingException(
                    "Deposit failed: " + e.getMessage());

        } finally {
            closeConnection(con);
        }
    }


    // ==========================================
    // 2. WITHDRAWAL METHOD
    // ==========================================

    public void withdraw(String transactionId,
                         String accountNumber,
                         BigDecimal amount) throws BankingException {

        // Validate input
        validateInput(transactionId, accountNumber, amount);

        String lockSql = """
                SELECT account_id, balance
                FROM account
                WHERE account_number = ?
                AND status = 'ACTIVE'
                FOR UPDATE
                """;

        String updateSql = """
                UPDATE account
                SET balance = balance - ?,
                    version = version + 1
                WHERE account_id = ?
                """;

        String insertSql = """
                INSERT INTO transaction_record
                (transaction_id, txn_type, source_account_id,
                 destination_account_id, amount, status, completed_at)
                VALUES (?, 'WITHDRAWAL', ?, NULL, ?, 'SUCCESS', CURRENT_TIMESTAMP(6))
                """;

        Connection con = null;

        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            // Check duplicate transaction ID
//            checkDuplicateTransaction(con, transactionId);
            if (isDuplicateTransaction(
                    con, transactionId, "WITHDRAWAL",
                    accountNumber, null, amount)) {

                con.rollback();
                System.out.println("Transaction already processed. No changes made.");
                return;
            }

            // Lock account and retrieve balance
            long accountId;
            BigDecimal currentBalance;

            try (PreparedStatement ps = con.prepareStatement(lockSql)) {

                ps.setString(1, accountNumber);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        throw new BankingException(
                                "Account not found or account is inactive");
                    }

                    accountId = rs.getLong("account_id");
                    currentBalance = rs.getBigDecimal("balance");
                }
            }
            BigDecimal balanceAfter = currentBalance.subtract(amount);

            // Check sufficient balance
            if (currentBalance.compareTo(amount) < 0) {

                throw new BankingException(
                        "Insufficient account balance");
            }

            // Deduct amount
            try (PreparedStatement ps = con.prepareStatement(updateSql)) {

                ps.setBigDecimal(1, amount);
                ps.setLong(2, accountId);

                int rows = ps.executeUpdate();

                if (rows != 1) {
                    throw new BankingException("Withdrawal failed");
                }
            }


            long txnPkId;

            try (PreparedStatement ps = con.prepareStatement(
                    insertSql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, transactionId);
                ps.setLong(2, accountId);
                ps.setBigDecimal(3, amount);

                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        txnPkId = rs.getLong(1);
                    } else {
                        throw new SQLException("Unable to retrieve transaction ID");
                    }
                }
            }


            insertAudit(
                    con,
                    txnPkId,
                    transactionId,
                    accountId,
                    "DEBIT_POSTED",
                    "SUCCEEDED",
                    currentBalance,
                    balanceAfter,
                    "Withdrawal successful"
            );

            // Commit transaction
            con.commit();

            System.out.println("Withdrawal successful!");
            System.out.println("Transaction ID: " + transactionId);
            System.out.println("Account: " + accountNumber);
            System.out.println("Amount: Rs. " + amount);

        } catch (BankingException e) {

            rollback(con);
            throw e;

        } catch (SQLException e) {

            rollback(con);

            throw new BankingException(
                    "Withdrawal failed: " + e.getMessage());

        } finally {
            closeConnection(con);
        }
    }


    // ==========================================
    //  3.FUND TRANSFER METHOD
   // ==========================================

    public void transfer(String transactionId,
                         String sourceAccountNumber,
                         String destinationAccountNumber,
                         BigDecimal amount) throws BankingException {

        if (transactionId == null || transactionId.isBlank()
                || transactionId.length() > 64) {
            throw new BankingException("Invalid transaction ID");
        }

        if (sourceAccountNumber == null || sourceAccountNumber.isBlank()
                || sourceAccountNumber.length() > 32
                || destinationAccountNumber == null
                || destinationAccountNumber.isBlank()
                || destinationAccountNumber.length() > 32) {
            throw new BankingException("Invalid account number");
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BankingException("Amount must be greater than zero");
        }

        if (amount.stripTrailingZeros().scale() > 2
                || amount.compareTo(new BigDecimal("9999999999999.99")) > 0) {
            throw new BankingException("Invalid transaction amount");
        }

        if (sourceAccountNumber.equalsIgnoreCase(destinationAccountNumber)) {
            throw new BankingException(
                    "Source and destination accounts cannot be the same");
        }

        // Lock both accounts in ascending account_id order
        String lockSql = """
            SELECT account_id, account_number, balance, status, currency
            FROM account
            WHERE account_number IN (?, ?)
            ORDER BY account_id
            FOR UPDATE
            """;

        String debitSql = """
            UPDATE account
            SET balance = balance - ?,
                version = version + 1
            WHERE account_id = ?
            AND balance >= ?
            """;

        String creditSql = """
            UPDATE account
            SET balance = balance + ?,
                version = version + 1
            WHERE account_id = ?
            """;

        String insertSql = """
            INSERT INTO transaction_record
            (transaction_id, txn_type, source_account_id,
             destination_account_id, amount, status, completed_at)
            VALUES (?, 'TRANSFER', ?, ?, ?, 'SUCCESS', CURRENT_TIMESTAMP(6))
            """;

        Connection con = null;

        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            // Check duplicate transaction ID
//            checkDuplicateTransaction(con, transactionId);
            if (isDuplicateTransaction(
                    con, transactionId, "TRANSFER",
                    sourceAccountNumber, destinationAccountNumber, amount)) {

                con.rollback();
                System.out.println("Transaction already processed. No changes made.");
                return;
            }

            long sourceAccountId = -1;
            long destinationAccountId = -1;

            BigDecimal sourceBalance = null;
            BigDecimal destinationBalance = null;

            String sourceCurrency = null;
            String destinationCurrency = null;

            boolean sourceActive = false;
            boolean destinationActive = false;

            // Lock and retrieve both accounts
            try (PreparedStatement ps = con.prepareStatement(lockSql)) {

                ps.setString(1, sourceAccountNumber);
                ps.setString(2, destinationAccountNumber);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        String accountNumber = rs.getString("account_number");

                        if (accountNumber.equals(sourceAccountNumber)) {
                            sourceAccountId = rs.getLong("account_id");
                            sourceBalance = rs.getBigDecimal("balance");
                            sourceCurrency = rs.getString("currency");
                            sourceActive = "ACTIVE".equals(rs.getString("status"));

                        } else if (accountNumber.equals(destinationAccountNumber)) {
                            destinationAccountId = rs.getLong("account_id");
                            destinationBalance = rs.getBigDecimal("balance");
                            destinationCurrency = rs.getString("currency");
                            destinationActive = "ACTIVE".equals(rs.getString("status"));
                        }
                    }
                }
            }

            BigDecimal sourceBalanceAfter = sourceBalance.subtract(amount);

            BigDecimal destinationBalanceAfter =
                    destinationBalance.add(amount);

            // Check whether both accounts exist
            if (sourceAccountId == -1 || destinationAccountId == -1) {
                throw new BankingException("Source or destination account not found");
            }

            // Check account status
            if (!sourceActive || !destinationActive) {
                throw new BankingException("Both accounts must be ACTIVE");
            }

            // Check currency compatibility
            if (!sourceCurrency.equals(destinationCurrency)) {
                throw new BankingException(
                        "Transfers between different currencies are not supported");
            }

            // Check sufficient balance
            if (sourceBalance.compareTo(amount) < 0) {
                throw new BankingException("Insufficient account balance");
            }

            // Debit money from source account
            try (PreparedStatement ps = con.prepareStatement(debitSql)) {

                ps.setBigDecimal(1, amount);
                ps.setLong(2, sourceAccountId);
                ps.setBigDecimal(3, amount);

                if (ps.executeUpdate() != 1) {
                    throw new BankingException("Source account debit failed");
                }
            }

            // Credit money to destination account
            try (PreparedStatement ps = con.prepareStatement(creditSql)) {

                ps.setBigDecimal(1, amount);
                ps.setLong(2, destinationAccountId);

                if (ps.executeUpdate() != 1) {
                    throw new BankingException("Destination account credit failed");
                }
            }

// Record transfer and retrieve generated primary key
            long txnPkId;

            try (PreparedStatement ps = con.prepareStatement(
                    insertSql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, transactionId);
                ps.setLong(2, sourceAccountId);
                ps.setLong(3, destinationAccountId);
                ps.setBigDecimal(4, amount);

                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {

                    if (rs.next()) {
                        txnPkId = rs.getLong(1);
                    } else {
                        throw new SQLException(
                                "Unable to retrieve transaction ID");
                    }
                }
            }



// Audit source account debit
            insertAudit(
                    con,
                    txnPkId,
                    transactionId,
                    sourceAccountId,
                    "DEBIT_POSTED",
                    "SUCCEEDED",
                    sourceBalance,
                    sourceBalanceAfter,
                    "Fund transfer debit successful"
            );

// Audit destination account credit
            insertAudit(
                    con,
                    txnPkId,
                    transactionId,
                    destinationAccountId,
                    "CREDIT_POSTED",
                    "SUCCEEDED",
                    destinationBalance,
                    destinationBalanceAfter,
                    "Fund transfer credit successful"
            );



            // Commit both balance updates together
            con.commit();

            System.out.println("Fund transfer successful!");
            System.out.println("Transaction ID: " + transactionId);
            System.out.println("From Account: " + sourceAccountNumber);
            System.out.println("To Account: " + destinationAccountNumber);
            System.out.println("Amount: Rs. " + amount);

        } catch (BankingException e) {

            rollback(con);
            throw e;

        } catch (SQLException e) {

            rollback(con);
            throw new BankingException(
                    "Fund transfer failed: " + e.getMessage());

        } finally {
            closeConnection(con);
        }
    }




// ==========================================
// 4. ACCOUNT TRANSACTION HISTORY
// ==========================================

    public void showTransactionHistory(String accountNumber)
            throws BankingException {

        if (accountNumber == null || accountNumber.isBlank()
                || accountNumber.length() > 32) {
            throw new BankingException("Invalid account number");
        }

        String accountSql = """
            SELECT account_id
            FROM account
            WHERE account_number = ?
            """;

        String historySql = """
            SELECT
                tr.transaction_id,
                tr.txn_type,
                CASE
                    WHEN tr.source_account_id = ? THEN 'OUTGOING'
                    ELSE 'INCOMING'
                END AS direction,
                src.account_number AS source_account,
                dst.account_number AS destination_account,
                tr.amount,
                tr.status,
                tr.created_at,
                tr.completed_at
            FROM transaction_record tr
            LEFT JOIN account src
                ON tr.source_account_id = src.account_id
            LEFT JOIN account dst
                ON tr.destination_account_id = dst.account_id
            WHERE tr.source_account_id = ?
               OR tr.destination_account_id = ?
            ORDER BY tr.created_at DESC
            """;

        try (Connection con = DBConnection.getConnection()) {

            long accountId;

            // First, find the account ID
            try (PreparedStatement ps = con.prepareStatement(accountSql)) {

                ps.setString(1, accountNumber);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        throw new BankingException("Account not found");
                    }

                    accountId = rs.getLong("account_id");
                }
            }

            // Retrieve transaction history
            try (PreparedStatement ps = con.prepareStatement(historySql)) {

                ps.setLong(1, accountId);
                ps.setLong(2, accountId);
                ps.setLong(3, accountId);

                try (ResultSet rs = ps.executeQuery()) {

                    System.out.println("\n");
                    System.out.println(" TRANSACTION HISTORY: " + accountNumber);
                    System.out.println(" ");

                    boolean found = false;

                    while (rs.next()) {

                        found = true;

                        System.out.println("\nTransaction ID: "
                                + rs.getString("transaction_id"));

                        System.out.println("Type: "
                                + rs.getString("txn_type"));

                        System.out.println("Direction: "
                                + rs.getString("direction"));

                        System.out.println("From: "
                                + rs.getString("source_account"));

                        System.out.println("To: "
                                + rs.getString("destination_account"));

                        System.out.println("Amount: Rs. "
                                + rs.getBigDecimal("amount"));

                        System.out.println("Status: "
                                + rs.getString("status"));

                        System.out.println("Created At: "
                                + rs.getTimestamp("created_at"));

                        System.out.println("Completed At: "
                                + rs.getTimestamp("completed_at"));

                        System.out.println("----------------------------------");
                    }

                    if (!found) {
                        System.out.println("No transactions found.");
                    }
                }
            }

        } catch (SQLException e) {

            throw new BankingException(
                    "Unable to retrieve transaction history: " + e.getMessage());
        }
    }

    // ==========================================
    // 5. COMMON INPUT VALIDATION
    // ==========================================

    private void validateInput(String transactionId,
                               String accountNumber,
                               BigDecimal amount) throws BankingException {

        // Validate transaction ID
        if (transactionId == null || transactionId.isBlank()) {
            throw new BankingException("Transaction ID cannot be empty");
        }

        if (transactionId.length() > 64) {
            throw new BankingException("Transaction ID cannot exceed 64 characters");
        }

        // Validate account number
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new BankingException("Account number cannot be empty");
        }

        if (accountNumber.length() > 32) {
            throw new BankingException("Account number cannot exceed 32 characters");
        }

        // Validate amount
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BankingException("Amount must be greater than zero");
        }

        // Check decimal precision
        if (amount.stripTrailingZeros().scale() > 2) {
            throw new BankingException(
                    "Amount cannot have more than 2 decimal places");
        }

        // Check maximum database amount: DECIMAL(15,2)
        BigDecimal maxAmount = new BigDecimal("9999999999999.99");

        if (amount.compareTo(maxAmount) > 0) {
            throw new BankingException("Amount exceeds the maximum allowed limit");
        }
    }



    // ==========================================
    // 6. CHECK DUPLICATE TRANSACTION ID
    // ==========================================




    private boolean isDuplicateTransaction(
            Connection con,
            String transactionId,
            String transactionType,
            String sourceAccountNumber,
            String destinationAccountNumber,
            BigDecimal amount)
            throws SQLException, BankingException {

        String sql = """
            SELECT tr.txn_type,
                   src.account_number AS source_account,
                   dst.account_number AS destination_account,
                   tr.amount,
                   tr.status
            FROM transaction_record tr
            LEFT JOIN account src
                ON tr.source_account_id = src.account_id
            LEFT JOIN account dst
                ON tr.destination_account_id = dst.account_id
            WHERE tr.transaction_id = ?
            """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, transactionId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    return false;
                }

                String existingType = rs.getString("txn_type");
                String existingSource = rs.getString("source_account");
                String existingDestination = rs.getString("destination_account");
                BigDecimal existingAmount = rs.getBigDecimal("amount");
                String existingStatus = rs.getString("status");

                boolean sameRequest =
                        transactionType.equals(existingType)
                                && sameAccount(sourceAccountNumber, existingSource)
                                && sameAccount(destinationAccountNumber, existingDestination)
                                && existingAmount.compareTo(amount) == 0;

                if (!sameRequest) {
                    throw new BankingException(
                            "Transaction ID already exists with different details");
                }

                if (!"SUCCESS".equals(existingStatus)) {
                    throw new BankingException(
                            "Transaction ID already exists with status: "
                                    + existingStatus);
                }

                return true;
            }
        }
    }

    private boolean sameAccount(String first, String second) {

        if (first == null || second == null) {
            return first == null && second == null;
        }

        return first.equalsIgnoreCase(second);
    }





    private void insertAudit(Connection con,
                             Long txnPkId,
                             String transactionId,
                             long accountId,
                             String stepName,
                             String eventStatus,
                             BigDecimal balanceBefore,
                             BigDecimal balanceAfter,
                             String detailMessage)
            throws SQLException {

        String sql = """
            INSERT INTO transaction_audit
            (txn_pk_id, transaction_id, account_id,
             step_name, event_status, balance_before,
             balance_after, detail_message, thread_name)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            if (txnPkId == null) {
                ps.setNull(1, java.sql.Types.BIGINT);
            } else {
                ps.setLong(1, txnPkId);
            }

            ps.setString(2, transactionId);
            ps.setLong(3, accountId);
            ps.setString(4, stepName);
            ps.setString(5, eventStatus);
            ps.setBigDecimal(6, balanceBefore);
            ps.setBigDecimal(7, balanceAfter);
            ps.setString(8, detailMessage);
            ps.setString(9, Thread.currentThread().getName());

            ps.executeUpdate();
        }
    }


    // ==========================================
    // 7. ROLLBACK METHOD
    // ==========================================

    private void rollback(Connection con) {

        if (con != null) {

            try {
                con.rollback();

            } catch (SQLException e) {

                System.out.println(
                        "Rollback failed: " + e.getMessage());
            }
        }
    }


    // ==========================================
    // 8. CLOSE DATABASE CONNECTION
    // ==========================================

    private void closeConnection(Connection con) {

        if (con != null) {

            try {
                con.close();

            } catch (SQLException e) {

                System.out.println(
                        "Connection closing failed: " + e.getMessage());
            }
        }
    }
}
