package com.bankaudit.dto;

import lombok.Data;

@Data
public class ServiceStatus {

    private String status;
    private String message;
    private Object result;
    private String apiKey;
    private Integer draw;
    private Long total;

    public static ServiceStatus success(Object result) {
        ServiceStatus serviceStatus = new ServiceStatus();
        serviceStatus.setStatus("Success");
        serviceStatus.setResult(result);
        return serviceStatus;
    }

    public static ServiceStatus failure(String message) {
        ServiceStatus serviceStatus = new ServiceStatus();
        serviceStatus.setStatus("Failure");
        serviceStatus.setMessage(message);
        return serviceStatus;
    }
}
