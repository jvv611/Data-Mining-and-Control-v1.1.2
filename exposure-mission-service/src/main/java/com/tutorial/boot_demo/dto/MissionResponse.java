package com.tutorial.boot_demo.dto;

import java.util.List;

public class MissionResponse {
    private MissionDTO mission;
    private List<MissionDetailDTO> missionDetails;

    private int totalPages;
    private long totalElements;
    private int currentPage;
    private int pageSize;

    // Getters and Setters
    public MissionDTO getMission() {
        return mission;
    }

    public void setMission(MissionDTO mission) {
        this.mission = mission;
    }

    public List<MissionDetailDTO> getMissionDetails() {
        return missionDetails;
    }

    public void setMissionDetails(List<MissionDetailDTO> missionDetails) {
        this.missionDetails = missionDetails;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public void setTotalElements(long totalElements) {
        this.totalElements = totalElements;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(int currentPage) {
        this.currentPage = currentPage;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }
}