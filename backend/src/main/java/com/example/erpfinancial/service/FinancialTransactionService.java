package com.example.erpfinancial.service;

import com.example.erpfinancial.domain.Account;
import com.example.erpfinancial.domain.FinancialTransaction;
import com.example.erpfinancial.domain.TransactionEntry;
import com.example.erpfinancial.dto.FinancialTransactionRequest;
import com.example.erpfinancial.dto.FinancialTransactionResponse;
import com.example.erpfinancial.dto.PagedResponse;
import com.example.erpfinancial.dto.TransactionEntryRequest;
import com.example.erpfinancial.exception.BusinessRuleException;
import com.example.erpfinancial.exception.ResourceNotFoundException;
import com.example.erpfinancial.mapper.FinancialMapper;
import com.example.erpfinancial.repository.AccountRepository;
import com.example.erpfinancial.repository.FinancialTransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@Transactional
public class FinancialTransactionService {

    private final FinancialTransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final FinancialMapper mapper;

    public FinancialTransactionService(FinancialTransactionRepository transactionRepository,
                                       AccountRepository accountRepository,
                                       FinancialMapper mapper) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.mapper = mapper;
    }

    public PagedResponse<FinancialTransactionResponse> list(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "transactionDate"));
        Page<FinancialTransaction> result = transactionRepository.findAll(pageable);
        return new PagedResponse<>(
                result.stream().map(mapper::toResponse).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isLast()
        );
    }

    public FinancialTransactionResponse get(UUID id) {
        FinancialTransaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + id));
        return mapper.toResponse(transaction);
    }

    public FinancialTransactionResponse create(FinancialTransactionRequest request) {
        FinancialTransaction transaction = new FinancialTransaction();
        mapToEntity(request, transaction);
        FinancialTransaction saved = transactionRepository.save(transaction);
        return mapper.toResponse(saved);
    }

    public FinancialTransactionResponse update(UUID id, FinancialTransactionRequest request) {
        FinancialTransaction existing = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + id));
        existing.getEntries().clear();
        mapToEntity(request, existing);
        FinancialTransaction saved = transactionRepository.save(existing);
        return mapper.toResponse(saved);
    }

    public void delete(UUID id) {
        if (!transactionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Transaction not found: " + id);
        }
        transactionRepository.deleteById(id);
    }

    private void mapToEntity(FinancialTransactionRequest request, FinancialTransaction transaction) {
        transaction.setTransactionDate(request.transactionDate());
        transaction.setDescription(request.description());
        transaction.setReference(request.reference());

        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;

        transaction.getEntries().clear();
        for (TransactionEntryRequest entryRequest : request.entries()) {
            Account account = accountRepository.findById(entryRequest.accountId())
                    .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + entryRequest.accountId()));
            TransactionEntry entry = new TransactionEntry();
            entry.setAccount(account);
            entry.setDebit(entryRequest.debit());
            entry.setCredit(entryRequest.credit());
            transaction.addEntry(entry);
            totalDebit = totalDebit.add(entryRequest.debit());
            totalCredit = totalCredit.add(entryRequest.credit());
        }

        if (totalDebit.compareTo(totalCredit) != 0) {
            throw new BusinessRuleException("Transaction is not balanced");
        }

        transaction.setTotalDebit(totalDebit);
        transaction.setTotalCredit(totalCredit);
    }
}
