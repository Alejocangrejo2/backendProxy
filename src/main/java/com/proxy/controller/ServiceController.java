package com.proxy.controller;

import com.proxy.dto.ServiceResponse;
import com.proxy.proxy.LoggingProxy;
import com.proxy.proxy.MicroserviceProxy;
import com.proxy.service.InventoryService;
import com.proxy.service.OrderService;
import com.proxy.service.PaymentService;
import com.proxy.store.MetricsStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

/**
 * Controlador para ejecutar operaciones en los servicios a través del LoggingProxy.
 */
@RestController
@RequestMapping("/api/services")
public class ServiceController {

    private final InventoryService inventoryService;
    private final OrderService orderService;
    private final PaymentService paymentService;
    private final MetricsStore metricsStore;

    private final Map<String, MicroserviceProxy<Object>> proxies = new HashMap<>();

    public ServiceController(InventoryService inventoryService,
                             OrderService orderService,
                             PaymentService paymentService,
                             MetricsStore metricsStore) {
        this.inventoryService = inventoryService;
        this.orderService = orderService;
        this.paymentService = paymentService;
        this.metricsStore = metricsStore;
    }

    @PostConstruct
    public void init() {
        // Envolver cada servicio con el LoggingProxy
        proxies.put("inventory", new LoggingProxy<>(inventoryService, metricsStore));
        proxies.put("orders", new LoggingProxy<>(orderService, metricsStore));
        proxies.put("payments", new LoggingProxy<>(paymentService, metricsStore));
    }

    @PostMapping("/inventory/{operation}")
    public ResponseEntity<ServiceResponse> inventory(@PathVariable String operation,
                                                     @RequestBody(required = false) Map<String, Object> body) {
        return executeOnProxy("inventory", operation, body);
    }

    @PostMapping("/orders/{operation}")
    public ResponseEntity<ServiceResponse> orders(@PathVariable String operation,
                                                  @RequestBody(required = false) Map<String, Object> body) {
        return executeOnProxy("orders", operation, body);
    }

    @PostMapping("/payments/{operation}")
    public ResponseEntity<ServiceResponse> payments(@PathVariable String operation,
                                                    @RequestBody(required = false) Map<String, Object> body) {
        return executeOnProxy("payments", operation, body);
    }

    private ResponseEntity<ServiceResponse> executeOnProxy(String serviceType, String operation,
                                                           Map<String, Object> body) {
        MicroserviceProxy<Object> proxy = proxies.get(serviceType);
        if (proxy == null) {
            return ResponseEntity.badRequest()
                    .body(ServiceResponse.fail(serviceType, operation, "Servicio no encontrado"));
        }

        try {
            Object[] params = extractParams(body);
            Object result = proxy.execute(operation, params);
            return ResponseEntity.ok(ServiceResponse.ok(serviceType, operation, result));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(ServiceResponse.fail(serviceType, operation, e.getMessage()));
        }
    }

    private Object[] extractParams(Map<String, Object> body) {
        if (body == null || body.isEmpty()) {
            return new Object[0];
        }
        return body.values().toArray();
    }
}
