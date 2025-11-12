package com.example.erpfinancial.mapper;

import com.example.erpfinancial.domain.*;
import com.example.erpfinancial.dto.*;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class FinancialMapper {

    public AccountResponse toResponse(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getCode(),
                account.getName(),
                account.getType(),
                account.getDescription(),
                account.getParent() != null ? account.getParent().getId() : null,
                account.getParent() != null ? account.getParent().getCode() : null
        );
    }

    public FinancialTransactionResponse toResponse(FinancialTransaction transaction) {
        List<TransactionEntryResponse> entries = transaction.getEntries().stream()
                .map(this::toResponse)
                .toList();
        return new FinancialTransactionResponse(
                transaction.getId(),
                transaction.getTransactionDate(),
                transaction.getDescription(),
                transaction.getReference(),
                transaction.getTotalDebit(),
                transaction.getTotalCredit(),
                entries
        );
    }

    public TransactionEntryResponse toResponse(TransactionEntry entry) {
        Account account = entry.getAccount();
        return new TransactionEntryResponse(
                entry.getId(),
                account.getId(),
                account.getCode(),
                account.getName(),
                entry.getDebit(),
                entry.getCredit()
        );
    }

    public InvoiceResponse toResponse(Invoice invoice, BigDecimal paidAmount) {
        BigDecimal outstanding = invoice.getAmount().subtract(paidAmount);
        return new InvoiceResponse(
                invoice.getId(),
                invoice.getInvoiceNumber(),
                invoice.getType(),
                invoice.getIssueDate(),
                invoice.getDueDate(),
                invoice.getCustomerName(),
                invoice.getVendorName(),
                invoice.getAmount(),
                invoice.getStatus(),
                invoice.getDescription(),
                paidAmount,
                outstanding.max(BigDecimal.ZERO)
        );
    }

    public PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getInvoice().getId(),
                payment.getInvoice().getInvoiceNumber(),
                payment.getPaymentDate(),
                payment.getAmount(),
                payment.getMethod(),
                payment.getReference(),
                payment.getNotes()
        );
    }
}
