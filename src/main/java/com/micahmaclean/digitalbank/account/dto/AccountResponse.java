package com.micahmaclean.digitalbank.account.dto;

import java.math.BigDecimal;

public record AccountResponse(
        Long id,
        String name,
        BigDecimal balance
) { }
