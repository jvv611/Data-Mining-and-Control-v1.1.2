package com.tutorial.boot_demo.dao;

import com.tutorial.boot_demo.model.MissionProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface MissionProgressRepository extends JpaRepository<MissionProgress, Integer> {
    public List<MissionProgress> findMissionProgressesByMission_MissionId(Integer missionId);

    //根据用户id查询昨日到今日的missionProgress
    @Query("SELECT m FROM MissionProgress m " +
            "WHERE m.missionSubId IN (" +
            "SELECT MAX(m2.missionSubId) " +  // 选择每组中最大的 missionSubId（假设主键递增）
            "FROM MissionProgress m2 " +
            "WHERE m2.userId = :userId " +
            "AND (m2.failureGet = 1 OR m2.failureVisit = 1) " +  // 合并条件：failureGet 或 failureVisit 为 1
            "AND m2.time BETWEEN :startDate AND :endDate " +
            "GROUP BY m2.failureId" +         // 按 failureId 分组去重
            ")")
    List<MissionProgress> findDistinctByFailureConditions(
            @Param("userId") Integer userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

}
