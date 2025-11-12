package com.example.erpfinancial.repository;

import com.example.erpfinancial.domain.TransactionEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TransactionEntryRepository extends JpaRepository<TransactionEntry, UUID> {
}
