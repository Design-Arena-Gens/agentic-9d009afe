package com.example.erpfinancial.repository;

import com.example.erpfinancial.domain.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface AccountRepository extends JpaRepository<Account, UUID>, JpaSpecificationExecutor<Account> {
    boolean existsByCodeIgnoreCase(String code);
    Optional<Account> findByCodeIgnoreCase(String code);
}
