package com.example.erpfinancial.controller;

import com.example.erpfinancial.dto.FinancialTransactionRequest;
import com.example.erpfinancial.dto.FinancialTransactionResponse;
import com.example.erpfinancial.dto.PagedResponse;
import com.example.erpfinancial.service.FinancialTransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/transactions")
public class FinancialTransactionController {

    private final FinancialTransactionService transactionService;

    public FinancialTransactionController(FinancialTransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public PagedResponse<FinancialTransactionResponse> list(@RequestParam(defaultValue = "0") int page,
                                                            @RequestParam(defaultValue = "20") int size) {
        return transactionService.list(page, size);
    }

    @GetMapping("/{id}")
    public FinancialTransactionResponse get(@PathVariable UUID id) {
        return transactionService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FinancialTransactionResponse create(@Valid @RequestBody FinancialTransactionRequest request) {
        return transactionService.create(request);
    }

    @PutMapping("/{id}")
    public FinancialTransactionResponse update(@PathVariable UUID id,
                                                @Valid @RequestBody FinancialTransactionRequest request) {
        return transactionService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        transactionService.delete(id);
    }
}
