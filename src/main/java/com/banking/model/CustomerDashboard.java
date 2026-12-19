
package com.banking.model;

import java.util.List;

public record CustomerDashboard(
        long customerId,
        String customerCode,
        String fullName,
        String email,
        List<AccountSummary> accounts
) {
}

