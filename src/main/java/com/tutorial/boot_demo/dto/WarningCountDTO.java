package com.tutorial.boot_demo.dto;

import java.time.LocalDate;

public class WarningCountDTO {
    private LocalDate date;
    private Integer warningNumDay;

    public WarningCountDTO(LocalDate date, Integer warningNumDay) {
        this.date = date;
        this.warningNumDay = warningNumDay;
    }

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
}
