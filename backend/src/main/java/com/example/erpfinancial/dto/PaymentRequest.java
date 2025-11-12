package com.example.erpfinancial.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record PaymentRequest(
        UUID id,
        @NotNull UUID invoiceId,
        @NotNull LocalDate paymentDate,
        @NotNull @DecimalMin(value = "0.00") BigDecimal amount,
        @Size(max = 40) String method,
        @Size(max = 80) String reference,
        @Size(max = 255) String notes
) {
}
