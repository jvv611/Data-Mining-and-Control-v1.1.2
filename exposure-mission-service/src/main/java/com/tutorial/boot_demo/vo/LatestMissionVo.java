package com.tutorial.boot_demo.vo;

import java.text.DecimalFormat;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LatestMissionVo {

    private Integer missionId;

    private String keywords;

    private String date;

    private String type;

    private String warningGrade;

    private String sources;

    private String title;

    private String link;

    private String overallRate;

    private String textSimilarityRate;

    private String videoRate;

    private String audioRate;

    private String imageRate;

    public String getOverallRate() {
        return overallRate;
    }

    public void setOverallRate(Double overallRate) {
        this.overallRate = handleDecimal(overallRate);
    }

    public String getTextSimilarityRate() {
        return textSimilarityRate;
    }

    public void setTextSimilarityRate(Double textSimilarityRate) {
        this.textSimilarityRate = handleDecimal(textSimilarityRate);
    }

    public String getVideoRate() {
        return videoRate;
    }

    public void setVideoRate(Double videoRate) {
        this.videoRate = handleDecimal(videoRate);
    }

    public String getAudioRate() {
        return audioRate;
    }

    public void setAudioRate(Double audioRate) {
        this.audioRate = handleDecimal(audioRate);
    }

    public String getImageRate() {
        return imageRate;
    }

    public void setImageRate(Double imageRate) {
        this.imageRate = handleDecimal(imageRate);
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public LatestMissionVo() {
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

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getType() {
        return type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setType(String type) {
        StringBuilder sb = new StringBuilder();
        if(type.contains("0")) {
            sb.append("文字");
        }
        if(type.contains("1")) {
            sb.append(!sb.isEmpty() ? "/图片" : "图片");
        }
        if(type.contains("2")) {
            sb.append(!sb.isEmpty() ? "/视频" : "视频");
        }
        this.type = sb.toString();
    }

    public String getWarningGrade() {
        return warningGrade;
    }

    public void setWarningGrade(String warningGrade) {
        if("中".equals(warningGrade)) {
            this.warningGrade = "中度预警";
        }else if("低".equals(warningGrade)) {
            this.warningGrade = "轻度预警";
        }else if("高".equals(warningGrade)) {
            this.warningGrade = "高度预警";
        }else {
            this.warningGrade = "非告警";
        }
    }

    public String getSources() {
        return sources;
    }

    public void setSources(String sources) {
        this.sources = sources;
    }

    private String handleDecimal(Double num) {
        DecimalFormat df = new DecimalFormat("0.00");
        return df.format(num);
    }
}
