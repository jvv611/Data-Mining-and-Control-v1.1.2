package com.tutorial.boot_demo.service;

import com.tutorial.boot_demo.dao.HeartbeatRepository;

import com.tutorial.boot_demo.dto.DeviceDTO;
import com.tutorial.boot_demo.model.Heartbeat;

import jakarta.annotation.PostConstruct;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class DeviceService {
    @Autowired
    private HeartbeatRepository heartbeatRepository;

    @Autowired
    private SystemResourceService systemResourceService;

    private static final int TIMEOUT_SECONDS = 10;

    //根据设备id获取设备信息
    public DeviceDTO getHeartbeatDTOByDeviceId(String deviceId) {
        String fullDeviceId = "Device" + deviceId;
        Optional<Heartbeat> heartbeatOpt = heartbeatRepository.findByDeviceId(fullDeviceId);
        if (heartbeatOpt.isPresent()) {
            Heartbeat heartbeat = heartbeatOpt.get();
            return new DeviceDTO(
                    heartbeat.getDeviceId(),
                    heartbeat.getDeviceStatus(),
                    heartbeat.getDeviceType(),
                    heartbeat.getMemoryUsage(),
                    heartbeat.getDiskUsage(),
                    heartbeat.getCpuUsage()

            );
        } else {
            return null;
        }
    }


    //获取pc跟Mobile设备列表
    public Page<Heartbeat> getHeartbeatsByDeviceType(String deviceType, Pageable pageable) {
        int offset = pageable.getPageNumber() * pageable.getPageSize();
        int limit = pageable.getPageSize();
        List<Heartbeat> heartbeats = heartbeatRepository.findByDeviceType(deviceType, limit, offset);
        long total = heartbeatRepository.countByDeviceType(deviceType);
        return new PageImpl<>(heartbeats, pageable, total);
    }

    public Page<Heartbeat> getHeartbeatsByDeviceType(String deviceType1, String deviceType2, Pageable pageable) {
        int offset = pageable.getPageNumber() * pageable.getPageSize();
        int limit = pageable.getPageSize();
        List<Heartbeat> heartbeats = heartbeatRepository.findByDeviceType(deviceType1, deviceType2, limit, offset);
        long total = heartbeatRepository.countByDeviceType(deviceType1, deviceType2);
        return new PageImpl<>(heartbeats, pageable, total);
    }

    private static final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public Optional<Heartbeat> isDeviceExist(String deviceId) {
        return heartbeatRepository.findByDeviceId(deviceId);
    }

    public List<Heartbeat> getDeviceList() {
        return heartbeatRepository.findAll();
    }

    public void CreateMobileDevice(String deviceId,String username,String identifiers)
    {
        Heartbeat heartbeat=new Heartbeat();
        heartbeat.setDeviceId(deviceId);
        heartbeat.setDeviceUser(username);
        heartbeat.setIdentifiers(identifiers);
        String timestamp = LocalDateTime.now().format(formatter);
        heartbeat.setTimestamp(LocalDateTime.parse(timestamp));
        heartbeat.setDeviceStatus("disconnected");
        heartbeat.setDeviceType("Mobile");
        heartbeatRepository.save(heartbeat);
    }

    public void CreatePcDevice(String deviceId) {
        Heartbeat heartbeat=new Heartbeat();
        heartbeat.setDeviceId(deviceId);
        String timestamp = LocalDateTime.now().format(formatter);
        heartbeat.setTimestamp(LocalDateTime.parse(timestamp));
        heartbeat.setDeviceStatus("disconnected");
        heartbeat.setDeviceType("pc");
        heartbeatRepository.save(heartbeat);
    }

    public void saveOrUpdateHeartbeat(String heartbeatMessage) {
        try {
            JSONObject json = new JSONObject(heartbeatMessage);
            String deviceId = json.getString("deviceId");
            // 检查 deviceId 是否为 'unknown'
            if ("unknown".equals(deviceId)) {
                System.out.println("收到未知 deviceId 的心跳消息，忽略...");
                return;
            }

            String deviceStatus = json.getString("deviceStatus");
            if (deviceStatus.equalsIgnoreCase("Running")) {
                deviceStatus = "Active";
            }
            LocalDateTime timestamp = LocalDateTime.parse(json.getString("timestamp"));
            String memoryUsage = json.optString("memoryUsage", "0");
            String networkSentRate = json.optString("networkSentRate", "0");
            String networkRecvRate = json.optString("networkRecvRate", "0");
            String diskUsage = json.optString("diskUsage", "0");
            String cpuUsage = json.optString("cpuUsage", "0");
            String gpuUsage = json.optString("gpuUsage", "0");


            Optional<Heartbeat> existingHeartbeatOpt = heartbeatRepository.findByDeviceId(deviceId);
            if (existingHeartbeatOpt.isPresent()) {
                Heartbeat existingHeartbeat = existingHeartbeatOpt.get();
                existingHeartbeat.setDeviceStatus(deviceStatus);
                existingHeartbeat.setTimestamp(timestamp);
                existingHeartbeat.setMemoryUsage(memoryUsage);
                existingHeartbeat.setNetworkSent(networkSentRate);
                existingHeartbeat.setNetworkRecv(networkRecvRate);
                existingHeartbeat.setDiskUsage(diskUsage);
                existingHeartbeat.setCpuUsage(cpuUsage);
                existingHeartbeat.setGpuUsage(gpuUsage);
                heartbeatRepository.save(existingHeartbeat);
            } else{
                System.out.println("保存心跳消息失败...");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @PostConstruct
    @Scheduled(fixedRate = 10000) // 每10秒执行一次
    public void checkHeartbeatStatus() throws Exception {
        LocalDateTime now = LocalDateTime.now();

        // 查找 deviceId 为 'Device000' 的 heartbeat 记录
        Optional<Heartbeat> heartbeatOpt = heartbeatRepository.findByDeviceId("Device006");

        if (heartbeatOpt.isPresent()) {
            Heartbeat heartbeat = heartbeatOpt.get();

            // 获取系统资源信息
            String memoryUsage = systemResourceService.getMemoryUsage();
            String cpuUsage = systemResourceService.getCpuUsage();
            String diskUsage = systemResourceService.getDiskUsage();
            String networkSpeed = systemResourceService.getNetworkSpeed();
            networkSpeed = networkSpeed + "kb/s";// 如果需要使用网速，可以加入

            // 更新 heartbeat 信息
            heartbeat.setMemoryUsage(memoryUsage);
            heartbeat.setCpuUsage(cpuUsage);
            heartbeat.setDeviceStatus("Idle");
            heartbeat.setDiskUsage(diskUsage);
            heartbeat.setNetworkSent(networkSpeed); // 如果需要存储网速
            heartbeat.setNetworkRecv(networkSpeed); // 如果需要存储网速

            // 更新当前时间戳
            heartbeat.setTimestamp(LocalDateTime.now());

            // 保存更新后的 heartbeat 信息
            heartbeatRepository.save(heartbeat);
        }

        // 判断心跳是否超时
        List<Heartbeat> heartbeats = heartbeatRepository.findAll();
        for (Heartbeat heartbeat : heartbeats) {
            if (Duration.between(heartbeat.getTimestamp(), now).getSeconds() > TIMEOUT_SECONDS) {
                updateDeviceStatusToDisconnected(heartbeat.getDeviceId());
            }
        }
    }

    public String getDiskUsage(String mountPoint) throws IOException {
        Process process = Runtime.getRuntime().exec("df -h " + mountPoint);
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains(mountPoint)) {
                    String[] parts = line.split("\\s+");
                    return parts[4]; // 使用率百分比，如 "80%"
                }
            }
        }
        return "N/A";
    }

//    @PostConstruct
//    @Scheduled(fixedRate = 10000) // 每10秒执行一次
//    public void checkHeartbeatStatus() {
//        LocalDateTime now = LocalDateTime.now();
//        List<Heartbeat> heartbeats = heartbeatRepository.findAll();
//        // 判断心跳是否超时
//        for (Heartbeat heartbeat : heartbeats) {
//            if (Duration.between(heartbeat.getTimestamp(), now).getSeconds() > TIMEOUT_SECONDS) {
//                updateDeviceStatusToDisconnected(heartbeat.getDeviceId());
//            }
//        }
//    }

    private void updateDeviceStatusToDisconnected(String deviceId) {
        Optional<Heartbeat> heartbeatOpt = heartbeatRepository.findByDeviceId(deviceId);
        if (heartbeatOpt.isPresent()) {
            Heartbeat heartbeat = heartbeatOpt.get();
            heartbeat.setDeviceStatus("disconnected");
            heartbeatRepository.save(heartbeat);
        }
    }

    public boolean deleteDevice(Integer id) {
        heartbeatRepository.deleteById(id);
        return true;
    }


}

