package com.example.erpfinancial.repository;

import com.example.erpfinancial.domain.Invoice;
import com.example.erpfinancial.domain.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID>, JpaSpecificationExecutor<Payment> {

    @Query("select coalesce(sum(p.amount), 0) from Payment p where p.paymentDate between :start and :end")
    BigDecimal sumAmountByPeriod(LocalDate start, LocalDate end);

    @Query("select new com.example.erpfinancial.dto.FinancialDashboardResponse$MonthlyCashFlowPoint(" +
            "function('date_format', p.paymentDate, '%Y-%m')," +
            "sum(case when p.amount > 0 and p.invoice.type = 'ACCOUNTS_RECEIVABLE' then p.amount else 0 end)," +
            "sum(case when p.amount > 0 and p.invoice.type = 'ACCOUNTS_PAYABLE' then p.amount else 0 end)) " +
            "from Payment p where p.paymentDate between :start and :end group by function('date_format', p.paymentDate, '%Y-%m') order by function('date_format', p.paymentDate, '%Y-%m')")
    List<com.example.erpfinancial.dto.FinancialDashboardResponse.MonthlyCashFlowPoint> summarizeMonthly(LocalDate start, LocalDate end);

    List<Payment> findByInvoice(Invoice invoice);
}
