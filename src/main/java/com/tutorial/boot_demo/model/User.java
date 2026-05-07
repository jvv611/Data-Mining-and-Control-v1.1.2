package com.tutorial.boot_demo.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "users",schema = "xlevon")
public class User implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "user_name", unique = true)
    private String userName;

    @Column(name = "password")
    private String password;

    @Column(name = "user_type")
    private String userType;
    @Column(name = "email")
    private String email;
    @Column(name = "department")
    private String department;
    @Column(name = "real_name")
    private String realName;
    @Column(name = "template_per")
    private Integer templatePer;
    @Column(name = "whitelist_per")
    private Integer whiteListPer;
    @Column(name = "warning_per")
    private Integer warningPer;

    @Column(name = "login_attempts", nullable = false, columnDefinition = "int default 0")
    private int loginAttempts = 0;

    @Column(name = "lock_time")
    @Temporal(TemporalType.TIMESTAMP)
    private Date lockTime;

    // Getters 和 Setters
    public int getLoginAttempts() {
        return loginAttempts;
    }

    public void setLoginAttempts(int loginAttempts) {
        this.loginAttempts = loginAttempts;
    }

    public Date getLockTime() {
        return lockTime;
    }

    public void setLockTime(Date lockTime) {
        this.lockTime = lockTime;
    }
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Mission> missions;
    // Getters and setters
    public Long getUserId() {
        return userId;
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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public List<Mission> getMissions() {
        return missions;
    }

    public void setMissions(List<Mission> missions) {
        this.missions = missions;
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

    public Integer getTemplatePer() {
        return templatePer;
    }

    public void setTemplatePer(Integer templatePer) {
        this.templatePer = templatePer;
    }

    public Integer getWhiteListPer() {
        return whiteListPer;
    }

    public void setWhiteListPer(Integer whiteListPer) {
        this.whiteListPer = whiteListPer;
    }

    public Integer getWarningPer() {
        return warningPer;
    }

    public void setWarningPer(Integer warningPer) {
        this.warningPer = warningPer;
    }
}
