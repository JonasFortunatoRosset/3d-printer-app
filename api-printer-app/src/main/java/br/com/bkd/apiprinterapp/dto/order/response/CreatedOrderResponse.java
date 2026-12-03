package br.com.bkd.apiprinterapp.dto.order.response;

import br.com.bkd.apiprinterapp.dto.orderitem.response.OrderItemResponse;
import br.com.bkd.apiprinterapp.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record CreatedOrderResponse(
        UUID id,
        String title,
        String description,
        OrderStatus status,
        UUID clientId,
        String clientName,
        BigDecimal totalAmount,
        LocalDate deadline,
        LocalDateTime createdAt,
        List<OrderItemResponse> items
)
{ }
