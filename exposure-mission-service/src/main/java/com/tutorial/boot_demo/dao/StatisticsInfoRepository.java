package com.tutorial.boot_demo.dao;

import com.tutorial.boot_demo.model.StatisticsInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface StatisticsInfoRepository extends JpaRepository<StatisticsInfo, LocalDate> {

    List<StatisticsInfo> findStatisticsInfosByDateBetween(LocalDate startDate,LocalDate endDate);
    StatisticsInfo findStatisticsInfoByDate(LocalDate today);


}
