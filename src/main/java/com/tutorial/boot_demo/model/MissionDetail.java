package com.tutorial.boot_demo.model;

import jakarta.persistence.*;
import org.hibernate.annotations.Where;

import java.time.LocalDateTime;

@Entity
@Table(name = "missiondetail",schema = "xlevon")
public class MissionDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private int missionId;
    private String source;
    private String itemId;
    private String link;
    private String title;
    private double overallRate;
    private double textSimilarityRate;
    private double imageRate;
    private double audioRate;
    private double videoRate;
    private String videoLink;
    private String resultRoute;
    private String keywords;
    private String level;
    @Column(name = "is_warning")
    private Integer isWarning;
    private Integer isMark;
    private Integer isAttention;
    private LocalDateTime date;
    private Integer userId;
    private Integer missionType;
    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.PERSIST)
    @JoinColumn(name = "mission_sub_id", referencedColumnName = "mission_sub_id")
    private MissionProgress missionProgress;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMissionId() {
        return missionId;
    }

    public void setMissionId(int missionId) {
        this.missionId = missionId;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getKeywords() {
        return keywords;
    }

    public void setKeywords(String keywords) {
        this.keywords = keywords;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public Integer getIsWarning() {
        return isWarning;
    }

    public void setIsWarning(Integer isWarning) {
        this.isWarning = isWarning;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public double getOverallRate() {
        return overallRate;
    }

    public void setOverallRate(double overallRate) {
        this.overallRate = overallRate;
    }

    public double getTextSimilarityRate() {
        return textSimilarityRate;
    }

    public void setTextSimilarityRate(double textSimilarityRate) {
        this.textSimilarityRate = textSimilarityRate;
    }

    public double getImageRate() {
        return imageRate;
    }

    public void setImageRate(double imageRate) {
        this.imageRate = imageRate;
    }

    public double getAudioRate() {
        return audioRate;
    }

    public void setAudioRate(double audioRate) {
        this.audioRate = audioRate;
    }

    public double getVideoRate() {
        return videoRate;
    }

    public void setVideoRate(double videoRate) {
        this.videoRate = videoRate;
    }

    public String getVideoLink() {
        return videoLink;
    }

    public void setVideoLink(String videoLink) {
        this.videoLink = videoLink;
    }

    public MissionProgress getMissionProgress() {
        return missionProgress;
    }

    public void setMissionProgress(MissionProgress missionProgress) {
        this.missionProgress = missionProgress;
    }

    public String getResultRoute() {
        return resultRoute;
    }

    public void setResultRoute(String resultRoute) {
        this.resultRoute = resultRoute;
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getIsMark() {
        return isMark;
    }

    public void setIsMark(Integer isMark) {
        this.isMark = isMark;
    }

    public Integer getMissionType() {
        return missionType;
    }

    public void setMissionType(Integer missionType) {
        this.missionType = missionType;
    }

    public Integer getIsAttention() {
        return isAttention;
    }

    public void setIsAttention(Integer isAttention) {
        this.isAttention = isAttention;
    }
}
