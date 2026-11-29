package br.com.bkd.apiprinterapp.dto.servicesprinter.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record UpdateServicesPrinterRequest(
        @NotBlank(message = "O nome é obrigatório")
        @Size(min = 2, max = 100, message = "O nome deve ter entre 2 e 100 caracteres")
        String name,
        @Size(max = 500, message = "A descrição deve ter no máximo 500 caracteres")
        String description,
        @NotNull(message = "O preço por hora é obrigatório")
        @Positive(message = "O preço por hora deve ser maior que zero")
        @Digits(integer = 8, fraction = 2, message = "O preço por hora deve ter no máximo 8 dígitos inteiros e 2 decimais")
        BigDecimal pricePerHour,
        Boolean active
)
{ }
