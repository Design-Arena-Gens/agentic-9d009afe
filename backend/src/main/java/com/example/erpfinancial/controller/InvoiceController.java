package com.example.erpfinancial.controller;

import com.example.erpfinancial.domain.InvoiceStatus;
import com.example.erpfinancial.domain.InvoiceType;
import com.example.erpfinancial.dto.InvoiceRequest;
import com.example.erpfinancial.dto.InvoiceResponse;
import com.example.erpfinancial.dto.PagedResponse;
import com.example.erpfinancial.service.InvoiceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;

    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @GetMapping
    public PagedResponse<InvoiceResponse> list(@RequestParam(value = "type", required = false) InvoiceType type,
                                               @RequestParam(value = "status", required = false) InvoiceStatus status,
                                               @RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "20") int size) {
        return invoiceService.list(type, status, page, size);
    }

    @GetMapping("/{id}")
    public InvoiceResponse get(@PathVariable UUID id) {
        return invoiceService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InvoiceResponse create(@Valid @RequestBody InvoiceRequest request) {
        return invoiceService.create(request);
    }

    @PutMapping("/{id}")
    public InvoiceResponse update(@PathVariable UUID id, @Valid @RequestBody InvoiceRequest request) {
        return invoiceService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        invoiceService.delete(id);
    }
}
