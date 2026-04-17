package com.proxy.service;

import com.proxy.proxy.MicroserviceProxy;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Servicio simulado de órdenes.
 * Maneja una lista de órdenes en memoria.
 */
@Service
public class OrderService implements MicroserviceProxy<Object> {

    private final List<Map<String, Object>> orders = new CopyOnWriteArrayList<>();
    private int orderCounter = 1000;

    @Override
    public Object execute(String operation, Object... params) {
        switch (operation) {
            case "createOrder":
                String product = params.length > 0 ? (String) params[0] : "PROD-001";
                int qty = params.length > 1 ? ((Number) params[1]).intValue() : 1;
                return createOrder(product, qty);
            case "getOrders":
                return getOrders();
            default:
                throw new IllegalArgumentException("Operación desconocida: " + operation);
        }
    }

    @Override
    public String getServiceId() {
        return "orders";
    }

    private Map<String, Object> createOrder(String productId, int quantity) {
        simulateLatency(40, 120);
        Map<String, Object> order = new LinkedHashMap<>();
        order.put("orderId", "ORD-" + (++orderCounter));
        order.put("productId", productId);
        order.put("quantity", quantity);
        order.put("status", "CREATED");
        order.put("createdAt", LocalDateTime.now().toString());
        orders.add(order);
        return order;
    }

    private List<Map<String, Object>> getOrders() {
        simulateLatency(20, 60);
        return new ArrayList<>(orders);
    }

    private void simulateLatency(int minMs, int maxMs) {
        try {
            Thread.sleep(minMs + new Random().nextInt(maxMs - minMs));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
