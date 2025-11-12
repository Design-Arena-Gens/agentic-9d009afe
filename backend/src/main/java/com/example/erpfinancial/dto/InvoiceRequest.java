package com.example.erpfinancial.dto;

import com.example.erpfinancial.domain.InvoiceStatus;
import com.example.erpfinancial.domain.InvoiceType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record InvoiceRequest(
        UUID id,
        @NotBlank @Size(max = 60) String invoiceNumber,
        @NotNull InvoiceType type,
        @NotNull LocalDate issueDate,
        @NotNull LocalDate dueDate,
        @Size(max = 120) String customerName,
        @Size(max = 120) String vendorName,
        @NotNull @DecimalMin(value = "0.00") BigDecimal amount,
        @NotNull InvoiceStatus status,
        @Size(max = 255) String description
) {
}
