package com.example.erpfinancial.service;

import com.example.erpfinancial.domain.InvoiceType;
import com.example.erpfinancial.domain.Payment;
import com.example.erpfinancial.dto.FinancialDashboardResponse;
import com.example.erpfinancial.repository.InvoiceRepository;
import com.example.erpfinancial.repository.PaymentRepository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class FinancialReportService {

    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;

    public FinancialReportService(InvoiceRepository invoiceRepository, PaymentRepository paymentRepository) {
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
    }

    public FinancialDashboardResponse dashboard(LocalDate start, LocalDate end) {
        LocalDate referenceStart = start != null ? start : LocalDate.now().withDayOfMonth(1);
        LocalDate referenceEnd = end != null ? end : referenceStart.plusMonths(5);

        BigDecimal receivables = zeroSafe(invoiceRepository.sumAmountByType(InvoiceType.ACCOUNTS_RECEIVABLE));
        BigDecimal payables = zeroSafe(invoiceRepository.sumAmountByType(InvoiceType.ACCOUNTS_PAYABLE));

        Specification<Payment> periodSpec = (root, cq, cb) -> cb.between(root.get("paymentDate"), referenceStart, referenceEnd);
        List<Payment> payments = paymentRepository.findAll(periodSpec);

        BigDecimal cashIn = payments.stream()
                .filter(payment -> payment.getInvoice().getType() == InvoiceType.ACCOUNTS_RECEIVABLE)
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal cashOut = payments.stream()
                .filter(payment -> payment.getInvoice().getType() == InvoiceType.ACCOUNTS_PAYABLE)
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        var monthly = paymentRepository.summarizeMonthly(referenceStart, referenceEnd);

        return new FinancialDashboardResponse(
                receivables,
                payables,
                cashIn,
                cashOut,
                cashIn.subtract(cashOut),
                monthly
        );
    }

    private BigDecimal zeroSafe(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
