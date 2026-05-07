package com.tutorial.boot_demo.dto;

import com.tutorial.boot_demo.model.MissionProgress;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class MissionProgressDTO {
    private int missionSubId;
    private String deviceId;
    private int missionSum;
    private LocalDateTime time;
    private double missionStatistic;
    private int warningNum;
    private int analysisCount;
    private List<MissionDetailDTO> missionDetails;

    // 如果需要，可以添加一个静态方法将 MissionProgress 转换为 MissionProgressDTO
    public static MissionProgressDTO from(MissionProgress missionProgress) {
        MissionProgressDTO dto = new MissionProgressDTO();
        dto.setMissionSubId(missionProgress.getMissionSubId());
        dto.setDeviceId(missionProgress.getDeviceId());
        dto.setMissionSum(missionProgress.getMissionSum());
        dto.setTime(missionProgress.getTime());
        dto.setMissionStatistic(missionProgress.getMissionStatistic());
        dto.setWarningNum(missionProgress.getWarningNum());
        dto.setAnalysisCount(missionProgress.getAnalysisCount());
        dto.setMissionDetails(missionProgress.getMissionDetails().stream()
                .map(MissionDetailDTO::from)
                .collect(Collectors.toList()));
        return dto;
    }


    // 构造函数，getters 和 setters
    // ...


    public int getAnalysisCount() {
        return analysisCount;
    }

    public void setAnalysisCount(int analysisCount) {
        this.analysisCount = analysisCount;
    }

    public int getWarningNum() {
        return warningNum;
    }

    public void setWarningNum(int warningNum) {
        this.warningNum = warningNum;
    }

    public int getMissionSubId() {
        return missionSubId;
    }

    public void setMissionSubId(int missionSubId) {
        this.missionSubId = missionSubId;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public int getMissionSum() {
        return missionSum;
    }

    public void setMissionSum(int missionSum) {
        this.missionSum = missionSum;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public void setTime(LocalDateTime time) {
        this.time = time;
    }

    public double getMissionStatistic() {
        return missionStatistic;
    }

    public void setMissionStatistic(double missionStatistic) {
        this.missionStatistic = missionStatistic;
    }

    public List<MissionDetailDTO> getMissionDetails() {
        return missionDetails;
    }

    public void setMissionDetails(List<MissionDetailDTO> missionDetails) {
        this.missionDetails = missionDetails;
    }


}
