package com.example.erpfinancial.dto;

import com.example.erpfinancial.domain.InvoiceStatus;
import com.example.erpfinancial.domain.InvoiceType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record InvoiceResponse(
        UUID id,
        String invoiceNumber,
        InvoiceType type,
        LocalDate issueDate,
        LocalDate dueDate,
        String customerName,
        String vendorName,
        BigDecimal amount,
        InvoiceStatus status,
        String description,
        BigDecimal paidAmount,
        BigDecimal outstandingAmount
) {
}
