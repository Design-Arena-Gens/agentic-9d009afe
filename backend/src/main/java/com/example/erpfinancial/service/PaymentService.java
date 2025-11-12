package com.example.erpfinancial.service;

import com.example.erpfinancial.domain.Invoice;
import com.example.erpfinancial.domain.InvoiceStatus;
import com.example.erpfinancial.domain.Payment;
import com.example.erpfinancial.dto.PagedResponse;
import com.example.erpfinancial.dto.PaymentRequest;
import com.example.erpfinancial.dto.PaymentResponse;
import com.example.erpfinancial.exception.BusinessRuleException;
import com.example.erpfinancial.exception.ResourceNotFoundException;
import com.example.erpfinancial.mapper.FinancialMapper;
import com.example.erpfinancial.repository.InvoiceRepository;
import com.example.erpfinancial.repository.PaymentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;
    private final FinancialMapper mapper;

    public PaymentService(PaymentRepository paymentRepository,
                          InvoiceRepository invoiceRepository,
                          FinancialMapper mapper) {
        this.paymentRepository = paymentRepository;
        this.invoiceRepository = invoiceRepository;
        this.mapper = mapper;
    }

    public PagedResponse<PaymentResponse> list(UUID invoiceId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "paymentDate"));
        Page<Payment> result;
        if (invoiceId != null) {
            Invoice invoice = findInvoice(invoiceId);
            Specification<Payment> byInvoice = (root, cq, cb) -> cb.equal(root.get("invoice"), invoice);
            result = paymentRepository.findAll(byInvoice, pageable);
        } else {
            result = paymentRepository.findAll(pageable);
        }
        return new PagedResponse<>(
                result.stream().map(mapper::toResponse).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isLast()
        );
    }

    public PaymentResponse get(UUID id) {
        Payment payment = findPayment(id);
        return mapper.toResponse(payment);
    }

    public PaymentResponse create(PaymentRequest request) {
        Invoice invoice = findInvoice(request.invoiceId());
        Payment payment = toEntity(request, new Payment());
        payment.setInvoice(invoice);
        Payment saved = paymentRepository.save(payment);
        updateInvoiceStatus(invoice);
        return mapper.toResponse(saved);
    }

    public PaymentResponse update(UUID id, PaymentRequest request) {
        Payment payment = findPayment(id);
        Invoice invoice = findInvoice(request.invoiceId());
        payment.setInvoice(invoice);
        Payment updated = paymentRepository.save(toEntity(request, payment));
        updateInvoiceStatus(invoice);
        return mapper.toResponse(updated);
    }

    public void delete(UUID id) {
        Payment payment = findPayment(id);
        Invoice invoice = payment.getInvoice();
        paymentRepository.delete(payment);
        updateInvoiceStatus(invoice);
    }

    private Payment findPayment(UUID id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + id));
    }

    private Invoice findInvoice(UUID id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found: " + id));
    }

    private Payment toEntity(PaymentRequest request, Payment payment) {
        if (request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("Payment amount must be positive");
        }
        payment.setPaymentDate(request.paymentDate());
        payment.setAmount(request.amount());
        payment.setMethod(request.method());
        payment.setReference(request.reference());
        payment.setNotes(request.notes());
        return payment;
    }

    private void updateInvoiceStatus(Invoice invoice) {
        BigDecimal paid = paymentRepository.findByInvoice(invoice).stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal amount = invoice.getAmount();
        if (paid.compareTo(BigDecimal.ZERO) == 0) {
            invoice.setStatus(InvoiceStatus.SENT);
        } else if (paid.compareTo(amount) < 0) {
            invoice.setStatus(InvoiceStatus.PARTIALLY_PAID);
        } else {
            invoice.setStatus(InvoiceStatus.PAID);
        }
        invoiceRepository.save(invoice);
    }
}
