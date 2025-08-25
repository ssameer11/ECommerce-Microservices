package org.example.service;

import org.example.clients.InventoryClient;
import org.example.entity.Order;
import org.example.entity.OrderItem;
import org.example.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service
@Transactional
public class OrderService {
    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;

    // Recommended: Use constructor injection
    public OrderService(OrderRepository orderRepository,
                        InventoryClient inventoryClient) {
        this.orderRepository = orderRepository;
        this.inventoryClient = inventoryClient;
    }

    public Order createOrder(Order order) throws  Exception{
        // 1. Validate stock for all items first
        validateStockAvailability(order.getItems());

        // 2. Prepare deductions (using productId, not order item ID)
        Map<Long, Integer> deductions = order.getItems().stream()
                .collect(Collectors.toMap(
                        OrderItem::getProductId,  // Fix: Use productId, not getId()
                        OrderItem::getQuantity
                ));

        // 3. Deduct stock
        ResponseEntity<String> deductionResponse = inventoryClient.deductStock(deductions);
        if (!deductionResponse.getStatusCode().is2xxSuccessful()) {
            throw new Exception("Failed to deduct stock: " +
                    deductionResponse.getBody());
        }

        // 4. Save order
        order.setOrderDate(LocalDateTime.now());
        return orderRepository.save(order);
    }

    private void validateStockAvailability(List<OrderItem> items) throws Exception {
        for (OrderItem item : items) {
            ResponseEntity<Boolean> response = inventoryClient.checkStockAvailability(
                    item.getProductId(),
                    item.getQuantity()
            );

            if (response.getBody() == null || !response.getBody()) {
                throw new Exception("Exception while validating stocks");
            }
        }
    }
}