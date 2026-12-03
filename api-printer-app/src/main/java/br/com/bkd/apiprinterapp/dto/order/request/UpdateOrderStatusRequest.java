package br.com.bkd.apiprinterapp.dto.order.request;

import br.com.bkd.apiprinterapp.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequest(
        @NotNull(message = "O status é obrigatório")
        OrderStatus status
)
{ }
