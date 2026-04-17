package com.proxy.controller;

import com.proxy.proxy.LoggingProxy;
import com.proxy.proxy.MicroserviceProxy;
import com.proxy.service.InventoryService;
import com.proxy.service.OrderService;
import com.proxy.service.PaymentService;
import com.proxy.store.MetricsStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Controlador de métricas y observabilidad.
 */
@RestController
@RequestMapping("/api/metrics")
public class MetricsController {

    private static final Logger log = LoggerFactory.getLogger(MetricsController.class);

    private final MetricsStore metricsStore;
    private final InventoryService inventoryService;
    private final OrderService orderService;
    private final PaymentService paymentService;

    public MetricsController(MetricsStore metricsStore,
                             InventoryService inventoryService,
                             OrderService orderService,
                             PaymentService paymentService) {
        this.metricsStore = metricsStore;
        this.inventoryService = inventoryService;
        this.orderService = orderService;
        this.paymentService = paymentService;
    }

    /**
     * Resumen de métricas: total de llamadas, tasa de error, promedios.
     */
    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getSummary() {
        return ResponseEntity.ok(metricsStore.getSummary());
    }

    /**
     * Logs filtrados y paginados.
     */
    @GetMapping("/logs")
    public ResponseEntity<Map<String, Object>> getLogs(
            @RequestParam(required = false) String service,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return ResponseEntity.ok(metricsStore.getFilteredLogs(service, status, from, to, page, size));
    }

    /**
     * Simula carga: genera 50 llamadas aleatorias a los servicios.
     */
    @PostMapping("/simulate-load")
    public ResponseEntity<Map<String, Object>> simulateLoad() {
        log.info("Iniciando simulación de carga: 50 llamadas aleatorias");

        // Crear proxies de logging para la simulación
        LoggingProxy<Object> inventoryProxy = new LoggingProxy<>(inventoryService, metricsStore);
        LoggingProxy<Object> ordersProxy = new LoggingProxy<>(orderService, metricsStore);
        LoggingProxy<Object> paymentsProxy = new LoggingProxy<>(paymentService, metricsStore);

        String[][] operations = {
                {"inventory", "getItems"},
                {"inventory", "updateStock"},
                {"orders", "createOrder"},
                {"orders", "getOrders"},
                {"payments", "processPayment"},
                {"payments", "getPayments"}
        };

        Map<String, MicroserviceProxy<Object>> proxyMap = new LinkedHashMap<>();
        proxyMap.put("inventory", inventoryProxy);
        proxyMap.put("orders", ordersProxy);
        proxyMap.put("payments", paymentsProxy);

        Random random = new Random();
        int successCount = 0;
        int errorCount = 0;

        ExecutorService executor = Executors.newFixedThreadPool(5);
        List<java.util.concurrent.Future<?>> futures = new ArrayList<>();

        for (int i = 0; i < 50; i++) {
            String[] op = operations[random.nextInt(operations.length)];
            MicroserviceProxy<Object> proxy = proxyMap.get(op[0]);

            futures.add(executor.submit(() -> {
                try {
                    proxy.execute(op[1]);
                } catch (Exception ignored) {
                    // Los errores ya quedan registrados en el LoggingProxy
                }
            }));
        }

        // Esperar a que terminen todas las llamadas
        for (java.util.concurrent.Future<?> f : futures) {
            try {
                f.get(10, TimeUnit.SECONDS);
            } catch (Exception ignored) {
            }
        }
        executor.shutdown();

        // Contar resultados
        List<com.proxy.model.LogEntry> allLogs = metricsStore.getAllLogs();
        for (com.proxy.model.LogEntry entry : allLogs) {
            if ("SUCCESS".equals(entry.getStatus())) successCount++;
            else errorCount++;
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("message", "Simulación completada: 50 llamadas ejecutadas");
        result.put("totalSuccess", successCount);
        result.put("totalErrors", errorCount);

        log.info("Simulación completada. Success: {}, Errors: {}", successCount, errorCount);
        return ResponseEntity.ok(result);
    }
}
