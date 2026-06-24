package com.micahmaclean.digitalbank.account.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

public record AccountResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Steve") String name,
        @Schema(example = "1000.00") BigDecimal balance
) { }
