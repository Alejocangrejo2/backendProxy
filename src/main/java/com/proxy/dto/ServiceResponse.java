package com.proxy.dto;

/**
 * DTO para respuestas de servicios.
 */
public class ServiceResponse {

    private boolean success;
    private String serviceId;
    private String operation;
    private Object data;
    private String error;

    public static ServiceResponse ok(String serviceId, String operation, Object data) {
        ServiceResponse response = new ServiceResponse();
        response.success = true;
        response.serviceId = serviceId;
        response.operation = operation;
        response.data = data;
        return response;
    }

    public static ServiceResponse fail(String serviceId, String operation, String error) {
        ServiceResponse response = new ServiceResponse();
        response.success = false;
        response.serviceId = serviceId;
        response.operation = operation;
        response.error = error;
        return response;
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getServiceId() { return serviceId; }
    public void setServiceId(String serviceId) { this.serviceId = serviceId; }

    public String getOperation() { return operation; }
    public void setOperation(String operation) { this.operation = operation; }

    public Object getData() { return data; }
    public void setData(Object data) { this.data = data; }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
}
