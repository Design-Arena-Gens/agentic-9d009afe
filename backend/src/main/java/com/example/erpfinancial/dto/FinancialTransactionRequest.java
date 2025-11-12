package com.example.erpfinancial.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record FinancialTransactionRequest(
        UUID id,
        @NotNull LocalDate transactionDate,
        @NotBlank @Size(max = 160) String description,
        @Size(max = 80) String reference,
        @NotEmpty List<@Valid TransactionEntryRequest> entries
) {
}
