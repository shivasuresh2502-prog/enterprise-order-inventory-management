package com.miso.eoims.order_service.service.impl;

import com.miso.eoims.order_service.dto.request.CreateOrderRequest;
import com.miso.eoims.order_service.dto.request.OrderItemRequest;
import com.miso.eoims.order_service.dto.response.OrderResponse;

import com.miso.eoims.order_service.entity.Order;
import com.miso.eoims.order_service.entity.OrderItem;

import com.miso.eoims.order_service.enums.OrderStatus;

import com.miso.eoims.order_service.exception.InvalidOrderException;
import com.miso.eoims.order_service.exception.OrderNotFoundException;

import com.miso.eoims.order_service.integration.auth.AuthServiceClient;
import com.miso.eoims.order_service.integration.exception.ExternalServiceException;
import com.miso.eoims.order_service.integration.inventory.InventoryServiceClient;
import com.miso.eoims.order_service.integration.product.ProductLookup;

import com.miso.eoims.order_service.repository.OrderRepository;
import com.miso.eoims.order_service.service.OrderPersistenceService;
import com.miso.eoims.order_service.service.OrderService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductLookup productLookup;
    private final InventoryServiceClient inventoryServiceClient;
    private final OrderPersistenceService orderPersistenceService;

    public OrderServiceImpl(
            OrderRepository orderRepository,
            ProductLookup productLookup,
            InventoryServiceClient inventoryServiceClient,
            OrderPersistenceService orderPersistenceService
    ) {

        this.orderRepository = orderRepository;
        this.productLookup = productLookup;
        this.inventoryServiceClient = inventoryServiceClient;
        this.orderPersistenceService = orderPersistenceService;
    }

    @Override
    public OrderResponse createOrder(
            UUID customerId,
            CreateOrderRequest request
    ) {

        if (customerId == null) {
            throw new InvalidOrderException("Customer ID is required");
        }

        if (request == null ||
                request.items() == null ||
                request.items().isEmpty()) {

            throw new InvalidOrderException(
                    "Order items cannot be empty"
            );
        }

        Order order = new Order();

        order.setOrderNumber(generateOrderNumber());
        order.setCustomerId(customerId);
        order.setStatus(OrderStatus.CREATED);
        order.setCurrency("INR");

        BigDecimal totalAmount = BigDecimal.ZERO;

        List<UUID> productIds = new ArrayList<>();

        // Step 1: Validate products and calculate order total.

        for (OrderItemRequest itemRequest : request.items()) {

            if (itemRequest == null ||
                    itemRequest.productId() == null ||
                    itemRequest.quantity() == null ||
                    itemRequest.quantity() <= 0) {

                throw new InvalidOrderException(
                        "Invalid order item"
                );
            }

            if (productIds.contains(itemRequest.productId())) {

                throw new InvalidOrderException(
                        "Duplicate product in order: " +
                                itemRequest.productId()
                );
            }

            productIds.add(itemRequest.productId());

            ProductLookup.ProductDetails product =
                    productLookup.getProduct(itemRequest.productId());

            if (product == null || product.productId() == null) {
                throw new IllegalStateException(
                        "Product Service returned an invalid product ID for: "
                                + itemRequest.productId()
                );
            }

            if (product.price() == null ||
                    product.price().compareTo(BigDecimal.ZERO) < 0) {

                throw new InvalidOrderException(
                        "Invalid product price"
                );
            }

            BigDecimal lineTotal = product.price()
                    .multiply(BigDecimal.valueOf(itemRequest.quantity()));

            OrderItem orderItem = new OrderItem();

            orderItem.setProductId(product.productId());
            orderItem.setSku(product.sku());
            orderItem.setProductName(product.name());
            orderItem.setUnitPrice(product.price());
            orderItem.setQuantity(itemRequest.quantity());
            orderItem.setLineTotal(lineTotal);

            order.addItem(orderItem);

            totalAmount = totalAmount.add(lineTotal);
        }

        order.setTotalAmount(totalAmount);

        // Step 2: Save order with CREATED status.

        UUID orderId = orderPersistenceService.saveOrder(order);

        // Step 3: Retrieve saved order for inventory reservation.

        Order savedOrder = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        // Step 4: Reserve inventory.

        try {

            inventoryServiceClient.reserveInventory(savedOrder);

            // Step 5: Update order after successful reservation.

            return orderPersistenceService.updateOrderStatus(
                    orderId,
                    OrderStatus.INVENTORY_RESERVED,
                    null
            );

        } catch (ExternalServiceException exception) {

            // Step 6: Mark order as FAILED.

            String failureReason = exception.getMessage();

            if (failureReason != null &&
                    failureReason.length() > 500) {

                failureReason = failureReason.substring(0, 500);
            }

            return orderPersistenceService.updateOrderStatus(
                    orderId,
                    OrderStatus.FAILED,
                    failureReason
            );
        }
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(
            UUID orderId,
            UUID customerId
    ) {

        Order order = orderRepository
                .findByIdAndCustomerId(orderId, customerId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        return orderPersistenceService.getOrderResponse(order.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getCustomerOrders(
            UUID customerId,
            Pageable pageable
    ) {

        return orderRepository
                .findByCustomerIdOrderByCreatedAtDesc(customerId, pageable)
                .map(order -> orderPersistenceService
                        .getOrderResponse(order.getId()));
    }

    private String generateOrderNumber() {

        return "EOIMS-" +
                System.currentTimeMillis() +
                "-" +
                UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase();
    }
}