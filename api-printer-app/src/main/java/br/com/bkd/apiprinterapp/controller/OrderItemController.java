package br.com.bkd.apiprinterapp.controller;

import br.com.bkd.apiprinterapp.dto.orderitem.request.CreateOrderItemRequest;
import br.com.bkd.apiprinterapp.dto.orderitem.request.QuoteOrderItemRequest;
import br.com.bkd.apiprinterapp.dto.orderitem.request.UpdateOrderItemRequest;
import br.com.bkd.apiprinterapp.dto.orderitem.response.CreatedOrderItemResponse;
import br.com.bkd.apiprinterapp.dto.orderitem.response.OrderItemResponse;
import br.com.bkd.apiprinterapp.service.OrderItemService;
import jakarta.validation.Valid;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/orders/{orderId}/items")
public class OrderItemController {

    private final OrderItemService orderItemService;

    public OrderItemController(OrderItemService orderItemService) {
        this.orderItemService = orderItemService;
    }

    @GetMapping
    public List<OrderItemResponse> getAllOrderItems(@PathVariable UUID orderId, Authentication authentication) {
        return orderItemService.getAllOrderItems(orderId, authentication.getName(), isStaff(authentication));
    }

    @GetMapping("/{itemId}")
    public OrderItemResponse getOrderItemById(@PathVariable UUID orderId, @PathVariable UUID itemId,
                                              Authentication authentication) {
        return orderItemService.getOrderItemById(orderId, itemId, authentication.getName(), isStaff(authentication));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreatedOrderItemResponse createOrderItem(@PathVariable UUID orderId,
                                                    @RequestBody @Valid CreateOrderItemRequest orderItemDto,
                                                    Authentication authentication) {
        return orderItemService.createOrderItem(orderId, orderItemDto, authentication.getName(),
                isStaff(authentication));
    }

    @PutMapping("/{itemId}")
    public OrderItemResponse updateOrderItem(@PathVariable UUID orderId, @PathVariable UUID itemId,
                                             @RequestBody @Valid UpdateOrderItemRequest orderItemDto,
                                             Authentication authentication) {
        return orderItemService.updateOrderItem(orderId, itemId, orderItemDto, authentication.getName(),
                isStaff(authentication));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PatchMapping("/{itemId}/quote")
    public OrderItemResponse quoteOrderItem(@PathVariable UUID orderId, @PathVariable UUID itemId,
                                            @RequestBody @Valid QuoteOrderItemRequest quoteDto) {
        return orderItemService.quoteOrderItem(orderId, itemId, quoteDto);
    }

    @DeleteMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOrderItem(@PathVariable UUID orderId, @PathVariable UUID itemId,
                                Authentication authentication) {
        orderItemService.deleteOrderItem(orderId, itemId, authentication.getName(), isStaff(authentication));
    }

    private boolean isStaff(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN")
                        || authority.getAuthority().equals("ROLE_EMPLOYEE"));
    }
}
