package br.com.bkd.apiprinterapp.service;

import br.com.bkd.apiprinterapp.dto.orderitem.request.CreateOrderItemRequest;
import br.com.bkd.apiprinterapp.dto.orderitem.request.QuoteOrderItemRequest;
import br.com.bkd.apiprinterapp.dto.orderitem.request.UpdateOrderItemRequest;
import br.com.bkd.apiprinterapp.dto.orderitem.response.CreatedOrderItemResponse;
import br.com.bkd.apiprinterapp.dto.orderitem.response.OrderItemResponse;
import br.com.bkd.apiprinterapp.enums.OrderStatus;
import br.com.bkd.apiprinterapp.exception.BusinessRuleException;
import br.com.bkd.apiprinterapp.exception.ResourceNotFoundException;
import br.com.bkd.apiprinterapp.mapper.OrderItemMapper;
import br.com.bkd.apiprinterapp.model.Material;
import br.com.bkd.apiprinterapp.model.Order;
import br.com.bkd.apiprinterapp.model.OrderItem;
import br.com.bkd.apiprinterapp.model.Printer;
import br.com.bkd.apiprinterapp.model.EnergyTariff;
import br.com.bkd.apiprinterapp.repository.EnergyTariffRepository;
import br.com.bkd.apiprinterapp.repository.MaterialRepository;
import br.com.bkd.apiprinterapp.repository.OrderItemRepository;
import br.com.bkd.apiprinterapp.repository.OrderRepository;
import br.com.bkd.apiprinterapp.repository.PrinterRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class OrderItemService {

    private static final BigDecimal GRAMS_PER_KILOGRAM = BigDecimal.valueOf(1000);
    private static final BigDecimal WATTS_PER_KILOWATT = BigDecimal.valueOf(1000);
    private static final BigDecimal MINUTES_PER_HOUR = BigDecimal.valueOf(60);

    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;
    private final MaterialRepository materialRepository;
    private final PrinterRepository printerRepository;
    private final EnergyTariffRepository energyTariffRepository;
    private final OrderItemMapper orderItemMapper;

    public OrderItemService(OrderItemRepository orderItemRepository,
                            OrderRepository orderRepository,
                            MaterialRepository materialRepository,
                            PrinterRepository printerRepository,
                            EnergyTariffRepository energyTariffRepository,
                            OrderItemMapper orderItemMapper) {
        this.orderItemRepository = orderItemRepository;
        this.orderRepository = orderRepository;
        this.materialRepository = materialRepository;
        this.printerRepository = printerRepository;
        this.energyTariffRepository = energyTariffRepository;
        this.orderItemMapper = orderItemMapper;
    }

    @Transactional(readOnly = true)
    public List<OrderItemResponse> getAllOrderItems(UUID orderId, String authenticatedEmail, boolean staff) {
        Order order = findOrderById(orderId);
        checkAccess(order, authenticatedEmail, staff);
        return orderItemRepository.findByOrderIdOrderByIdAsc(orderId).stream()
                .map(orderItemMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderItemResponse getOrderItemById(UUID orderId, UUID itemId, String authenticatedEmail, boolean staff) {
        Order order = findOrderById(orderId);
        checkAccess(order, authenticatedEmail, staff);
        return orderItemMapper.toResponse(findOrderItemById(orderId, itemId));
    }

    @Transactional
    public CreatedOrderItemResponse createOrderItem(UUID orderId, CreateOrderItemRequest orderItemDto,
                                                    String authenticatedEmail, boolean staff) {
        Order order = findOrderById(orderId);
        checkAccess(order, authenticatedEmail, staff);
        checkOrderIsAwaitingQuote(order);

        OrderItem savedOrderItem = orderItemRepository.save(buildOrderItem(order, orderItemDto));
        order.getItems().add(savedOrderItem);
        return orderItemMapper.toCreatedResponse(savedOrderItem);
    }

    public OrderItem buildOrderItem(Order order, CreateOrderItemRequest orderItemDto) {
        OrderItem orderItem = orderItemMapper.toEntity(orderItemDto);
        orderItem.setOrder(order);
        if (orderItemDto.materialId() != null) {
            orderItem.setMaterial(findActiveMaterial(orderItemDto.materialId()));
        }
        return orderItem;
    }

    @Transactional
    public OrderItemResponse updateOrderItem(UUID orderId, UUID itemId, UpdateOrderItemRequest orderItemDto,
                                             String authenticatedEmail, boolean staff) {
        Order order = findOrderById(orderId);
        checkAccess(order, authenticatedEmail, staff);
        checkOrderIsAwaitingQuote(order);

        OrderItem orderItem = findOrderItemById(orderId, itemId);
        if (orderItemDto.materialId() != null && !isSameMaterial(orderItem, orderItemDto.materialId())) {
            if (orderItem.isQuoted()) {
                throw new BusinessRuleException("O material de um item já orçado só pode ser alterado no orçamento");
            }
            orderItem.setMaterial(findActiveMaterial(orderItemDto.materialId()));
        }
        orderItem.setDescription(orderItemDto.description().trim());
        orderItem.setModelUrl(orderItemDto.modelUrl());

        return orderItemMapper.toResponse(orderItemRepository.save(orderItem));
    }

    @Transactional
    public OrderItemResponse quoteOrderItem(UUID orderId, UUID itemId, QuoteOrderItemRequest quoteDto) {
        Order order = findOrderById(orderId);
        checkOrderIsAwaitingQuote(order);

        if (order.getEnergyTariff() == null) {
            order.setEnergyTariff(findCurrentEnergyTariff());
        }

        OrderItem orderItem = findOrderItemById(orderId, itemId);
        orderItem.setMaterial(findActiveMaterial(quoteDto.materialId()));
        orderItem.setPrinter(findActivePrinter(quoteDto.printerId()));
        orderItem.setWeightGrams(quoteDto.weightGrams());
        orderItem.setPrintTimeMinutes(quoteDto.printTimeMinutes());
        calculateCosts(orderItem, order.getEnergyTariff());

        OrderItem savedOrderItem = orderItemRepository.save(orderItem);
        recalculateTotal(order);
        return orderItemMapper.toResponse(savedOrderItem);
    }

    @Transactional
    public void deleteOrderItem(UUID orderId, UUID itemId, String authenticatedEmail, boolean staff) {
        Order order = findOrderById(orderId);
        checkAccess(order, authenticatedEmail, staff);
        checkOrderIsAwaitingQuote(order);

        OrderItem orderItem = findOrderItemById(orderId, itemId);
        if (order.getItems().size() <= 1) {
            throw new BusinessRuleException("O pedido deve ter ao menos um item");
        }
        order.getItems().remove(orderItem);
        recalculateTotal(order);
    }

    private boolean isSameMaterial(OrderItem orderItem, UUID materialId) {
        return orderItem.getMaterial() != null && orderItem.getMaterial().getId().equals(materialId);
    }

    private EnergyTariff findCurrentEnergyTariff() {
        return energyTariffRepository.findFirstByValidFromLessThanEqualOrderByValidFromDesc(LocalDate.now())
                .orElseThrow(() -> new BusinessRuleException("Nenhuma tarifa de energia vigente cadastrada"));
    }

    private void calculateCosts(OrderItem orderItem, EnergyTariff energyTariff) {
        Material material = orderItem.getMaterial();
        Printer printer = orderItem.getPrinter();
        BigDecimal hours = BigDecimal.valueOf(orderItem.getPrintTimeMinutes())
                .divide(MINUTES_PER_HOUR, 4, RoundingMode.HALF_UP);

        BigDecimal materialCost = orderItem.getWeightGrams()
                .divide(GRAMS_PER_KILOGRAM, 4, RoundingMode.HALF_UP)
                .multiply(material.getPricePerKg())
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal printerCost = hours
                .multiply(printer.getCostPerHour())
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal energyCost = BigDecimal.valueOf(printer.getPowerWatts())
                .divide(WATTS_PER_KILOWATT, 4, RoundingMode.HALF_UP)
                .multiply(hours)
                .multiply(energyTariff.getPricePerKwh())
                .setScale(2, RoundingMode.HALF_UP);

        orderItem.setMaterialCost(materialCost);
        orderItem.setPrinterCost(printerCost);
        orderItem.setEnergyCost(energyCost);
        orderItem.setSubtotal(materialCost.add(printerCost).add(energyCost));
    }

    private void recalculateTotal(Order order) {
        BigDecimal total = order.getItems().stream()
                .map(OrderItem::getSubtotal)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setTotalAmount(total);
        orderRepository.save(order);
    }

    private void checkOrderIsAwaitingQuote(Order order) {
        if (order.getStatus() != OrderStatus.PENDING_QUOTE) {
            throw new BusinessRuleException("Os itens só podem ser alterados enquanto o pedido aguarda orçamento");
        }
    }

    private void checkAccess(Order order, String authenticatedEmail, boolean staff) {
        if (!staff && !order.getClient().getEmail().equals(authenticatedEmail)) {
            throw new AccessDeniedException("O cliente só pode acessar os itens dos próprios pedidos");
        }
    }

    private Order findOrderById(UUID orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido", orderId));
    }

    private OrderItem findOrderItemById(UUID orderId, UUID itemId) {
        return orderItemRepository.findByIdAndOrderId(itemId, orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Item do pedido", itemId));
    }

    private Material findActiveMaterial(UUID materialId) {
        Material material = materialRepository.findById(materialId)
                .orElseThrow(() -> new ResourceNotFoundException("Material", materialId));
        if (!material.getActive()) {
            throw new BusinessRuleException("O material informado está inativo");
        }
        return material;
    }

    private Printer findActivePrinter(UUID printerId) {
        Printer printer = printerRepository.findById(printerId)
                .orElseThrow(() -> new ResourceNotFoundException("Impressora", printerId));
        if (!printer.getActive()) {
            throw new BusinessRuleException("A impressora informada está inativa");
        }
        return printer;
    }
}
