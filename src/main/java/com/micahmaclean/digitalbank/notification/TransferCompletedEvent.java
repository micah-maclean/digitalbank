package com.micahmaclean.digitalbank.notification;

import java.math.BigDecimal;

public record TransferCompletedEvent(
        Long accountId,
        BigDecimal amount
) {}
