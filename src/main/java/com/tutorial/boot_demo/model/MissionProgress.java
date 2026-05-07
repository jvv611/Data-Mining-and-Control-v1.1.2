package com.tutorial.boot_demo.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "missionprogress",schema = "xlevon")
public class MissionProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "mission_sub_id")
    private int missionSubId;
    private String deviceId;
    private int missionSum;
    private LocalDateTime time;
    private int subId;
    private int warningNum;
    private int analysisCount;
    private int failureVisit;
    private String failureId;
    private double missionStatistic;
    private Integer failureGet;
    private Integer userId;
    @OneToMany(mappedBy = "missionProgress", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MissionDetail> missionDetails;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mission_id")
    private Mission mission;

    public int getSubId() {
        return subId;
    }

    public void setSubId(int subId) {
        this.subId = subId;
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

    public List<MissionDetail> getMissionDetails() {
        return missionDetails;
    }

    public void setMissionDetails(List<MissionDetail> missionDetails) {
        this.missionDetails = missionDetails;
    }

    public Mission getMission() {
        return mission;
    }

    public void setMission(Mission mission) {
        this.mission = mission;
    }

    public int getWarningNum() {
        return warningNum;
    }

    public void setWarningNum(int warningNum) {
        this.warningNum = warningNum;
    }

    public int getAnalysisCount() {
        return analysisCount;
    }

    public void setAnalysisCount(int analysisCount) {
        this.analysisCount = analysisCount;
    }

    public int getFailureVisit() {
        return failureVisit;
    }

    public void setFailureVisit(int failureVisit) {
        this.failureVisit = failureVisit;
    }

    public String getFailureId() {
        return failureId;
    }

    public void setFailureId(String failureId) {
        this.failureId = failureId;
    }

    public Integer getFailureGet() {
        return failureGet;
    }

    public void setFailureGet(Integer failureGet) {
        this.failureGet = failureGet;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }
}
