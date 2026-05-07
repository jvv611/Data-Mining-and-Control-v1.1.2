package com.tutorial.boot_demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "heartbeats",schema = "xlevon")
public class Heartbeat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "device_id", nullable = false)
    private String deviceId;

    @Column(name = "device_status", nullable = false)
    private String deviceStatus;

    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    public LocalDateTime getLiveTime() {
        return liveTime;
    }

    public void setLiveTime(LocalDateTime liveTime) {
        this.liveTime = liveTime;
    }

    @Column(name = "live_time", nullable = false)
    private LocalDateTime liveTime;

    @Column(name = "device_type", nullable = false)
    private String deviceType;

    @Column(name = "identifiers")
    private String identifiers;
    @Column(name = "device_user")
    private String deviceUser;
    @Column(name = "memory_usage")
    private String memoryUsage;
    @Column(name = "network_sent")
    private String networkSent;
    @Column(name = "network_recv")
    private String networkRecv;
    @Column(name = "disk_usage")
    private String diskUsage;
    @Column(name = "cpu_usage")
    private String cpuUsage;
    @Column(name = "gpu_usage")
    private String gpuUsage;

    public String getMemoryUsage() {
        return memoryUsage;
    }

    public void setMemoryUsage(String memoryUsage) {
        this.memoryUsage = memoryUsage;
    }

    public String getNetworkSent() {
        return networkSent;
    }

    public void setNetworkSent(String networkSent) {
        this.networkSent = networkSent;
    }

    public String getNetworkRecv() {
        return networkRecv;
    }

    public void setNetworkRecv(String networkRecv) {
        this.networkRecv = networkRecv;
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

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public String getIdentifiers() {
        return identifiers;
    }

    public void setIdentifiers(String identifiers) {
        this.identifiers = identifiers;
    }

    public String getDeviceUser() {
        return deviceUser;
    }

    public void setDeviceUser(String deviceUser) {
        this.deviceUser = deviceUser;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getGpuUsage() {
        return gpuUsage;
    }

    public void setGpuUsage(String gpuUsage) {
        this.gpuUsage = gpuUsage;
    }
}