package br.com.bkd.apiprinterapp.controller;

import br.com.bkd.apiprinterapp.dto.order.request.CreateOrderRequest;
import br.com.bkd.apiprinterapp.dto.order.request.UpdateOrderRequest;
import br.com.bkd.apiprinterapp.dto.order.request.UpdateOrderStatusRequest;
import br.com.bkd.apiprinterapp.dto.order.response.CreatedOrderResponse;
import br.com.bkd.apiprinterapp.dto.order.response.OrderResponse;
import br.com.bkd.apiprinterapp.enums.OrderStatus;
import br.com.bkd.apiprinterapp.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public Page<OrderResponse> getAllOrders(
            @RequestParam(required = false) OrderStatus status,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            Authentication authentication) {
        return orderService.getAllOrders(status, authentication.getName(), isStaff(authentication), pageable);
    }

    @GetMapping("/{id}")
    public OrderResponse getOrderById(@PathVariable UUID id, Authentication authentication) {
        return orderService.getOrderById(id, authentication.getName(), isStaff(authentication));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreatedOrderResponse createOrder(@RequestBody @Valid CreateOrderRequest orderDto,
                                            Authentication authentication) {
        return orderService.createOrder(orderDto, authentication.getName(), isStaff(authentication));
    }

    @PutMapping("/{id}")
    public OrderResponse updateOrder(@PathVariable UUID id, @RequestBody @Valid UpdateOrderRequest orderDto,
                                     Authentication authentication) {
        return orderService.updateOrder(id, orderDto, authentication.getName(), isStaff(authentication));
    }

    @PatchMapping("/{id}/status")
    public OrderResponse updateOrderStatus(@PathVariable UUID id,
                                           @RequestBody @Valid UpdateOrderStatusRequest orderStatusDto,
                                           Authentication authentication) {
        return orderService.updateOrderStatus(id, orderStatusDto.status(), authentication.getName(),
                isStaff(authentication));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOrder(@PathVariable UUID id) {
        orderService.deleteOrder(id);
    }

    private boolean isStaff(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN")
                        || authority.getAuthority().equals("ROLE_EMPLOYEE"));
    }
}
