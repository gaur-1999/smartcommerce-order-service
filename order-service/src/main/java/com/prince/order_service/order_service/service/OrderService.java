package com.prince.order_service.order_service.service;


import com.prince.order_service.order_service.dto.OrderPlacedEvent;
import com.prince.order_service.order_service.dto.OrderRequest;
import com.prince.order_service.order_service.dto.OrderResponse;
import com.prince.order_service.order_service.entity.Order;
import com.prince.order_service.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;

    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${app.kafka.topic.order-placed}")
    private String orderPlacedTopic;
    public OrderResponse placeOrder(
            OrderRequest request,
            String userEmail
    ) {
        Order order = Order.builder()
                .userEmail(userEmail)
                .productId(request.getProductId())
                .productName(request.getProductName())
                .quantity(request.getQuantity())
                .totalPrice(
                        request.getPrice() * request.getQuantity()
                )
                .build();
        Order savedOrder = orderRepository.save(order);
        log.info("Order saved — ID: {}", savedOrder.getId());
        OrderPlacedEvent event = OrderPlacedEvent.builder()
                .orderId(savedOrder.getId())
                .userEmail(userEmail)
                .productName(request.getProductName())
                .quantity(request.getQuantity())
                .totalPrice(savedOrder.getTotalPrice())
                .status("PENDING")
                .build();

        com.fasterxml.jackson.databind.ObjectMapper mapper =
                new com.fasterxml.jackson.databind.ObjectMapper();

        mapper.registerModule(
                new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule()
        );

        try {
            String eventJson = mapper.writeValueAsString(event);

            kafkaTemplate.send(orderPlacedTopic, eventJson);
            log.info("Kafka event sent — Order ID: {}",
                    savedOrder.getId());
        } catch (Exception e) {
            log.error("Kafka error: {}", e.getMessage());
        }

        log.info("Kafka event sent — Order ID: {}",
                savedOrder.getId());

        return OrderResponse.fromEntity(savedOrder);
    }
    public List<OrderResponse> getMyOrders(String userEmail) {
        return orderRepository
                .findByUserEmail(userEmail)
                .stream()
                .map(OrderResponse::fromEntity)
                .collect(Collectors.toList());
    }
    public OrderResponse getOrderById(Long id, String userEmail) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Order not found with id: " + id)
                );
        if (!order.getUserEmail().equals(userEmail)) {
            throw new RuntimeException(
                    "You can only view your own orders"
            );
        }

        return OrderResponse.fromEntity(order);
    }

    public OrderResponse cancelOrder(Long id, String userEmail) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Order not found with id: " + id)
                );
        if (!order.getUserEmail().equals(userEmail)) {
            throw new RuntimeException(
                    "You can only cancel your own orders"
            );
        }
        if (order.getStatus() != Order.OrderStatus.PENDING) {
            throw new RuntimeException(
                    "Only PENDING orders can be cancelled"
            );
        }
        order.setStatus(Order.OrderStatus.CANCELLED);
        Order cancelledOrder = orderRepository.save(order);

        return OrderResponse.fromEntity(cancelledOrder);
    }
}
