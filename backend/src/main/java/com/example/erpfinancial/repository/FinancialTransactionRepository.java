package com.example.erpfinancial.repository;

import com.example.erpfinancial.domain.FinancialTransaction;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface FinancialTransactionRepository extends JpaRepository<FinancialTransaction, UUID> {

    @Override
    @EntityGraph(attributePaths = {"entries", "entries.account"})
    Optional<FinancialTransaction> findById(UUID uuid);
}
