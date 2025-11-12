package com.example.erpfinancial.dto;

import com.example.erpfinancial.domain.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record AccountRequest(
        UUID id,
        @NotBlank @Size(max = 50) String code,
        @NotBlank @Size(max = 120) String name,
        @NotNull AccountType type,
        @Size(max = 255) String description,
        UUID parentId
) {
}
