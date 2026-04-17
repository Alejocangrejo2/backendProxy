package com.proxy.proxy;

import com.proxy.model.LogEntry;
import com.proxy.store.MetricsStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Proxy de logging que envuelve cualquier MicroserviceProxy.
 * Intercepta todas las ejecuciones y registra métricas de auditoría.
 */
public class LoggingProxy<T> implements MicroserviceProxy<T> {

    private static final Logger log = LoggerFactory.getLogger(LoggingProxy.class);

    private final MicroserviceProxy<T> delegate;
    private final MetricsStore metricsStore;

    public LoggingProxy(MicroserviceProxy<T> delegate, MetricsStore metricsStore) {
        this.delegate = delegate;
        this.metricsStore = metricsStore;
    }

    @Override
    public T execute(String operation, Object... params) {
        String requestId = UUID.randomUUID().toString();
        String serviceId = delegate.getServiceId();
        LocalDateTime timestamp = LocalDateTime.now();

        log.info("[{}] START {}.{}", requestId, serviceId, operation);

        long start = System.currentTimeMillis();
        try {
            T result = delegate.execute(operation, params);
            long duration = System.currentTimeMillis() - start;

            LogEntry entry = new LogEntry(requestId, serviceId, operation,
                    duration, "SUCCESS", timestamp, null);
            metricsStore.addLog(entry);

            log.info("[{}] SUCCESS {}.{} ({}ms)", requestId, serviceId, operation, duration);
            return result;

        } catch (Exception e) {
            long duration = System.currentTimeMillis() - start;

            // Stack trace resumido: solo las primeras 3 líneas
            StringBuilder stackTrace = new StringBuilder(e.getClass().getName() + ": " + e.getMessage());
            StackTraceElement[] elements = e.getStackTrace();
            for (int i = 0; i < Math.min(3, elements.length); i++) {
                stackTrace.append("\n  at ").append(elements[i].toString());
            }

            LogEntry entry = new LogEntry(requestId, serviceId, operation,
                    duration, "ERROR", timestamp, stackTrace.toString());
            metricsStore.addLog(entry);

            log.error("[{}] ERROR {}.{} ({}ms): {}", requestId, serviceId, operation, duration, e.getMessage());
            throw new RuntimeException("Service error in " + serviceId + "." + operation + ": " + e.getMessage(), e);
        }
    }

    @Override
    public String getServiceId() {
        return delegate.getServiceId();
    }
}
