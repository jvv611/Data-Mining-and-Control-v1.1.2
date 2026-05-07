package com.tutorial.boot_demo.dto;

import com.tutorial.boot_demo.model.PermissionChangeRequest;

import java.time.LocalDateTime;

public class PermissionDTO {
    private Long id;
    private String userName;
    private String requestName;
    private String confirmName;
    private LocalDateTime requestDate;
    private LocalDateTime confirmDate;
    private String newPermission;
    private String permissionType;
    private String status;

    public PermissionDTO(PermissionChangeRequest permissionChangeRequest) {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }


    public String getRequestName() {
        return requestName;
    }

    public void setRequestName(String requestName) {
        this.requestName = requestName;
    }

    public String getConfirmName() {
        return confirmName;
    }

    public void setConfirmName(String confirmName) {
        this.confirmName = confirmName;
    }

    public LocalDateTime getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(LocalDateTime requestDate) {
        this.requestDate = requestDate;
    }

    public LocalDateTime getConfirmDate() {
        return confirmDate;
    }

    public void setConfirmDate(LocalDateTime confirmDate) {
        this.confirmDate = confirmDate;
    }

    public String getNewPermission() {
        return newPermission;
    }

    public void setNewPermission(String newPermission) {
        this.newPermission = newPermission;
    }

    public String getPermissionType() {
        return permissionType;
    }

    public void setPermissionType(String permissionType) {
        this.permissionType = permissionType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }


    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }
}
