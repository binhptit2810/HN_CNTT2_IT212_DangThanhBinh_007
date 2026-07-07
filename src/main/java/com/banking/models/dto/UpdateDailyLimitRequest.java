package com.banking.models.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class UpdateDailyLimitRequest {
    @NotNull(message = "Daily limit cannot be null")
    @PositiveOrZero(message = "Daily limit must be zero or positive")
    private BigDecimal dailyLimit;
}
