package br.com.bkd.apiprinterapp.mapper;

import br.com.bkd.apiprinterapp.dto.orderitem.request.CreateOrderItemRequest;
import br.com.bkd.apiprinterapp.dto.orderitem.response.CreatedOrderItemResponse;
import br.com.bkd.apiprinterapp.dto.orderitem.response.OrderItemResponse;
import br.com.bkd.apiprinterapp.model.Material;
import br.com.bkd.apiprinterapp.model.OrderItem;
import br.com.bkd.apiprinterapp.model.Printer;
import org.springframework.stereotype.Component;

@Component
public class OrderItemMapper {

    public OrderItem toEntity(CreateOrderItemRequest orderItemDto) {
        OrderItem orderItem = new OrderItem();
        orderItem.setDescription(orderItemDto.description().trim());
        orderItem.setModelUrl(orderItemDto.modelUrl());
        return orderItem;
    }

    public CreatedOrderItemResponse toCreatedResponse(OrderItem orderItem) {
        Material material = orderItem.getMaterial();
        Printer printer = orderItem.getPrinter();
        return new CreatedOrderItemResponse(
                orderItem.getId(),
                orderItem.getOrder().getId(),
                material == null ? null : material.getId(),
                material == null ? null : material.getName(),
                printer == null ? null : printer.getId(),
                printer == null ? null : printer.getName(),
                orderItem.getDescription(),
                orderItem.getModelUrl(),
                orderItem.getWeightGrams(),
                orderItem.getPrintTimeMinutes(),
                orderItem.getMaterialCost(),
                orderItem.getEnergyCost(),
                orderItem.getPrinterCost(),
                orderItem.getSubtotal());
    }

    public OrderItemResponse toResponse(OrderItem orderItem) {
        Material material = orderItem.getMaterial();
        Printer printer = orderItem.getPrinter();
        return new OrderItemResponse(
                orderItem.getId(),
                orderItem.getOrder().getId(),
                material == null ? null : material.getId(),
                material == null ? null : material.getName(),
                printer == null ? null : printer.getId(),
                printer == null ? null : printer.getName(),
                orderItem.getDescription(),
                orderItem.getModelUrl(),
                orderItem.getWeightGrams(),
                orderItem.getPrintTimeMinutes(),
                orderItem.getMaterialCost(),
                orderItem.getEnergyCost(),
                orderItem.getPrinterCost(),
                orderItem.getSubtotal());
    }
}
