package com.tutorial.boot_demo.dto;

import com.tutorial.boot_demo.model.Template;

public class TemplateDTO {
    private Integer missionId;
    private String keywords;
    private String site;
    private Integer cycleTime;
    private Integer cycleFre;
    private String description;
    private String name;
    private String collectType;
    private Integer deviceType;
//    private String deviceId;
//    private double progress;
//    private Integer warningNum;
//    private Integer collectCount;
    private Integer warningValue;
    private Integer isAttention;
    private String fileRoute;
    private String userName;
    private String realName;

    public static TemplateDTO fromWithout(Template mission) {
        TemplateDTO dto = new TemplateDTO();
        dto.setMissionId(mission.getMissionId());
        dto.setKeywords(mission.getKeywords());
        dto.setSite(mission.getSite());
        dto.setName(mission.getName());
        dto.setCycleTime(mission.getCycleTime());
        dto.setCycleFre(mission.getCycleFre());
        dto.setDescription(mission.getDescription());
        dto.setDeviceType(mission.getDeviceType());
//        dto.setDeviceId(mission.getDeviceId());
        dto.setCollectType(mission.getCollectType());
//        dto.setWarningNum(mission.getWarningNum());
        dto.setWarningValue(mission.getWarningValue());
        dto.setIsAttention(mission.getIsAttention());
        dto.setUserName((mission.getUser().getUserName()));

        dto.setRealName(mission.getUser().getRealName());
//        dto.setCollectCount(mission.getCollectCount());
//        dto.setProgress(mission.getProgress());


        return dto;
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

    public Integer getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(Integer deviceType) {
        this.deviceType = deviceType;
    }

//    public String getDeviceId() {
//        return deviceId;
//    }
//
//    public void setDeviceId(String deviceId) {
//        this.deviceId = deviceId;
//    }


//    public double getProgress() {
//        return progress;
//    }
//
//    public void setProgress(double progress) {
//        this.progress = progress;
//    }
//
//
//    public Integer getWarningNum() {
//        return warningNum;
//    }
//
//    public void setWarningNum(Integer warningNum) {
//        this.warningNum = warningNum;
//    }
//
//    public Integer getCollectCount() {
//        return collectCount;
//    }
//
//    public void setCollectCount(Integer collectCount) {
//        this.collectCount = collectCount;
//    }

    public Integer getWarningValue() {
        return warningValue;
    }

    public void setWarningValue(Integer warningValue) {
        this.warningValue = warningValue;
    }

    public Integer getIsAttention() {
        return isAttention;
    }

    public void setIsAttention(Integer isAttention) {
        this.isAttention = isAttention;
    }

    public String getFileRoute() {
        return fileRoute;
    }

    public void setFileRoute(String fileRoute) {
        this.fileRoute = fileRoute;
    }



    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }
}
