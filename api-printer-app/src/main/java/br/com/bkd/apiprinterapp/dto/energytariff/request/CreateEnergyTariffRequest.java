package br.com.bkd.apiprinterapp.dto.energytariff.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateEnergyTariffRequest(
        @NotNull(message = "O preço do kWh é obrigatório")
        @Positive(message = "O preço do kWh deve ser maior que zero")
        @Digits(integer = 6, fraction = 4, message = "O preço do kWh deve ter no máximo 6 dígitos inteiros e 4 decimais")
        BigDecimal pricePerKwh,
        @NotNull(message = "A data de início da vigência é obrigatória")
        LocalDate validFrom
)
{ }
