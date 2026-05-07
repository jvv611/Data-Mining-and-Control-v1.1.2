package com.tutorial.boot_demo.dto;

import com.tutorial.boot_demo.model.Mission;
import com.tutorial.boot_demo.model.User;
import com.tutorial.boot_demo.service.UserService;
import com.tutorial.boot_demo.service.WhitelistService;
import jakarta.persistence.Column;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class MissionDTO{
    private Integer missionId;

    private String keywords;
    private String site;
    private Integer warningValue;
    private Integer cycleTime;
    private Integer cycleFre;
    private String description;
    private String deviceId;
    private Integer deviceType;
    private Integer missionSum;
    private double progress;
    private String name;
    private String collectType;
    private Integer warningNum;
    private Integer collectCount;
    private Integer isAttention;
    private List<MissionProgressDTO> missionProgresses;

    private String userName;
    private LocalDateTime date;

    private UserDTO user;

    public static MissionDTO from(Mission mission) {
        MissionDTO dto = new MissionDTO();
        dto.setMissionId(mission.getMissionId());
        dto.setKeywords(mission.getKeywords());
        dto.setSite(mission.getSite());
        dto.setCycleTime(mission.getCycleTime());
        dto.setCycleFre(mission.getCycleFre());
        dto.setDescription(mission.getDescription());
        dto.setDeviceType(mission.getDeviceType());
        dto.setDeviceId(mission.getDeviceId());
        dto.setName(mission.getName());
        dto.setCollectType(mission.getCollectType());
        dto.setWarningNum(mission.getWarningNum());
        dto.setWarningValue(mission.getWarningValue());
        dto.setUser(UserDTO.from(mission.getUser()));
        dto.setDate(mission.getDate());
        dto.setCollectCount(mission.getCollectCount());

        dto.setProgress(mission.getProgress());
        dto.setIsAttention(mission.getIsAttention());

        dto.setMissionProgresses(mission.getMissionProgresses().stream()
                .map(MissionProgressDTO::from)
                .collect(Collectors.toList()));
        return dto;
    }
    public static MissionDTO fromWithout(Mission mission) {
        MissionDTO dto = new MissionDTO();
        dto.setMissionId(mission.getMissionId());
        dto.setKeywords(mission.getKeywords());
        dto.setSite(mission.getSite());
        dto.setName(mission.getName());
        dto.setCycleTime(mission.getCycleTime());
        dto.setCycleFre(mission.getCycleFre());
        dto.setDescription(mission.getDescription());
        dto.setDeviceType(mission.getDeviceType());
        dto.setDeviceId(mission.getDeviceId());
        dto.setCollectType(mission.getCollectType());
        dto.setWarningNum(mission.getWarningNum());
        dto.setWarningValue(mission.getWarningValue());
        dto.setIsAttention(mission.getIsAttention());
        dto.setUser(UserDTO.from(mission.getUser()));
        dto.setDate(mission.getDate());
        dto.setCollectCount(mission.getCollectCount());
        dto.setProgress(mission.getProgress());


        // 不包含 MissionProgress 信息
        dto.setMissionProgresses(null);
        return dto;
    }

    public Integer getCollectCount() {
        return collectCount;
    }

    public void setCollectCount(Integer collectCount) {
        this.collectCount = collectCount;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public UserDTO getUser() {
        return user;
    }

    public void setUser(UserDTO user) {
        this.user = user;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public Integer getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(Integer deviceType) {
        this.deviceType = deviceType;
    }

    public Integer getWarningValue() {
        return warningValue;
    }

    public void setWarningValue(Integer warningValue) {
        this.warningValue = warningValue;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }


    public String getCollectType() {
        return collectType;
    }

    public void setCollectType(String collectType) {
        this.collectType = collectType;
    }

    public Integer getWarningNum() {
        return warningNum;
    }

    public void setWarningNum(Integer warningNum) {
        this.warningNum = warningNum;
    }

    public Integer getIsAttention() {
        return isAttention;
    }

    public void setIsAttention(Integer isAttention) {
        this.isAttention = isAttention;
    }

    public List<MissionProgressDTO> getMissionProgresses() {
        return missionProgresses;
    }

    public void setMissionProgresses(List<MissionProgressDTO> missionProgresses) {
        this.missionProgresses = missionProgresses;
    }

    public double getProgress() {
        return progress;
    }

    public void setProgress(double progress) {
        this.progress = progress;
    }

    public Integer getMissionId() {
        return missionId;
    }

    public void setMissionId(Integer missionId) {
        this.missionId = missionId;
    }

    public String getKeywords() {
        return keywords;
    }

    public void setKeywords(String keywords) {
        this.keywords = keywords;
    }

    public String getSite() {
        return site;
    }

    public void setSite(String site) {
        this.site = site;
    }


    public Integer getCycleTime() {
        return cycleTime;
    }

    public void setCycleTime(Integer cycleTime) {
        this.cycleTime = cycleTime;
    }

    public Integer getCycleFre() {
        return cycleFre;
    }

    public void setCycleFre(Integer cycleFre) {
        this.cycleFre = cycleFre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getMissionSum() {
        return missionSum;
    }

    public void setMissionSum(Integer missionSum) {
        this.missionSum = missionSum;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }


}
