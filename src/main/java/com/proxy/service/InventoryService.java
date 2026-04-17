package com.proxy.service;

import com.proxy.proxy.MicroserviceProxy;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Servicio simulado de inventario.
 * Maneja un catálogo de productos en memoria.
 */
@Service
public class InventoryService implements MicroserviceProxy<Object> {

    private final Map<String, Map<String, Object>> inventory = new ConcurrentHashMap<>();

    public InventoryService() {
        // Datos iniciales de inventario
        addItem("PROD-001", "Laptop Dell XPS 15", 25, 1299.99);
        addItem("PROD-002", "Mouse Logitech MX Master", 150, 99.99);
        addItem("PROD-003", "Teclado Mecánico Keychron K2", 80, 79.99);
        addItem("PROD-004", "Monitor LG 27\" 4K", 40, 449.99);
        addItem("PROD-005", "Auriculares Sony WH-1000XM5", 60, 349.99);
    }

    private void addItem(String id, String name, int stock, double price) {
        Map<String, Object> item = new HashMap<>();
        item.put("id", id);
        item.put("name", name);
        item.put("stock", stock);
        item.put("price", price);
        inventory.put(id, item);
    }

    @Override
    public Object execute(String operation, Object... params) {
        switch (operation) {
            case "getItems":
                return getItems();
            case "updateStock":
                String productId = params.length > 0 ? (String) params[0] : "PROD-001";
                int quantity = params.length > 1 ? ((Number) params[1]).intValue() : 10;
                return updateStock(productId, quantity);
            default:
                throw new IllegalArgumentException("Operación desconocida: " + operation);
        }
    }

    @Override
    public String getServiceId() {
        return "inventory";
    }

    private List<Map<String, Object>> getItems() {
        // Simular latencia realista
        simulateLatency(20, 80);
        return new ArrayList<>(inventory.values());
    }

    private Map<String, Object> updateStock(String productId, int quantity) {
        simulateLatency(30, 100);
        Map<String, Object> item = inventory.get(productId);
        if (item == null) {
            throw new RuntimeException("Producto no encontrado: " + productId);
        }
        int currentStock = (int) item.get("stock");
        item.put("stock", currentStock + quantity);
        return item;
    }

    private void simulateLatency(int minMs, int maxMs) {
        try {
            Thread.sleep(minMs + new Random().nextInt(maxMs - minMs));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
