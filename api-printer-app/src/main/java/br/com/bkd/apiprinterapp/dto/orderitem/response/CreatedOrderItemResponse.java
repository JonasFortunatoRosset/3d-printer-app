package br.com.bkd.apiprinterapp.dto.orderitem.response;

import java.math.BigDecimal;
import java.util.UUID;

public record CreatedOrderItemResponse(
        UUID id,
        UUID orderId,
        UUID materialId,
        String materialName,
        UUID printerId,
        String printerName,
        String description,
        String modelUrl,
        BigDecimal weightGrams,
        Integer printTimeMinutes,
        BigDecimal materialCost,
        BigDecimal energyCost,
        BigDecimal printerCost,
        BigDecimal subtotal
)
{ }
