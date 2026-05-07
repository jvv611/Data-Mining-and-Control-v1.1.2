package com.tutorial.boot_demo.vo;

public class RealTimeMissionDetailVo {

    private String keywords;

    private String source;

    private String title;

    private String link;

    private String date;

    private Integer warningValue;

    private String level;

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getKeywords() {
        return keywords;
    }
    public void setKeywords(String keywords) {
        this.keywords = keywords;
    }
    public String getSource() {
        return source;
    }
    public void setSource(String source) {
        this.source = source;
    }
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public String getDate() {
        return date;
    }
    public void setDate(String date) {
        this.date = date;
    }
    public Integer getWarningValue() {
        return warningValue;
    }
    public void setWarningValue(Integer warningValue) {
        this.warningValue = warningValue;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }
}
