package com.tutorial.boot_demo.dto;

import com.tutorial.boot_demo.model.MissionDetail;
import com.tutorial.boot_demo.model.MissionProgress;

import java.time.LocalDateTime;

public class MissionDetailDTO {
    private int id;
    private int missionId;
    private String source;
    private String itemId;
    private String link;
    private String title;

    private Integer overallRate;
    private Integer textSimilarityRate;
    private Integer imageRate;
    private Integer audioRate;
    private Integer videoRate;
    private String videoLink;
    private String resultRoute;
    private String missionProgressDeviceId;
    private String keywords;
    private String level;
    private String type;
    private Integer isWarning;
    private LocalDateTime date;
    private Integer isMark;

    public static MissionDetailDTO from(MissionDetail detail) {
        if (detail == null) {
            return null;
        }
        MissionDetailDTO dto = new MissionDetailDTO();
        dto.setId(detail.getId());
        dto.setMissionId(detail.getMissionId());
        dto.setSource(detail.getSource());
        dto.setItemId(detail.getItemId());
        dto.setLink(detail.getLink());
        dto.setTitle(detail.getTitle());
        dto.setOverallRate(detail.getOverallRate());
        dto.setTextSimilarityRate(detail.getTextSimilarityRate());
        dto.setImageRate(detail.getImageRate());
        dto.setAudioRate(detail.getAudioRate());
        dto.setVideoRate(detail.getVideoRate());
        dto.setVideoLink(detail.getVideoLink());
        dto.setResultRoute(detail.getResultRoute());
        MissionProgress progress = detail.getMissionProgress();
        dto.setKeywords(detail.getKeywords());
//        dto.setKeywords(detail.getMissionProgress().getMission().getKeywords());
        dto.setLevel(detail.getLevel());
        dto.setIsWarning(detail.getIsWarning());
        dto.setIsMark(detail.getIsMark());
        dto.setDate(detail.getDate());
        Integer typyId=detail.getMissionProgress().getMission().getDeviceType();
        if(typyId==2){
            dto.setType("Mobile");
        }else{
            dto.setType("pc");
        }
        if (progress != null) {
            dto.setMissionProgressDeviceId(progress.getDeviceId());
        }
        return dto;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Integer getIsMark() {
        return isMark;
    }

    public void setIsMark(Integer isMark) {
        this.isMark = isMark;
    }

    public Integer getOverallRate() {
        return overallRate;
    }

    public Integer getTextSimilarityRate() {
        return textSimilarityRate;
    }

    public Integer getImageRate() {
        return imageRate;
    }

    public Integer getAudioRate() {
        return audioRate;
    }

    public Integer getVideoRate() {
        return videoRate;
    }

    public void setOverallRate(double overallRate) {
        this.overallRate = (int) overallRate;
    }

    public void setTextSimilarityRate(double textSimilarityRate) {
        this.textSimilarityRate = (int) textSimilarityRate;
    }

    public void setImageRate(double imageRate) {
        this.imageRate = (int) imageRate;
    }

    public void setAudioRate(double audioRate) {
        this.audioRate = (int) audioRate;
    }

    public void setVideoRate(double videoRate) {
        this.videoRate = (int) videoRate;
    }
    public String getMissionProgressDeviceId() {
        return missionProgressDeviceId;
    }

    public void setMissionProgressDeviceId(String missionProgressDeviceId) {
        this.missionProgressDeviceId = missionProgressDeviceId;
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

    public String getVideoLink() {
        return videoLink;
    }

    public void setVideoLink(String videoLink) {
        this.videoLink = videoLink;
    }

    public String getResultRoute() {
        return resultRoute;
    }

    public void setResultRoute(String resultRoute) {
        this.resultRoute = resultRoute;
    }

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

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }
}
