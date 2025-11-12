package com.example.erpfinancial.service;

import com.example.erpfinancial.domain.Invoice;
import com.example.erpfinancial.domain.InvoiceStatus;
import com.example.erpfinancial.domain.InvoiceType;
import com.example.erpfinancial.dto.InvoiceRequest;
import com.example.erpfinancial.dto.InvoiceResponse;
import com.example.erpfinancial.dto.PagedResponse;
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
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final FinancialMapper mapper;

    public InvoiceService(InvoiceRepository invoiceRepository,
                          PaymentRepository paymentRepository,
                          FinancialMapper mapper) {
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.mapper = mapper;
    }

    public PagedResponse<InvoiceResponse> list(InvoiceType type, InvoiceStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "issueDate"));
        Specification<Invoice> spec = Specification.where((root, cq, cb) -> cb.conjunction());
        if (type != null) {
            spec = spec.and((root, cq, cb) -> cb.equal(root.get("type"), type));
        }
        if (status != null) {
            spec = spec.and((root, cq, cb) -> cb.equal(root.get("status"), status));
        }
        Page<Invoice> result = invoiceRepository.findAll(spec, pageable);
        return new PagedResponse<>(
                result.stream().map(invoice -> mapper.toResponse(invoice, computePaid(invoice))).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isLast()
        );
    }

    public InvoiceResponse get(UUID id) {
        Invoice invoice = find(id);
        return mapper.toResponse(invoice, computePaid(invoice));
    }

    public InvoiceResponse create(InvoiceRequest request) {
        validateUniqueNumber(request.invoiceNumber(), null);
        Invoice invoice = toEntity(request, new Invoice());
        return mapper.toResponse(invoiceRepository.save(invoice), BigDecimal.ZERO);
    }

    public InvoiceResponse update(UUID id, InvoiceRequest request) {
        Invoice invoice = find(id);
        validateUniqueNumber(request.invoiceNumber(), id);
        Invoice updated = invoiceRepository.save(toEntity(request, invoice));
        return mapper.toResponse(updated, computePaid(updated));
    }

    public void delete(UUID id) {
        if (!invoiceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Invoice not found: " + id);
        }
        invoiceRepository.deleteById(id);
    }

    private Invoice find(UUID id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found: " + id));
    }

    private void validateUniqueNumber(String invoiceNumber, UUID id) {
        var existing = invoiceRepository.findByInvoiceNumberIgnoreCase(invoiceNumber);
        existing.ifPresent(invoice -> {
            if (id == null || !invoice.getId().equals(id)) {
                throw new BusinessRuleException("Invoice number already exists");
            }
        });
    }

    private Invoice toEntity(InvoiceRequest request, Invoice invoice) {
        invoice.setInvoiceNumber(request.invoiceNumber());
        invoice.setType(request.type());
        invoice.setIssueDate(request.issueDate());
        invoice.setDueDate(request.dueDate());
        invoice.setCustomerName(request.customerName());
        invoice.setVendorName(request.vendorName());
        invoice.setAmount(request.amount());
        invoice.setStatus(request.status());
        invoice.setDescription(request.description());
        return invoice;
    }

    private BigDecimal computePaid(Invoice invoice) {
        if (invoice.getId() == null) {
            return BigDecimal.ZERO;
        }
        return paymentRepository.findByInvoice(invoice).stream()
                .map(payment -> payment.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
