package com.tutorial.boot_demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "statisticsinfo",schema = "xlevon")
public class StatisticsInfo {
    @Id
    @Column(name = "date", unique = true)
    private LocalDate date;
    @Column(name = "warning_num_day")
    private Integer warningNumDay;
    @Column(name = "warning_num_week")
    private Integer warningNumWeek;
    @Column(name = "warning_num_month")
    private Integer warningNumMonth;
    @Column(name = "collect_num_day")
    private Integer collectNumDay;
    @Column(name = "collect_num_week")
    private Integer collectNumWeek;
    @Column(name = "collect_num_month")
    private Integer collectNumMonth;


    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Integer getWarningNumDay() {
        return warningNumDay;
    }

    public void setWarningNumDay(Integer warningNumDay) {
        this.warningNumDay = warningNumDay;
    }

    public Integer getWarningNumWeek() {
        return warningNumWeek;
    }

    public void setWarningNumWeek(Integer warningNumWeek) {
        this.warningNumWeek = warningNumWeek;
    }

    public Integer getWarningNumMonth() {
        return warningNumMonth;
    }

    public void setWarningNumMonth(Integer warningNumMonth) {
        this.warningNumMonth = warningNumMonth;
    }

    public Integer getCollectNumDay() {
        return collectNumDay;
    }

    public void setCollectNumDay(Integer collectNumDay) {
        this.collectNumDay = collectNumDay;
    }

    public Integer getCollectNumWeek() {
        return collectNumWeek;
    }

    public void setCollectNumWeek(Integer collectNumWeek) {
        this.collectNumWeek = collectNumWeek;
    }

    public Integer getCollectNumMonth() {
        return collectNumMonth;
    }

    public void setCollectNumMonth(Integer collectNumMonth) {
        this.collectNumMonth = collectNumMonth;
    }
}
