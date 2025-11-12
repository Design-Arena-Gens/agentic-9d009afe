package com.example.erpfinancial.repository;

import com.example.erpfinancial.domain.Invoice;
import com.example.erpfinancial.domain.InvoiceStatus;
import com.example.erpfinancial.domain.InvoiceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface InvoiceRepository extends JpaRepository<Invoice, UUID>, JpaSpecificationExecutor<Invoice> {

    boolean existsByInvoiceNumberIgnoreCase(String invoiceNumber);
    java.util.Optional<Invoice> findByInvoiceNumberIgnoreCase(String invoiceNumber);

    @Query("select coalesce(sum(i.amount), 0) from Invoice i where i.type = :type and i.status <> 'CANCELLED'")
    BigDecimal sumAmountByType(InvoiceType type);

    @Query("select i from Invoice i where i.dueDate between :start and :end and i.status <> 'CANCELLED'")
    List<Invoice> findActiveBetweenDates(LocalDate start, LocalDate end);

    long countByStatus(InvoiceStatus status);
}
