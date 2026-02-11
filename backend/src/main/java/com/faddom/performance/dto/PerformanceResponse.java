package com.faddom.performance.dto;

import java.time.Instant;
import java.util.List;

public class PerformanceResponse {
    private String instanceId;
    private String ipAddress;
    private List<CpuDataPoint> cpuData;
    private boolean instanceProtected;
    private String status;
    private String message;

    public PerformanceResponse() {}

    public PerformanceResponse(String instanceId, String ipAddress, List<CpuDataPoint> cpuData, boolean instanceProtected, String status, String message) {
        this.instanceId = instanceId;
        this.ipAddress = ipAddress;
        this.cpuData = cpuData;
        this.instanceProtected = instanceProtected;
        this.status = status;
        this.message = message;
    }

    public String getInstanceId() {
        return instanceId;
    }

    public void setInstanceId(String instanceId) {
        this.instanceId = instanceId;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public List<CpuDataPoint> getCpuData() {
        return cpuData;
    }

    public void setCpuData(List<CpuDataPoint> cpuData) {
        this.cpuData = cpuData;
    }

    public boolean isInstanceProtected() {
        return instanceProtected;
    }

    public void setInstanceProtected(boolean instanceProtected) {
        this.instanceProtected = instanceProtected;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public static class CpuDataPoint {
        private Instant timestamp;
        private double cpuUtilization;

        public CpuDataPoint() {}

        public CpuDataPoint(Instant timestamp, double cpuUtilization) {
            this.timestamp = timestamp;
            this.cpuUtilization = cpuUtilization;
        }

        public Instant getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(Instant timestamp) {
            this.timestamp = timestamp;
        }

        public double getCpuUtilization() {
            return cpuUtilization;
        }

        public void setCpuUtilization(double cpuUtilization) {
            this.cpuUtilization = cpuUtilization;
        }
    }
}
