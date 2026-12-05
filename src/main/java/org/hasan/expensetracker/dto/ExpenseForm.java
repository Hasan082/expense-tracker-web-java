package org.hasan.expensetracker.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ExpenseForm(
        @NotBlank(message = "Description is required")
        @Size(max = 255, message = "Maximum 255 characters")
        String description,

        @NotNull(message = "Amount is required")
        @DecimalMin(message = "Amount must be at least 0.01", value = "0.01")
        @Digits(integer = 10, fraction = 2, message = "Maximum 10 digits and 2 decimals")
        BigDecimal amount
) {
}
