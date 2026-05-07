package com.tutorial.boot_demo.service;

import com.tutorial.boot_demo.dao.ScheduledTaskRepository;
import com.tutorial.boot_demo.model.MissionDetail;
import com.tutorial.boot_demo.model.ScheduledTask;
import jakarta.annotation.PostConstruct;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;
import java.util.logging.Logger;

@Service
public class ScheduledDailyEmailService {
    private static final org.slf4j.Logger logger = LoggerFactory.getLogger(MissionService.class);

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private TaskScheduler taskScheduler;

    @Autowired
    private ScheduledTaskRepository scheduledTaskRepository;

    @Autowired
    private EmailService emailService;

    private final ConcurrentHashMap<String, ScheduledFuture<?>> scheduledTasks = new ConcurrentHashMap<>();

    public ScheduledTask getSet(Long userId) {
        return scheduledTaskRepository.findByUserId(userId);
    }

    @PostConstruct
    public void initializeTasks() {
        List<ScheduledTask> tasks = scheduledTaskRepository.findAll();
        for (ScheduledTask task : tasks) {
            scheduleDailyEmail(task);
        }
    }

    public void scheduleDailyEmail(ScheduledTask task) {
        Integer userId = Math.toIntExact(task.getUserId());
        LocalTime localTime = task.getTime();
        String userEmail = task.getEmail();
        Integer warningLevel = task.getWarningLevel();

        // 判断是否已存在该用户ID的任务，若存在则取消
        if (scheduledTasks.containsKey(userId.toString())) {
            scheduledTasks.get(userId.toString()).cancel(false);
            logger.info("Cancelled existing task for user {}", userId);
        }

        // 定时任务的逻辑
        ScheduledFuture<?> future = taskScheduler.scheduleAtFixedRate(() -> {
            // 仅在 isOpen 为 1 时发送邮件
            if (task.getIsOpen() == 1) {
                try {
                    notificationService.sendMessagesToEmail(userEmail, warningLevel, userId);
                    logger.info("Sent email to user {}", userId);
                } catch (Exception e) {
                    logger.warn("Failed to send email to " + userEmail + ". Error: " + e.getMessage());
                }
            } else {
                logger.info("Email sending is disabled for user {}", userId);
            }
        }, getInitialDelay(localTime), 24 * 60 * 60 * 1000L);

        // 使用 userId 作为任务的唯一标识
        scheduledTasks.put(userId.toString(), future);
    }

    private Date getInitialDelay(LocalTime time) {
        LocalDateTime nextRun = LocalDate.now().atTime(time);
        if (nextRun.isBefore(LocalDateTime.now())) {
            nextRun = nextRun.plusDays(1);
        }
        return Date.from(nextRun.atZone(ZoneId.systemDefault()).toInstant());
    }

    public void saveAndScheduleTask(ScheduledTask request) {
        // 通过 userId 查找现有记录
        ScheduledTask existingTask = scheduledTaskRepository.findByUserId(request.getUserId());

        if (existingTask != null) {
            // 如果记录存在，更新数据
            existingTask.setUserId(request.getUserId());
            existingTask.setTime(request.getTime());
            existingTask.setEmail(request.getEmail());
            existingTask.setWarningLevel(request.getWarningLevel());
            existingTask.setIsOpen(request.getIsOpen());
            scheduledTaskRepository.save(existingTask);
        } else {
            // 如果记录不存在，保存新数据
            ScheduledTask newTask = new ScheduledTask();
            newTask.setUserId(request.getUserId());
            newTask.setEmail(request.getEmail());
            newTask.setTime(request.getTime());
            newTask.setWarningLevel(request.getWarningLevel());
            newTask.setIsOpen(request.getIsOpen());
            scheduledTaskRepository.save(newTask);
        }

        // 判断是否开启邮箱推送功能
        if (request.getIsOpen() == 1) {
            // 开启，则重新调度任务
            scheduleDailyEmail(request);
        } else {
            // 关闭，则取消任务
            ScheduledFuture<?> future = scheduledTasks.get(request.getUserId().toString());
            if (future != null) {
                future.cancel(false);
                logger.info("Cancelled scheduled email task for user {}", request.getUserId());
            } else {
                logger.warn("No scheduled task found for user {} with email: {}", request.getUserId(), request.getEmail());
            }
        }
    }

    /**
     * 批量发送重点任务告警邮件给所有启用的订阅邮箱
     */
    public void sendMissionDetailsBatchToAllScheduledEmails(List<MissionDetail> attentionDetails) {
        List<ScheduledTask> scheduledTasks = scheduledTaskRepository.findAll();

        // 构建邮件内容
        String content = buildBatchEmailContent(attentionDetails);
        String subject = "重点任务批量告警通知";

        for (ScheduledTask task : scheduledTasks) {
            if (task.getIsOpen() != null && task.getIsOpen() == 1) {
                try {
                    emailService.sendEmail(task.getEmail(), subject, content);
                    logger.info("成功发送重点任务批量告警邮件到 {}", task.getEmail());
                } catch (Exception e) {
                    logger.error("发送邮件到 {} 失败: {}", task.getEmail(), e.getMessage());
                }
            }
        }
    }

    /**
     * 构建批量邮件正文内容
     */
    private String buildBatchEmailContent(List<MissionDetail> attentionDetails) {
        StringBuilder sb = new StringBuilder();
        sb.append("尊敬的用户，您有以下重点任务告警：<br><br>");

        for (MissionDetail detail : attentionDetails) {
            sb.append("任务ID: ").append(detail.getMissionId()).append("<br>");
            sb.append("关键字: ").append(detail.getKeywords()).append("<br>");
            sb.append("标题: ").append(detail.getTitle()).append("<br>");
            sb.append("告警等级: ").append(detail.getLevel()).append("<br>");
            sb.append("相似度: ").append(detail.getOverallRate()).append("<br>");
            sb.append("链接: ").append(detail.getLink()).append("<br>");
            sb.append("时间: ").append(detail.getDate()).append("<br>");
            sb.append("<hr>");
        }

        sb.append("<br>请及时处理相关任务。");
        return sb.toString();
    }
}


