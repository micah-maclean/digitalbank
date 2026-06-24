package com.micahmaclean.digitalbank.transfer.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransferResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "1") Long fromAccountId,
        @Schema(example = "2") Long toAccountId,
        @Schema(example = "100.00") BigDecimal amount,
        @Schema(example = "2024-01-15T10:30:00") LocalDateTime createdAt
) {
}
