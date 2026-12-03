package br.com.bkd.apiprinterapp.dto.energytariff.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreatedEnergyTariffResponse(
        UUID id,
        BigDecimal pricePerKwh,
        LocalDate validFrom
)
{ }
