package com.tutorial.boot_demo.dto;

public class DeviceDTO {

    private String deviceId;
    private String deviceStatus;
    private String deviceType;
    private String memoryUsage;
    private String diskUsage;
    private String cpuUsage;

    // 构造方法
    public DeviceDTO() {}

    public DeviceDTO(String deviceId, String deviceStatus, String deviceType,
                     String memoryUsage, String diskUsage, String cpuUsage) {
        this.deviceId = deviceId;
        this.deviceStatus = deviceStatus;
        this.deviceType = deviceType;
        this.memoryUsage = memoryUsage;
        this.diskUsage = diskUsage;
        this.cpuUsage = cpuUsage;
    }

    // Getter 和 Setter
    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getDeviceStatus() {
        return deviceStatus;
    }

    public void setDeviceStatus(String deviceStatus) {
        this.deviceStatus = deviceStatus;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public String getMemoryUsage() {
        return memoryUsage;
    }

    public void setMemoryUsage(String memoryUsage) {
        this.memoryUsage = memoryUsage;
    }

    public String getDiskUsage() {
        return diskUsage;
    }

    public void setDiskUsage(String diskUsage) {
        this.diskUsage = diskUsage;
    }

    public String getCpuUsage() {
        return cpuUsage;
    }

    public void setCpuUsage(String cpuUsage) {
        this.cpuUsage = cpuUsage;
    }
}
