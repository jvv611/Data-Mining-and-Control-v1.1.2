package com.tutorial.boot_demo.dto;

public class KeywordWarningCountDTO {
    private String keywords;
    private Integer warningCount;

    public KeywordWarningCountDTO(String keywords, Integer warningCount) {
        this.keywords = keywords;
        this.warningCount = warningCount;
    }

    // Getters and Setters
    public String getKeywords() {
        return keywords;
    }

    public void setKeywords(String keywords) {
        this.keywords = keywords;
    }

    public Integer getWarningCount() {
        return warningCount;
    }

    public void setWarningCount(Integer warningCount) {
        this.warningCount = warningCount;
    }
}
