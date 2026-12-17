package com.miso.eoims.order_service.service;

import com.miso.eoims.order_service.dto.response.OrderItemResponse;
import com.miso.eoims.order_service.dto.response.OrderResponse;
import com.miso.eoims.order_service.entity.Order;
import com.miso.eoims.order_service.entity.OrderItem;
import com.miso.eoims.order_service.enums.OrderStatus;
import com.miso.eoims.order_service.exception.OrderNotFoundException;
import com.miso.eoims.order_service.repository.OrderRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class OrderPersistenceService {

    private final OrderRepository orderRepository;

    public OrderPersistenceService(
            OrderRepository orderRepository
    ) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    public UUID saveOrder(Order order) {

        Order savedOrder = orderRepository.save(order);

        return savedOrder.getId();
    }

    @Transactional
    public OrderResponse updateOrderStatus(
            UUID orderId,
            OrderStatus status,
            String failureReason
    ) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        order.setStatus(status);
        order.setFailureReason(failureReason);

        return mapToResponse(order);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderResponse(UUID orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        return mapToResponse(order);
    }

    private OrderResponse mapToResponse(Order order) {

        List<OrderItemResponse> itemResponses =
                order.getItems()
                        .stream()
                        .map(item -> new OrderItemResponse(
                                item.getProductId(),
                                item.getSku(),
                                item.getProductName(),
                                item.getUnitPrice(),
                                item.getQuantity(),
                                item.getLineTotal()
                        ))
                        .toList();

        return new OrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getCustomerId(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getCurrency(),
                order.getFailureReason(),
                itemResponses,
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}