package com.proxy.store;

import com.proxy.model.LogEntry;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Collectors;

/**
 * Almacén de métricas en memoria.
 * Usa ConcurrentLinkedQueue para thread-safety sin necesidad de base de datos.
 */
@Component
public class MetricsStore {

    private final ConcurrentLinkedQueue<LogEntry> logs = new ConcurrentLinkedQueue<>();

    public void addLog(LogEntry entry) {
        logs.add(entry);
    }

    public List<LogEntry> getAllLogs() {
        return new ArrayList<>(logs);
    }

    /**
     * Obtiene logs filtrados y paginados.
     */
    public Map<String, Object> getFilteredLogs(String service, String status,
                                                LocalDateTime from, LocalDateTime to,
                                                int page, int size) {
        List<LogEntry> filtered = logs.stream()
                .filter(log -> service == null || service.isEmpty() || log.getServiceId().equals(service))
                .filter(log -> status == null || status.isEmpty() || log.getStatus().equals(status))
                .filter(log -> from == null || !log.getTimestamp().isBefore(from))
                .filter(log -> to == null || !log.getTimestamp().isAfter(to))
                .sorted(Comparator.comparing(LogEntry::getTimestamp).reversed())
                .collect(Collectors.toList());

        int totalElements = filtered.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        int startIndex = page * size;
        int endIndex = Math.min(startIndex + size, totalElements);

        List<LogEntry> pageContent = startIndex < totalElements
                ? filtered.subList(startIndex, endIndex)
                : Collections.emptyList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("content", pageContent);
        result.put("page", page);
        result.put("size", size);
        result.put("totalElements", totalElements);
        result.put("totalPages", totalPages);

        return result;
    }

    /**
     * Genera el resumen de métricas: totales, tasa de error, y promedios por servicio.
     */
    public Map<String, Object> getSummary() {
        List<LogEntry> allLogs = getAllLogs();

        long totalCalls = allLogs.size();
        long errorCount = allLogs.stream().filter(l -> "ERROR".equals(l.getStatus())).count();
        double errorRate = totalCalls > 0 ? (double) errorCount / totalCalls * 100 : 0;

        // Promedio por servicio
        Map<String, Double> avgByService = allLogs.stream()
                .collect(Collectors.groupingBy(
                        LogEntry::getServiceId,
                        Collectors.averagingLong(LogEntry::getDurationMs)
                ));

        // Conteo por servicio
        Map<String, Long> countByService = allLogs.stream()
                .collect(Collectors.groupingBy(
                        LogEntry::getServiceId,
                        Collectors.counting()
                ));

        // Errores por servicio
        Map<String, Long> errorsByService = allLogs.stream()
                .filter(l -> "ERROR".equals(l.getStatus()))
                .collect(Collectors.groupingBy(
                        LogEntry::getServiceId,
                        Collectors.counting()
                ));

        // Construir detalle por servicio
        List<Map<String, Object>> serviceDetails = new ArrayList<>();
        for (String serviceId : countByService.keySet()) {
            Map<String, Object> detail = new LinkedHashMap<>();
            detail.put("serviceId", serviceId);
            detail.put("totalCalls", countByService.get(serviceId));
            detail.put("errors", errorsByService.getOrDefault(serviceId, 0L));
            detail.put("avgResponseTimeMs", Math.round(avgByService.getOrDefault(serviceId, 0.0) * 100.0) / 100.0);
            serviceDetails.add(detail);
        }

        double globalAvg = allLogs.stream()
                .mapToLong(LogEntry::getDurationMs)
                .average()
                .orElse(0);

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalCalls", totalCalls);
        summary.put("totalErrors", errorCount);
        summary.put("errorRate", Math.round(errorRate * 100.0) / 100.0);
        summary.put("avgResponseTimeMs", Math.round(globalAvg * 100.0) / 100.0);
        summary.put("services", serviceDetails);

        return summary;
    }
}
