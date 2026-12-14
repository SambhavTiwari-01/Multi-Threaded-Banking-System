
package com.banking.service;

import com.banking.exception.BankingException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class TransactionServiceTest {

    private TransactionService service;

    @BeforeEach
    void setUp() {
        service = new TransactionService();
    }

    @Test
    void shouldRejectZeroWithdrawalAmount() {

        BankingException exception = assertThrows(
                BankingException.class,
                () -> service.withdraw(
                        "TXN_TEST_001",
                        "ACC2004",
                        new BigDecimal("0.00")
                )
        );

        assertEquals(
                "Amount must be greater than zero",
                exception.getMessage()
        );
    }

    @Test
    void shouldRejectNegativeWithdrawalAmount() {

        BankingException exception = assertThrows(
                BankingException.class,
                () -> service.withdraw(
                        "TXN_TEST_002",
                        "ACC2004",
                        new BigDecimal("-500.00")
                )
        );

        assertEquals(
                "Amount must be greater than zero",
                exception.getMessage()
        );
    }

    @Test
    void shouldRejectInvalidDecimalPlaces() {

        BankingException exception = assertThrows(
                BankingException.class,
                () -> service.deposit(
                        "TXN_TEST_003",
                        "ACC1001",
                        new BigDecimal("100.123")
                )
        );

        assertEquals(
                "Amount cannot have more than 2 decimal places",
                exception.getMessage()
        );
    }

    @Test
    void shouldRejectEmptyTransactionId() {

        BankingException exception = assertThrows(
                BankingException.class,
                () -> service.deposit(
                        "",
                        "ACC1001",
                        new BigDecimal("100.00")
                )
        );

        assertEquals(
                "Transaction ID cannot be empty",
                exception.getMessage()
        );
    }

    @Test
    void shouldRejectTransferToSameAccount() {

        BankingException exception = assertThrows(
                BankingException.class,
                () -> service.transfer(
                        "TXN_TEST_005",
                        "ACC1001",
                        "ACC1001",
                        new BigDecimal("500.00")
                )
        );

        assertEquals(
                "Source and destination accounts cannot be the same",
                exception.getMessage()
        );
    }
}
