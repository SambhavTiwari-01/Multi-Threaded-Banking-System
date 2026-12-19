
package com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionSummary(
        String transactionId,
        String transactionType,
        BigDecimal amount,
        String status,
        String sourceAccount,
        String destinationAccount,
        LocalDateTime createdAt
) {
}

