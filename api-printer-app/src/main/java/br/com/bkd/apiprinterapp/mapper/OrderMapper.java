package br.com.bkd.apiprinterapp.mapper;

import br.com.bkd.apiprinterapp.dto.order.request.CreateOrderRequest;
import br.com.bkd.apiprinterapp.dto.order.response.CreatedOrderResponse;
import br.com.bkd.apiprinterapp.dto.order.response.OrderResponse;
import br.com.bkd.apiprinterapp.dto.orderitem.response.OrderItemResponse;
import br.com.bkd.apiprinterapp.model.EnergyTariff;
import br.com.bkd.apiprinterapp.model.Order;
import br.com.bkd.apiprinterapp.model.User;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderMapper {

    private final OrderItemMapper orderItemMapper;

    public OrderMapper(OrderItemMapper orderItemMapper) {
        this.orderItemMapper = orderItemMapper;
    }

    public Order toEntity(CreateOrderRequest orderDto) {
        Order order = new Order();
        order.setTitle(orderDto.title().trim());
        order.setDescription(orderDto.description());
        order.setDeadline(orderDto.deadline());
        return order;
    }

    public CreatedOrderResponse toCreatedResponse(Order order) {
        return new CreatedOrderResponse(
                order.getId(),
                order.getTitle(),
                order.getDescription(),
                order.getStatus(),
                order.getClient().getId(),
                fullName(order.getClient()),
                order.getTotalAmount(),
                order.getDeadline(),
                order.getCreatedAt(),
                toItemResponses(order));
    }

    public OrderResponse toResponse(Order order) {
        User employee = order.getEmployee();
        EnergyTariff energyTariff = order.getEnergyTariff();
        return new OrderResponse(
                order.getId(),
                order.getTitle(),
                order.getDescription(),
                order.getStatus(),
                order.getClient().getId(),
                fullName(order.getClient()),
                employee == null ? null : employee.getId(),
                employee == null ? null : fullName(employee),
                energyTariff == null ? null : energyTariff.getId(),
                energyTariff == null ? null : energyTariff.getPricePerKwh(),
                order.getTotalAmount(),
                order.getDeadline(),
                order.getCreatedAt(),
                order.getUpdatedAt(),
                toItemResponses(order));
    }

    private List<OrderItemResponse> toItemResponses(Order order) {
        return order.getItems().stream()
                .map(orderItemMapper::toResponse)
                .toList();
    }

    private String fullName(User user) {
        return user.getName() + " " + user.getSurname();
    }
}
