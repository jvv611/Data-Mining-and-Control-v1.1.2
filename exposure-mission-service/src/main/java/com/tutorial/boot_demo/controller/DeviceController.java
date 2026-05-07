package com.tutorial.boot_demo.controller;

import com.tutorial.boot_demo.dao.HeartbeatRepository;
import com.tutorial.boot_demo.dto.DeviceDTO;
import com.tutorial.boot_demo.model.Heartbeat;
import com.tutorial.boot_demo.model.User;
import com.tutorial.boot_demo.service.DeviceService;

import com.tutorial.boot_demo.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
public class DeviceController {
    private static final Logger logger = LoggerFactory.getLogger(DeviceController.class);
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private UserService userService;
    @Autowired
    private HeartbeatRepository heartbeatRepository;

    @PostMapping("/typeDevices")
    @ResponseBody
    public List<Heartbeat> getDevicesByType(@RequestBody Map<String, String> request) {
        String type = request.get("type");
        String deviceStatus = "Idle";
        return heartbeatRepository.findByDeviceTypeAndDeviceStatus(type, deviceStatus);
    }

    @PostMapping("/getAllDevices")
    @ResponseBody
    public List<Heartbeat> getDevicesAll() {

        return heartbeatRepository.findAll();
    }


    @GetMapping("/deviceList")
    @ResponseBody
    public ResponseEntity<Page<Heartbeat>> getDevices(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String deviceType) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Heartbeat> heartbeats;

        if (deviceType != null) {
            heartbeats = deviceService.getHeartbeatsByDeviceType(deviceType, pageable);
        } else {
            heartbeats = deviceService.getHeartbeatsByDeviceType("pc", "Mobile", pageable);
        }

        return ResponseEntity.ok(heartbeats);
    }
    @GetMapping("/sysDevice")
    @ResponseBody
    public ResponseEntity<Page<Heartbeat>> getSysDevices(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Heartbeat> heartbeats;

        heartbeats = deviceService.getHeartbeatsByDeviceType("yanpan", "sys", pageable);

        return ResponseEntity.ok(heartbeats);
    }

//    @GetMapping("/deviceList")
//    public String viewWhitelist(Model model) {
//        model.addAttribute("devices", deviceService.getDeviceList());
//        // 获取当前登录的用户
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        String username = authentication.getName();
//        User user = userService.findByUsername(username);
//        model.addAttribute("currentUser", user);
//        return "deviceManage";
//    }
    @GetMapping("/deviceDetail/{id}")
    public String deviceInfo(@PathVariable Integer id,Model model) {
        // 获取当前登录的用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.findByUsername(username);
        model.addAttribute("currentUser", user);
        //设备信息

        return "forward:/spa.html";
    }


//    @DeleteMapping("/deleteDevice/{id}")
//    public ResponseEntity<Void> deleteDevice(@PathVariable Integer id) {
//        boolean isDeleted = deviceService.deleteDevice(id);
//
//        if (isDeleted) {
//            // 如果删除成功，返回204 No Content
//            return ResponseEntity.noContent().build();
//        } else {
//            // 如果任务不存在，返回404 Not Found
//            return ResponseEntity.notFound().build();
//        }
//    }

    @DeleteMapping("/deleteDevice")
    public ResponseEntity<String> deleteDevice(@RequestBody Map<String, Integer> request) {
        // 从请求体中获取 deviceId
        Integer id = request.get("id");

        logger.info("Deleting device with ID: {}", id);

        try {
            // 调用服务方法删除设备
            boolean isDeleted = deviceService.deleteDevice(id);

            if (isDeleted) {
                logger.info("Device with ID {} deleted successfully", id);
                // 如果删除成功，返回200 OK 并返回成功信息
                return ResponseEntity.ok("操作成功");
            } else {
                logger.warn("Device with ID {} not found", id);
                // 如果设备不存在，返回500 Internal Server Error 并返回失败信息
                return ResponseEntity.status(500).body("操作失败: 未找到设备");
            }
        } catch (Exception e) {
            logger.error("Error deleting device with ID: {}", id, e);
            // 如果发生异常，返回500 Internal Server Error 并返回异常信息
            return ResponseEntity.status(500).body("出现异常");
        }
    }

    @GetMapping("/deviceById")
    public ResponseEntity<DeviceDTO> getHeartbeat(@RequestParam(required = true) String deviceId) {
        DeviceDTO heartbeatDTO = deviceService.getHeartbeatDTOByDeviceId(deviceId);
        if (heartbeatDTO != null) {
            return ResponseEntity.ok(heartbeatDTO);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

}

