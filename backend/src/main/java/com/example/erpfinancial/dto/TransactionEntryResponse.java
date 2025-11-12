package com.example.erpfinancial.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record TransactionEntryResponse(
        UUID id,
        UUID accountId,
        String accountCode,
        String accountName,
        BigDecimal debit,
        BigDecimal credit
) {
}
