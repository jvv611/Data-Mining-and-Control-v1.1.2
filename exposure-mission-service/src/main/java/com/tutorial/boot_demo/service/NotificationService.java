package com.tutorial.boot_demo.service;

import com.tutorial.boot_demo.dao.MissionProgressRepository;
import com.tutorial.boot_demo.model.MissionDetail;
import com.tutorial.boot_demo.model.MissionProgress;
import jakarta.mail.MessagingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.style.ToStringCreator;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    @Autowired
    private EmailService emailService;

    @Autowired
    private MissionDetailService missionDetailService;

    @Autowired
    private MissionProgressRepository missionProgressRepository;

    public void sendMessagesToEmail(String email, Integer warningValue, Integer userId) {
        List<MissionDetail> messages = missionDetailService.findWarningDetailByUserIdAndWarningLevel(userId, warningValue);
        StringBuilder emailContent = new StringBuilder();

        // 处理失效爬取源
        //定义时间范围：昨日零点到今日零点（覆盖完整 24 小时）
        LocalDateTime startDate = LocalDate.now().minusDays(1).atStartOfDay();
        LocalDateTime endDate = startDate.plusDays(1);  // 结束时间为次日零点
//        LocalDateTime endDate = LocalDateTime.now(); // 结束时间为当前时间

        List<MissionProgress> progresses = missionProgressRepository.findDistinctByFailureConditions(
                userId,startDate, endDate
        );

        // LocalDate today = LocalDate.now();
        // LocalDate yesterday = today.minusDays(1);
        //List<MissionProgress> progresses = missionProgressRepository.findDistinctByFailureConditions(userId, yesterday, today);

        if (progresses != null && !progresses.isEmpty()) {
            emailContent.append("您有以下爬取源失效：<br>");
            for (MissionProgress progress : progresses) {
                emailContent.append("- 爬取源: ")
                        .append(progress.getFailureId())
                        .append("<br>");
                if(progress.getFailureVisit() == 1){
                    emailContent.append("- 详细信息: ")
                            .append("<br>")
                            .append("- failure_visit为1，即爬虫未能成功访问数据所在详情页")
                            .append("<br>");
                }
                if(progress.getFailureGet() == 1){
                    emailContent.append("- failure_get为1，即爬虫未能成功获取数据")
                            .append("<br>");
                }
                progress.setFailureGet(0);
                progress.setFailureVisit(0);
            }
            emailContent.append("<br>"); // 分隔段落
        }

        // 处理告警消息（新增 if 判断逻辑）
        if (messages != null && !messages.isEmpty()) {
            emailContent.append("您有以下告警信息：<br>");
            for (MissionDetail message : messages) {
                emailContent.append("- 任务ID: ").append(message.getMissionId())
                        .append(", 关键词: ").append(message.getKeywords())
                        .append(", 来源: ").append(message.getSource())
                        .append(", 标题: ").append(message.getTitle())
                        .append(", 发现时间: ").append(message.getDate())
                        .append(", 警告值: ").append(message.getOverallRate())
                        .append(", 警告等级: ").append(message.getLevel())
                        .append(", 链接: ").append(message.getLink())
                        .append("<br>");
            }
        } else {
            emailContent.append("暂无警告信息。<br>");
        }

        try {
            // 动态邮件主题（可选优化）
            String subject = "系统通知";//
            if ((messages != null && !messages.isEmpty())||(progresses != null && !progresses.isEmpty())) {
                subject = "告警与失效爬取源通知"; // 根据实际内容调整主题
            }
            emailService.sendEmail(email, subject, emailContent.toString());
        } catch (MessagingException e) {
            System.err.println("Failed to send email to " + email + ": " + e.getMessage());
        }
    }
}
