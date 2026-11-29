package br.com.bkd.apiprinterapp.dto.servicesprinter.response;

import java.math.BigDecimal;
import java.util.UUID;

public record CreatedServicesPrinterResponse(
        UUID id,
        String name,
        String description,
        BigDecimal pricePerHour,
        Boolean active
)
{ }
