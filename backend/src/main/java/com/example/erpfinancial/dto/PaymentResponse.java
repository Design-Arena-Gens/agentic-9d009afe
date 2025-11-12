package com.example.erpfinancial.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record PaymentResponse(
        UUID id,
        UUID invoiceId,
        String invoiceNumber,
        LocalDate paymentDate,
        BigDecimal amount,
        String method,
        String reference,
        String notes
) {
}
