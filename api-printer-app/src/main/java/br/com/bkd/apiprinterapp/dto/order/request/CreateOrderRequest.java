package br.com.bkd.apiprinterapp.dto.order.request;

import br.com.bkd.apiprinterapp.dto.orderitem.request.CreateOrderItemRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record CreateOrderRequest(
        @NotBlank(message = "O título é obrigatório")
        @Size(max = 150, message = "O título deve ter no máximo 150 caracteres")
        String title,
        @Size(max = 1000, message = "A descrição deve ter no máximo 1000 caracteres")
        String description,
        @FutureOrPresent(message = "O prazo não pode estar no passado")
        LocalDate deadline,
        UUID clientId,
        @NotEmpty(message = "O pedido deve ter ao menos um item")
        List<@Valid CreateOrderItemRequest> items
)
{ }
