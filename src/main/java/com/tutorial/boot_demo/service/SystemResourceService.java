package com.tutorial.boot_demo.service;

import java.io.IOException;
import java.lang.management.ManagementFactory;
import com.sun.management.OperatingSystemMXBean;
import com.tutorial.boot_demo.controller.MissionController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.File;
import java.net.NetworkInterface;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

@Service
public class SystemResourceService {
    private static final Logger logger = LoggerFactory.getLogger(MissionController.class);

    // 获取内存使用率，返回百分比格式的字符串
//    public String getMemoryUsage() {
//        OperatingSystemMXBean osBean = (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
//        long totalMemory = osBean.getTotalPhysicalMemorySize();
//        long freeMemory = osBean.getFreePhysicalMemorySize();
//        double memoryUsage = ((double)(totalMemory - freeMemory) / totalMemory) * 100;
//        return String.format("%.1f%%", memoryUsage);
//    }

    public String getMemoryUsage() {
        // 只允许在 Linux 下运行
        if (!isLinux()) {
            logger.warn("当前操作系统不支持获取内存信息: {}", System.getProperty("os.name"));
            return "N/A";
        }

        try {
            // 读取 /proc/meminfo 文件
            List<String> lines = Files.readAllLines(Paths.get("/proc/meminfo"), StandardCharsets.UTF_8);
            Map<String, Long> memoryInfo = parseMemInfo(lines);

            // 提取关键字段（单位：KB）
            long total = memoryInfo.getOrDefault("MemTotal", 0L);
            long free = memoryInfo.getOrDefault("MemFree", 0L);
            long buffers = memoryInfo.getOrDefault("Buffers", 0L);
            long cached = memoryInfo.getOrDefault("Cached", 0L);
            long sReclaimable = memoryInfo.getOrDefault("SReclaimable", 0L); // 部分系统可能包含此字段

            // 计算实际已用内存（与 free -m 的 "used" 列一致）
            long used = total - free - buffers - cached - sReclaimable;

            // 计算使用率百分比
            if (total == 0) return "0.0%";
            double usage = (used * 100.0) / total;
            return String.format("%.1f%%", usage);

        } catch (IOException e) {
            e.printStackTrace();
            return "N/A";
        }
    }

    private boolean isLinux() {
        return System.getProperty("os.name").toLowerCase().contains("linux");
    }

    // 解析 /proc/meminfo 到 Map
    private Map<String, Long> parseMemInfo(List<String> lines) {
        Map<String, Long> map = new HashMap<>();
        for (String line : lines) {
            String[] parts = line.split(":\\s+");
            if (parts.length == 2) {
                String key = parts[0];
                long value = Long.parseLong(parts[1].split("\\s+")[0]);
                map.put(key, value);
            }
        }
        return map;
    }

    // 获取CPU使用率，返回百分比格式的字符串
    public String getCpuUsage() {
        OperatingSystemMXBean osBean = (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
        double cpuUsage = osBean.getSystemCpuLoad() * 100;
        return String.format("%.1f%%", cpuUsage);
    }

    // 获取硬盘使用率，返回百分比格式的字符串
    public String getDiskUsage() {
        File root = new File("/"); // 根目录，针对 Linux 系统
        long totalSpace = root.getTotalSpace();
        long freeSpace = root.getFreeSpace();
        double diskUsage = ((double)(totalSpace - freeSpace) / totalSpace) * 100;
        return String.format("%.1f%%", diskUsage);
    }

    // 获取网络速度，返回字节数
    public String getNetworkSpeed() throws Exception {
        Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
        long totalBytes = 0;
        for (NetworkInterface networkInterface : Collections.list(interfaces)) {
            if (networkInterface.isUp() && !networkInterface.isLoopback()) {
                if (networkInterface.getHardwareAddress() == null){
                    totalBytes = 0;
                }else {
                    totalBytes += networkInterface.getHardwareAddress().length;
                }
            }
        }
        return String.valueOf(totalBytes);
    }
}
