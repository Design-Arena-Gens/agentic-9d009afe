package com.example.erpfinancial.dto;

import com.example.erpfinancial.domain.AccountType;
import java.util.UUID;

public record AccountResponse(
        UUID id,
        String code,
        String name,
        AccountType type,
        String description,
        UUID parentId,
        String parentCode
) {
}
