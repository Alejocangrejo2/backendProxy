package com.proxy.service;

import com.proxy.proxy.MicroserviceProxy;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Servicio simulado de pagos.
 * 10% de las llamadas fallan intencionalmente para simular errores reales.
 */
@Service
public class PaymentService implements MicroserviceProxy<Object> {

    private final List<Map<String, Object>> payments = new CopyOnWriteArrayList<>();
    private final Random random = new Random();
    private int paymentCounter = 5000;

    @Override
    public Object execute(String operation, Object... params) {
        // Simulación de fallos: 10% de las llamadas fallan
        if (random.nextDouble() < 0.10) {
            simulateLatency(100, 300);
            throw new RuntimeException("Payment gateway timeout - conexión rechazada por el proveedor");
        }

        switch (operation) {
            case "processPayment":
                String orderId = params.length > 0 ? (String) params[0] : "ORD-1001";
                double amount = params.length > 1 ? ((Number) params[1]).doubleValue() : 99.99;
                return processPayment(orderId, amount);
            case "getPayments":
                return getPayments();
            default:
                throw new IllegalArgumentException("Operación desconocida: " + operation);
        }
    }

    @Override
    public String getServiceId() {
        return "payments";
    }

    private Map<String, Object> processPayment(String orderId, double amount) {
        simulateLatency(80, 200);
        Map<String, Object> payment = new LinkedHashMap<>();
        payment.put("paymentId", "PAY-" + (++paymentCounter));
        payment.put("orderId", orderId);
        payment.put("amount", amount);
        payment.put("currency", "USD");
        payment.put("status", "COMPLETED");
        payment.put("processedAt", LocalDateTime.now().toString());
        payments.add(payment);
        return payment;
    }

    private List<Map<String, Object>> getPayments() {
        simulateLatency(30, 80);
        return new ArrayList<>(payments);
    }

    private void simulateLatency(int minMs, int maxMs) {
        try {
            Thread.sleep(minMs + random.nextInt(maxMs - minMs));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
