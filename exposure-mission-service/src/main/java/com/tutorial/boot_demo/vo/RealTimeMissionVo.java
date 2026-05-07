package com.tutorial.boot_demo.vo;

import org.springframework.data.util.Pair;

import java.util.*;

public class RealTimeMissionVo {

    private Integer missionId;

    private String keywords;

    private String deviceId;

    private Integer collectSum;

    private Integer missionSum;

    private Integer warningSum;

    private Double progress;

    private List<Pair<String, Integer>> sourceStatus;

    private Integer highLevelsCount = 0;

    private Integer midLevelsCount = 0;

    private Integer lowLevelsCount = 0;

    List<Map.Entry<String, Integer>> sources = new ArrayList<>();


    public Integer getHighLevelsCount() {
        return highLevelsCount;
    }

    public void setHighLevelsCount(Integer highLevelsCount) {
        this.highLevelsCount = highLevelsCount;
    }

    public Integer getMidLevelsCount() {
        return midLevelsCount;
    }

    public void setMidLevelsCount(Integer midLevelsCount) {
        this.midLevelsCount = midLevelsCount;
    }

    public Integer getLowLevelsCount() {
        return lowLevelsCount;
    }

    public void setLowLevelsCount(Integer lowLevelsCount) {
        this.lowLevelsCount = lowLevelsCount;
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

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        if(deviceId.contains(",")) {
            deviceId = deviceId.split(",")[0];
        }
        if(deviceId.contains("Device")) {
            deviceId = deviceId.split("Device")[1];
        }
        this.deviceId = deviceId;
    }

    public Integer getCollectSum() {
        return collectSum;
    }

    public void setCollectSum(Integer missionSum) {
        this.collectSum = missionSum;
    }

    public Integer getWarningSum() {
        return warningSum;
    }

    public void setWarningSum(Integer warningSum) {
        this.warningSum = warningSum;
    }

    public Double getProgress() {
        return progress;
    }

    public void setProgress(Double progress) {
        this.progress = progress;
    }

    public List<Pair<String, Integer>> getSourceStatus() {
        return sourceStatus;
    }

    public void setSourceStatus(List<Pair<String, Integer>> sourceStatus) {
        this.sourceStatus = sourceStatus;
    }

    public Integer getMissionSum() {
        return missionSum;
    }

    public void setMissionSum(Integer missionSum) {
        this.missionSum = missionSum;
    }

    public List<Map.Entry<String, Integer>> getSources() {
        return sources;
    }

    public void setSources(String sourceStr) {
        if(sourceStr==null || sourceStr.isEmpty()) {
            return;
        }
        String[] strs  = sourceStr.split(",");
        for (String str : strs) {
            int idx = str.lastIndexOf("*");
            sources.add(Map.entry(str.substring(0, idx), Integer.parseInt(str.substring(idx + 1))));
        }
        sources.sort((o1, o2) -> o2.getValue().compareTo(o1.getValue()));
    }
}
