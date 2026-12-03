package br.com.bkd.apiprinterapp.service;

import br.com.bkd.apiprinterapp.dto.order.request.CreateOrderRequest;
import br.com.bkd.apiprinterapp.dto.order.request.UpdateOrderRequest;
import br.com.bkd.apiprinterapp.dto.order.response.CreatedOrderResponse;
import br.com.bkd.apiprinterapp.dto.order.response.OrderResponse;
import br.com.bkd.apiprinterapp.dto.orderitem.request.CreateOrderItemRequest;
import br.com.bkd.apiprinterapp.enums.OrderStatus;
import br.com.bkd.apiprinterapp.enums.UserRole;
import br.com.bkd.apiprinterapp.exception.BusinessRuleException;
import br.com.bkd.apiprinterapp.exception.ResourceNotFoundException;
import br.com.bkd.apiprinterapp.mapper.OrderMapper;
import br.com.bkd.apiprinterapp.model.Order;
import br.com.bkd.apiprinterapp.model.OrderItem;
import br.com.bkd.apiprinterapp.model.User;
import br.com.bkd.apiprinterapp.repository.OrderRepository;
import br.com.bkd.apiprinterapp.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final OrderMapper orderMapper;
    private final OrderItemService orderItemService;

    public OrderService(OrderRepository orderRepository, UserRepository userRepository, OrderMapper orderMapper,
                        OrderItemService orderItemService) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.orderMapper = orderMapper;
        this.orderItemService = orderItemService;
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> getAllOrders(OrderStatus status, String authenticatedEmail, boolean staff,
                                            Pageable pageable) {
        Page<Order> orders = staff
                ? orderRepository.search(status, pageable)
                : orderRepository.searchByClientEmail(authenticatedEmail, status, pageable);
        return orders.map(orderMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(UUID id, String authenticatedEmail, boolean staff) {
        Order order = findOrderById(id);
        checkAccess(order, authenticatedEmail, staff);
        return orderMapper.toResponse(order);
    }

    @Transactional
    public CreatedOrderResponse createOrder(CreateOrderRequest orderDto, String authenticatedEmail, boolean staff) {
        User client = staff
                ? findClientById(orderDto.clientId())
                : findAuthenticatedClient(authenticatedEmail, orderDto.clientId());

        Order order = orderMapper.toEntity(orderDto);
        order.setClient(client);
        order.setStatus(OrderStatus.PENDING_QUOTE);
        order.setTotalAmount(BigDecimal.ZERO);
        for (CreateOrderItemRequest orderItemDto : orderDto.items()) {
            order.getItems().add(orderItemService.buildOrderItem(order, orderItemDto));
        }
        return orderMapper.toCreatedResponse(orderRepository.saveAndFlush(order));
    }

    @Transactional
    public OrderResponse updateOrder(UUID id, UpdateOrderRequest orderDto, String authenticatedEmail, boolean staff) {
        Order order = findOrderById(id);
        checkAccess(order, authenticatedEmail, staff);

        if (order.getStatus().isClosed()) {
            throw new BusinessRuleException("Pedidos entregues ou cancelados não podem ser alterados");
        }
        if (!staff && order.getStatus() != OrderStatus.PENDING_QUOTE) {
            throw new BusinessRuleException("O cliente só pode alterar o pedido enquanto ele aguarda orçamento");
        }

        order.setTitle(orderDto.title().trim());
        order.setDescription(orderDto.description());
        order.setDeadline(orderDto.deadline());
        return orderMapper.toResponse(orderRepository.saveAndFlush(order));
    }

    @Transactional
    public OrderResponse updateOrderStatus(UUID id, OrderStatus newStatus, String authenticatedEmail, boolean staff) {
        Order order = findOrderById(id);
        checkAccess(order, authenticatedEmail, staff);

        if (!staff) {
            checkClientStatusChange(order, newStatus);
        }
        if (staff && newStatus == OrderStatus.APPROVED) {
            throw new AccessDeniedException("Somente o cliente pode aprovar o orçamento");
        }
        if (!order.getStatus().canTransitionTo(newStatus)) {
            throw new BusinessRuleException(
                    "Não é possível alterar o status de " + order.getStatus() + " para " + newStatus);
        }
        if (newStatus == OrderStatus.QUOTED) {
            if (order.getItems().isEmpty() || !order.getItems().stream().allMatch(OrderItem::isQuoted)) {
                throw new BusinessRuleException("Todos os itens precisam estar orçados para o pedido ser orçado");
            }
            order.setEmployee(findAuthenticatedUser(authenticatedEmail));
        }

        order.setStatus(newStatus);
        return orderMapper.toResponse(orderRepository.saveAndFlush(order));
    }

    @Transactional
    public void deleteOrder(UUID id) {
        Order order = findOrderById(id);
        orderRepository.delete(order);
    }

    private Order findOrderById(UUID id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido", id));
    }

    private void checkAccess(Order order, String authenticatedEmail, boolean staff) {
        if (!staff && !order.getClient().getEmail().equals(authenticatedEmail)) {
            throw new AccessDeniedException("O cliente só pode acessar os próprios pedidos");
        }
    }

    private void checkClientStatusChange(Order order, OrderStatus newStatus) {
        if (newStatus != OrderStatus.APPROVED && newStatus != OrderStatus.CANCELED) {
            throw new AccessDeniedException("O cliente só pode aprovar ou cancelar o próprio pedido");
        }
        boolean awaitingClientDecision = order.getStatus() == OrderStatus.PENDING_QUOTE
                || order.getStatus() == OrderStatus.QUOTED;
        if (!awaitingClientDecision) {
            throw new BusinessRuleException("O pedido não pode mais ser aprovado ou cancelado pelo cliente");
        }
    }

    private User findClientById(UUID clientId) {
        if (clientId == null) {
            throw new BusinessRuleException("Informe o cliente do pedido (clientId)");
        }
        User client = userRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", clientId));
        if (client.getRole().getName() != UserRole.CLIENT) {
            throw new BusinessRuleException("O usuário informado não é um cliente");
        }
        return client;
    }

    private User findAuthenticatedClient(String authenticatedEmail, UUID requestedClientId) {
        User client = findAuthenticatedUser(authenticatedEmail);
        if (requestedClientId != null && !requestedClientId.equals(client.getId())) {
            throw new AccessDeniedException("O cliente só pode criar pedidos para si mesmo");
        }
        return client;
    }

    private User findAuthenticatedUser(String authenticatedEmail) {
        return userRepository.findByEmail(authenticatedEmail)
                .orElseThrow(() -> new AccessDeniedException("Usuário autenticado não encontrado"));
    }
}
