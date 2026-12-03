package br.com.bkd.apiprinterapp.dto.orderitem.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record QuoteOrderItemRequest(
        @NotNull(message = "O material é obrigatório")
        UUID materialId,
        @NotNull(message = "A impressora é obrigatória")
        UUID printerId,
        @NotNull(message = "O peso em gramas é obrigatório")
        @Positive(message = "O peso em gramas deve ser maior que zero")
        @Digits(integer = 8, fraction = 2, message = "O peso deve ter no máximo 8 dígitos inteiros e 2 decimais")
        BigDecimal weightGrams,
        @NotNull(message = "O tempo de impressão é obrigatório")
        @Positive(message = "O tempo de impressão deve ser maior que zero")
        Integer printTimeMinutes
)
{ }
