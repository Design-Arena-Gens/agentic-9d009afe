package com.example.erpfinancial.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record FinancialTransactionResponse(
        UUID id,
        LocalDate transactionDate,
        String description,
        String reference,
        BigDecimal totalDebit,
        BigDecimal totalCredit,
        List<TransactionEntryResponse> entries
) {
}
