package com.prince.order_service.order_service.repository;


import com.prince.order_service.order_service.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository
        extends JpaRepository<Order, Long> {

    List<Order> findByUserEmail(String userEmail);
    List<Order> findByProductId(Long productId);
    List<Order> findByStatus(Order.OrderStatus status);
}
