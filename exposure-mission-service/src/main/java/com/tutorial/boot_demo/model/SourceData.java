package com.tutorial.boot_demo.model;

public class SourceData {
    private String site;
    private Integer rank;

    public SourceData(String site, int rank) {
        this.site = site;
        this.rank = rank;
    }

    public String getSite() {
        return site;
    }

    public void setSite(String Site) {
        this.site = site;
    }


    public Integer getRank() {
        return rank;
    }

    public void setRank(Integer rank) {
        this.rank = rank;
    }
    @Override
    public String toString() {
        return "SourceData{" +
                "site='" + site + '\'' +
                ", rank=" + rank +
                '}';
    }
}
