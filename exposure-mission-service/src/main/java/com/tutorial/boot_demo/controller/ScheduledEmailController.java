package com.tutorial.boot_demo.controller;

import com.tutorial.boot_demo.model.ScheduledTask;
import com.tutorial.boot_demo.service.ScheduledDailyEmailService;
import com.tutorial.boot_demo.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.util.Map;


@Controller
public class ScheduledEmailController {
    private static final Logger logger = LoggerFactory.getLogger(MissionController.class);

    @Autowired
    private ScheduledDailyEmailService scheduledDailyEmailService;

    @Autowired
    private UserService userService;

    @PostMapping("/get-email-set")
    @ResponseBody
    public ResponseEntity<?> scheduleDailyEmail(@RequestBody Map<String, Integer> request) {
        try {
            // 输入验证
            Integer userId = request.get("userId");
            if (userId == null) {
                return ResponseEntity.badRequest().body("userId is required");
            }

            // 调用服务获取结果
            ScheduledTask scheduledTask = scheduledDailyEmailService.getSet(Long.valueOf(userId));
            scheduledTask.setUserName(userService.findUserNameById(Long.valueOf(userId)));

            // 返回结果
            if (scheduledTask != null) {
                return ResponseEntity.ok(scheduledTask); // 直接返回对象，Spring 会自动将其转换为 JSON
            } else {
                return ResponseEntity.status(HttpStatus.OK).body("无数据");
            }
        } catch (Exception e) {
            // 异常处理
            logger.error("Error while processing scheduleDailyEmail request for userId: {}", request.get("userId"), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Internal Server Error: " + e.getMessage());
        }
    }

    @PostMapping("/email-set")
    @ResponseBody
    public ResponseEntity<String> setEmail(@RequestParam Integer userId,
                                           @RequestParam String email,
                                           @RequestParam Integer warningLevel,
                                           @RequestParam LocalTime time,
                                           @RequestParam Integer isOpen,
                                           Model model) {
    try{
        ScheduledTask request = new ScheduledTask();
        request.setUserId(Long.valueOf(userId));
        request.setEmail(email);
        request.setWarningLevel(warningLevel);
        request.setTime(time);
        request.setIsOpen(isOpen);

        scheduledDailyEmailService.saveAndScheduleTask(request);
        return ResponseEntity.ok("Daily email scheduled successfully at " + request.getTime() + " each day.");

    } catch (Exception e) {
        // 日志记录
        logger.error("Error scheduling daily email", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to schedule daily email: " + e.getMessage());
    }
    }
}


