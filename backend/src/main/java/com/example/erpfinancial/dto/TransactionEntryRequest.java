package com.example.erpfinancial.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record TransactionEntryRequest(
        @NotNull UUID accountId,
        @NotNull @DecimalMin(value = "0.00") BigDecimal debit,
        @NotNull @DecimalMin(value = "0.00") BigDecimal credit
) {
}
