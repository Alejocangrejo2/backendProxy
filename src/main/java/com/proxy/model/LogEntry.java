package com.proxy.model;

import java.time.LocalDateTime;

public class LogEntry {

    private String requestId;
    private String serviceId;
    private String operation;
    private long durationMs;
    private String status;
    private LocalDateTime timestamp;
    private String errorMessage;

    public LogEntry() {
    }

    public LogEntry(String requestId, String serviceId, String operation,
                    long durationMs, String status, LocalDateTime timestamp, String errorMessage) {
        this.requestId = requestId;
        this.serviceId = serviceId;
        this.operation = operation;
        this.durationMs = durationMs;
        this.status = status;
        this.timestamp = timestamp;
        this.errorMessage = errorMessage;
    }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public String getServiceId() { return serviceId; }
    public void setServiceId(String serviceId) { this.serviceId = serviceId; }

    public String getOperation() { return operation; }
    public void setOperation(String operation) { this.operation = operation; }

    public long getDurationMs() { return durationMs; }
    public void setDurationMs(long durationMs) { this.durationMs = durationMs; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
}
