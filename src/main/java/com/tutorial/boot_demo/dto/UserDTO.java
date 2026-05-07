package com.tutorial.boot_demo.dto;

import com.tutorial.boot_demo.model.Mission;
import com.tutorial.boot_demo.model.User;
import jakarta.persistence.Column;


public class UserDTO {
    private Long userId;
    private String userName;
    private String userType;

    private Integer templatePer;
    private String email;

    private String department;

    private Integer whiteListPer;

    private Integer warningPer;

    private String realName;
    public static UserDTO from(User user) {
        UserDTO dto = new UserDTO();

        dto.setUserId(user.getUserId());
        dto.setUserName(user.getUserName());
        dto.setDepartment(user.getDepartment());
        dto.setEmail(user.getEmail());
        dto.setRealName(user.getRealName());
        dto.setUserType(user.getUserType());
        dto.setWhiteListPer(user.getWhiteListPer());
        dto.setTemplatePer(user.getTemplatePer());
        dto.setWarningPer(user.getWarningPer());

        return dto;
    }

    public Long getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public Integer getWhiteListPer() {
        return whiteListPer;
    }

    public void setWhiteListPer(Integer whiteListPer) {
        this.whiteListPer = whiteListPer;
    }

    public Integer getTemplatePer() {
        return templatePer;
    }

    public void setTemplatePer(Integer templatePer) {
        this.templatePer = templatePer;
    }

    public Integer getWarningPer() {
        return warningPer;
    }

    public void setWarningPer(Integer warningPer) {
        this.warningPer = warningPer;
    }
}
