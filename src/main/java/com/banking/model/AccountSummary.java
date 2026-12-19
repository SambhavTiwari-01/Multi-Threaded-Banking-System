

package com.banking.model;

import java.math.BigDecimal;

public record AccountSummary(
        String accountNumber,
        String accountType,
        String currency,
        BigDecimal balance,
        String status
) {
}
