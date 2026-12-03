package br.com.bkd.apiprinterapp.dto.orderitem.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateOrderItemRequest(
        @NotBlank(message = "A descrição do item é obrigatória")
        @Size(max = 255, message = "A descrição do item deve ter no máximo 255 caracteres")
        String description,
        @Size(max = 500, message = "A URL do modelo deve ter no máximo 500 caracteres")
        String modelUrl,
        UUID materialId
)
{ }
