package com.example.erpfinancial.service;

import com.example.erpfinancial.domain.Account;
import com.example.erpfinancial.dto.AccountRequest;
import com.example.erpfinancial.dto.AccountResponse;
import com.example.erpfinancial.dto.PagedResponse;
import com.example.erpfinancial.exception.BusinessRuleException;
import com.example.erpfinancial.exception.ResourceNotFoundException;
import com.example.erpfinancial.mapper.FinancialMapper;
import com.example.erpfinancial.repository.AccountRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class AccountService {

    private final AccountRepository accountRepository;
    private final FinancialMapper mapper;

    public AccountService(AccountRepository accountRepository, FinancialMapper mapper) {
        this.accountRepository = accountRepository;
        this.mapper = mapper;
    }

    public PagedResponse<AccountResponse> list(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("code"));
        Page<Account> result;
        if (query != null && !query.isBlank()) {
            result = accountRepository.findAll((root, cq, cb) -> cb.or(
                    cb.like(cb.lower(root.get("code")), like(query)),
                    cb.like(cb.lower(root.get("name")), like(query))
            ), pageable);
        } else {
            result = accountRepository.findAll(pageable);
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

    public AccountResponse create(AccountRequest request) {
        validateUniqueCode(request.code(), null);
        Account account = toEntity(request, new Account());
        Account saved = accountRepository.save(account);
        return mapper.toResponse(saved);
    }

    public AccountResponse update(UUID id, AccountRequest request) {
        Account existing = findAccount(id);
        validateUniqueCode(request.code(), id);
        Account updated = toEntity(request, existing);
        return mapper.toResponse(accountRepository.save(updated));
    }

    public void delete(UUID id) {
        if (!accountRepository.existsById(id)) {
            throw new ResourceNotFoundException("Account not found: " + id);
        }
        accountRepository.deleteById(id);
    }

    public AccountResponse get(UUID id) {
        return mapper.toResponse(findAccount(id));
    }

    private Account findAccount(UUID id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + id));
    }

    private void validateUniqueCode(String code, UUID id) {
        accountRepository.findByCodeIgnoreCase(code).ifPresent(existing -> {
            if (id == null || !existing.getId().equals(id)) {
                throw new BusinessRuleException("Account code already exists");
            }
        });
    }

    private Account toEntity(AccountRequest request, Account account) {
        account.setCode(request.code());
        account.setName(request.name());
        account.setType(request.type());
        account.setDescription(request.description());
        if (request.parentId() != null) {
            if (request.parentId().equals(account.getId())) {
                throw new BusinessRuleException("Account cannot be its own parent");
            }
            Account parent = accountRepository.findById(request.parentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent account not found"));
            account.setParent(parent);
        } else {
            account.setParent(null);
        }
        return account;
    }

    private String like(String query) {
        return "%" + query.toLowerCase().trim() + "%";
    }
}
