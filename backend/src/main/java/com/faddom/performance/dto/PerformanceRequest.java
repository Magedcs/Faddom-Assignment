package com.faddom.performance.dto;

public class PerformanceRequest {
    private String ipAddress;
    private int timePeriodMinutes;
    private int intervalMinutes;
    private boolean protectInstance;

    public PerformanceRequest() {}

    public PerformanceRequest(String ipAddress, int timePeriodMinutes, int intervalMinutes, boolean protectInstance) {
        this.ipAddress = ipAddress;
        this.timePeriodMinutes = timePeriodMinutes;
        this.intervalMinutes = intervalMinutes;
        this.protectInstance = protectInstance;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public int getTimePeriodMinutes() {
        return timePeriodMinutes;
    }

    public void setTimePeriodMinutes(int timePeriodMinutes) {
        this.timePeriodMinutes = timePeriodMinutes;
    }

    public int getIntervalMinutes() {
        return intervalMinutes;
    }

    public void setIntervalMinutes(int intervalMinutes) {
        this.intervalMinutes = intervalMinutes;
    }

    public boolean isProtectInstance() {
        return protectInstance;
    }

    public void setProtectInstance(boolean protectInstance) {
        this.protectInstance = protectInstance;
    }
}
