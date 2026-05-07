package com.tutorial.boot_demo.dao;

import com.tutorial.boot_demo.model.MissionDetail;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MissionDetailRepository extends JpaRepository<MissionDetail, Long> {
    public List<MissionDetail> findMissionDetailByMissionProgress_MissionSubId(Integer missionSubId);

    //任务详细接口数据
    @Query(value = "SELECT * FROM xlevon.missiondetail WHERE (:missionId IS NULL OR mission_id = :missionId) AND is_warning = 1 ORDER BY id DESC LIMIT :limit OFFSET :offset", nativeQuery = true)
    List<MissionDetail> findMissionDetailsByParams(@Param("missionId") Integer missionId, @Param("limit") Integer limit, @Param("offset") Integer offset);

    @Query(value = "SELECT COUNT(*) FROM xlevon.missiondetail WHERE (:missionId IS NULL OR mission_id = :missionId) AND is_warning = 1", nativeQuery = true)
    long countByParams(@Param("missionId") Integer missionId);

    @Query("SELECT m FROM MissionDetail m JOIN FETCH m.missionProgress WHERE m.isWarning = :isWarning AND m.missionId = :missionId ORDER BY m.id DESC")
    List<MissionDetail> findByIsWarningAndMissionId(@Param("isWarning") Integer isWarning, @Param("missionId") Integer missionId);

    MissionDetail findById(int id);

    //    @Query(value = "SELECT md FROM MissionDetail md JOIN FETCH md.missionProgress WHERE md.overallRate > :threshold ORDER BY md.id DESC LIMIT 20")
//    List<MissionDetail> findTop20ByOverallRateGreaterThanOrderByCreatedAtDesc(@Param("threshold") double threshold);
    //主页警告查询
    @Query("SELECT m FROM MissionDetail m JOIN FETCH m.missionProgress WHERE m.isWarning = :isWarning AND m.isMark = :isMark ORDER BY m.id DESC LIMIT 20")
    List<MissionDetail> findTop20ByOverallRateGreaterThanOrderByCreatedAtDesc(@Param("isWarning") Integer isWarning, @Param("isMark") Integer isMark);

    @Query("SELECT m FROM MissionDetail m  JOIN FETCH m.missionProgress WHERE m.isWarning = :isWarning AND m.isMark = :isMark AND m.userId = :userId ORDER BY m.id DESC LIMIT 20")
    List<MissionDetail> findTop20ByUserIdThanOrderByCreatedAtDesc(@Param("isWarning") Integer isWarning, @Param("isMark") Integer isMark, @Param("userId") Integer userId);

    @Modifying
    @Transactional
    @Query("UPDATE MissionDetail m SET m.isWarning = 0 WHERE m.id = :id")
    int updateIsWarningToZero(@Param("id") Integer id);

    //警告页面查询
//    @Query("SELECT m FROM MissionDetail m WHERE m.isWarning = :isWarning AND m.isMark = :isMark ORDER BY m.id DESC")
//    List<MissionDetail> findMissionDetailsByIsWarningAndIsMark(@Param("isWarning") Integer isWarning, @Param("isMark") Integer isMark);
//
//    @Query("SELECT m FROM MissionDetail m WHERE m.isWarning = :isWarning AND m.isMark = :isMark AND m.userId = :userId ORDER BY m.id DESC")
//    List<MissionDetail> findMissionDetailsByIsWarningAndIsMarkAndUserId(@Param("isWarning") Integer isWarning, @Param("isMark") Integer isMark, @Param("userId") Integer userId);
//    @Query("SELECT m FROM MissionDetail m WHERE m.isWarning = :isWarning AND m.isMark = :isMark ORDER BY m.id DESC")
//    Page<MissionDetail> findMissionDetailsByIsWarningAndIsMark(@Param("isWarning") Integer isWarning, @Param("isMark") Integer isMark, Pageable pageable);
//
//    @Query("SELECT m FROM MissionDetail m WHERE m.isWarning = :isWarning AND m.isMark = :isMark AND m.userId = :userId ORDER BY m.id DESC")
//    Page<MissionDetail> findMissionDetailsByIsWarningAndIsMarkAndUserId(@Param("isWarning") Integer isWarning, @Param("isMark") Integer isMark, @Param("userId") Integer userId, Pageable pageable);

//    @Query(value = "SELECT m FROM MissionDetail m WHERE m.isWarning = :isWarning AND m.isMark = :isMark ORDER BY m.id DESC")
//    Page<MissionDetail> findMissionDetailsByIsWarningAndIsMark(@Param("isWarning") Integer isWarning, @Param("isMark") Integer isMark, Pageable pageable);
//
//    @Query(value = "SELECT m FROM MissionDetail m WHERE m.isWarning = :isWarning AND m.isMark = :isMark AND m.userId = :userId ORDER BY m.id DESC")
//    Page<MissionDetail> findMissionDetailsByIsWarningAndIsMarkAndUserId(@Param("isWarning") Integer isWarning, @Param("isMark") Integer isMark, @Param("userId") Integer userId, Pageable pageable);

//    @Query(value = "SELECT * FROM xlevon.missiondetail WHERE is_warning = :isWarning AND is_mark = :isMark ORDER BY id DESC LIMIT :limit OFFSET :offset", nativeQuery = true)
//    List<MissionDetail> findMissionDetailsByIsWarningAndIsMark(@Param("isWarning") Integer isWarning, @Param("isMark") Integer isMark, @Param("limit") Integer limit, @Param("offset") Integer offset);
//
//    @Query(value = "SELECT * FROM xlevon.missiondetail WHERE is_warning = :isWarning AND is_mark = :isMark AND user_id = :userId ORDER BY id DESC LIMIT :limit OFFSET :offset", nativeQuery = true)
//    List<MissionDetail> findMissionDetailsByIsWarningAndIsMarkAndUserId(@Param("isWarning") Integer isWarning, @Param("isMark") Integer isMark, @Param("userId") Integer userId, @Param("limit") Integer limit, @Param("offset") Integer offset);

    //可用
//    @Query(value = "SELECT * FROM xlevon.missiondetail WHERE is_warning = :isWarning AND is_mark = :isMark ORDER BY id DESC LIMIT :limit OFFSET :offset", nativeQuery = true)
//    List<MissionDetail> findMissionDetailsByIsWarningAndIsMark(@Param("isWarning") Integer isWarning, @Param("isMark") Integer isMark, @Param("limit") Integer limit, @Param("offset") Integer offset);
//
//    @Query(value = "SELECT * FROM xlevon.missiondetail WHERE is_warning = :isWarning AND is_mark = :isMark AND user_id = :userId ORDER BY id DESC LIMIT :limit OFFSET :offset", nativeQuery = true)
//    List<MissionDetail> findMissionDetailsByIsWarningAndIsMarkAndUserId(@Param("isWarning") Integer isWarning, @Param("isMark") Integer isMark, @Param("userId") Integer userId, @Param("limit") Integer limit, @Param("offset") Integer offset);
//
//    @Query(value = "SELECT COUNT(*) FROM xlevon.missiondetail WHERE is_warning = :isWarning AND is_mark = :isMark", nativeQuery = true)
//    long countByIsWarningAndIsMark(@Param("isWarning") Integer isWarning, @Param("isMark") Integer isMark);
//
//    @Query(value = "SELECT COUNT(*) FROM xlevon.missiondetail WHERE is_warning = :isWarning AND is_mark = :isMark AND user_id = :userId", nativeQuery = true)
//    long countByIsWarningAndIsMarkAndUserId(@Param("isWarning") Integer isWarning, @Param("isMark") Integer isMark, @Param("userId") Integer userId)
    @Query(value = "SELECT * FROM xlevon.missiondetail WHERE (:isWarning IS NULL OR is_warning = :isWarning) AND " +
            "(:isMark IS NULL OR is_mark = :isMark) AND " +
            "(:missionType IS NULL OR mission_type = :missionType) AND " +
            "(:level IS NULL OR level = :level) AND " +
            "(CAST(:startDate AS TIMESTAMP) IS NULL OR (date >= CAST(:startDate AS TIMESTAMP) AND date < CAST(:endDate AS TIMESTAMP))) AND " +
            "(:userId IS NULL OR user_id = :userId) AND " +
            "(:missionId IS NULL OR mission_id LIKE CONCAT('%', :missionId, '%')) AND " +
            "(:keywords IS NULL OR keywords LIKE CONCAT('%', :keywords, '%')) AND " +
            "(:title IS NULL OR title LIKE CONCAT('%', :title, '%')) AND " +
            "(:isAttention IS NULL OR is_attention = :isAttention) AND " +
            "(:source IS NULL OR source LIKE CONCAT('%', :source, '%')) ORDER BY id DESC LIMIT :limit OFFSET :offset", nativeQuery = true)
    List<MissionDetail> findMissionDetailsByParams(
            @Param("isWarning") Integer isWarning,
            @Param("isMark") Integer isMark,
            @Param("userId") Integer userId,
            @Param("missionId") String missionId,
            @Param("keywords") String keywords,
            @Param("source") String source,
            @Param("limit") Integer limit,
            @Param("offset") Integer offset,
            @Param("missionType") Integer missionType,
            @Param("level") String level,
            @Param("title") String title,
            @Param("isAttention") Integer isAttention,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query(value = "SELECT COUNT(*) FROM xlevon.missiondetail WHERE (:isWarning IS NULL OR is_warning = :isWarning) AND " +
            "(:isMark IS NULL OR is_mark = :isMark) AND " +
            "(:missionType IS NULL OR mission_type = :missionType) AND " +
            "(:level IS NULL OR level = :level) AND " +
            "(CAST(:startDate AS TIMESTAMP) IS NULL OR (date >= CAST(:startDate AS TIMESTAMP) AND date < CAST(:endDate AS TIMESTAMP))) AND " +
            "(:userId IS NULL OR user_id = :userId) AND " +
            "(:missionId IS NULL OR mission_id LIKE CONCAT('%', :missionId, '%')) AND " +
            "(:keywords IS NULL OR keywords LIKE CONCAT('%', :keywords, '%')) AND " +
            "(:title IS NULL OR title LIKE CONCAT('%', :title, '%')) AND " +
            "(:isAttention IS NULL OR is_attention = :isAttention) AND " +
            "(:source IS NULL OR source LIKE CONCAT('%', :source, '%'))", nativeQuery = true)
    long countByParams(
            @Param("isWarning") Integer isWarning,
            @Param("isMark") Integer isMark,
            @Param("userId") Integer userId,
            @Param("missionId") String missionId,
            @Param("keywords") String keywords,
            @Param("source") String source,
            @Param("missionType") Integer missionType,
            @Param("level") String level,
            @Param("title") String title,
            @Param("isAttention") Integer isAttention,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    @Query(value = "SELECT * FROM xlevon.missiondetail WHERE is_warning = :isWarning AND is_mark = :isMark ORDER BY id DESC LIMIT :limit OFFSET :offset", nativeQuery = true)
    List<MissionDetail> findMissionDetailsByIsWarningAndIsMarkWithPagination(
            @Param("isWarning") Integer isWarning,
            @Param("isMark") Integer isMark,
            @Param("limit") Integer limit,
            @Param("offset") Integer offset
    );

    @Modifying
    @Transactional
    @Query("UPDATE MissionDetail m SET m.isMark = 0 WHERE m.id = :id")
    int updateIsMarkToZero(@Param("id") Integer id);

    @Modifying
    @Transactional
    @Query("UPDATE MissionDetail m SET m.isMark = 1 WHERE m.id = :id")
    int updateIsMarkToOne(Integer id);


    //邮件提醒
    @Query("SELECT m FROM MissionDetail m WHERE m.userId = :userId AND m.isWarning = 1 AND m.level = '高' AND m.date BETWEEN :startDate AND :endDate")
    List<MissionDetail> findByUserIdAndLevelHeavyAndDateBetween(
            @Param("userId") Integer userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    @Query("SELECT m FROM MissionDetail m WHERE m.userId = :userId AND m.isWarning = 1 AND m.level IN ('高', '中') AND m.date BETWEEN :startDate AND :endDate")
    List<MissionDetail> findByUserIdAndLevelHeavyOrModerateAndDateBetween(
            @Param("userId") Integer userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    @Query("SELECT m FROM MissionDetail m WHERE m.userId = :userId AND m.isWarning = 1 AND m.level IN ('高', '中', '低') AND m.date BETWEEN :startDate AND :endDate")
    List<MissionDetail> findByUserIdAndLevelHeavyModerateOrLightAndDateBetween(
            @Param("userId") Integer userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    @Query("select count(1) from MissionDetail where isWarning = :isWarning")
    Long countMissionDetailsByIsWarning(@Param("isWarning") int isWarning);

    @Query("SELECT count(1) from MissionDetail m where m.date >= :date")
    Long countMissionDetailByDate(@Param("date") LocalDateTime date);

    // 获取指定日期范围的任务详情
    @Query("SELECT m from MissionDetail m where m.isWarning = 1 and m.date >= :start and m.date < :end")
    List<MissionDetail> findMissionDetailByDate(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("select count(*) from MissionDetail m where m.isWarning = 1 and m.date >= :start and m.date < :end and m.source = :source")
    Long countMissionDetailsBetweenDatesBySource(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end, @Param("source") String source);

    //驾驶舱

    // 查询指定日期之后的告警任务详情
    @Query("select m from MissionDetail m where m.date is not null and m.date >= :date and m.isWarning = :isWarning")
    List<MissionDetail> findMissionDetailByDateAndIsWarning(@Param("date") LocalDateTime date, @Param("isWarning") int isWarning);

    // 查询最新N条任务详情
    @Query("select m from MissionDetail m where m.isWarning = 1 and m.date is not null order by m.date desc LIMIT 5")
    List<MissionDetail> findNewestMissionDetailByPage(@Param("pageNum") int limit);

    // 根据mission_id查询MissionDetail
    @Query("select m from MissionDetail m where m.isWarning = 1 and m.missionId = :missionId")
    List<MissionDetail> findMissionDetailByMissionId(@Param("missionId") Integer missionId);

    // 获取前N个最多任务详情信息数量的平台
    @Query("select m.source, count(m.source) as detailCount from MissionDetail m where m.isWarning = 1 group by m.source order by detailCount desc LIMIT 5")
    List<Object> findTopNMissionDetailCountGroupBySource(int topN);

    // 获取前5个最多任务详情信息数量的平台
    @Query("select m.source, count(m.source) as detailCount from MissionDetail m where m.isWarning = 1 group by m.source order by detailCount desc LIMIT 5")
    List<Object[]> findTopNMissionDetailCountGroupBySourcePdf(int topN);

    //最近七天告警源分布
    @Query(value = "SELECT m.source, COUNT(m.source) as detailCount " +
            "FROM xlevon.missiondetail m " +
            "WHERE m.is_warning = 1 " +
            "AND m.date >= CURRENT_DATE - INTERVAL '7 days' " +
            "GROUP BY m.source " +
            "ORDER BY COUNT(m.source) DESC " +
            "LIMIT 5", nativeQuery = true)
    List<Object[]> findTopNMissionDetailCountGroupBySourcePdf();

    //最近七天告警级别分布测试
    @Query(value = "SELECT m.source, COUNT(m.source) as detailCount " +
            "FROM xlevon.missiondetail m " +
            "WHERE (CASE WHEN :level = '泄露' THEN m.is_mark " +
            "WHEN :level = '告警' THEN m.is_warning " +
            "ELSE 0 END) = 1 " +  // 动态字段匹配
            "AND m.date >= CURRENT_DATE - CAST(:days || ' days' AS INTERVAL) " +
            "GROUP BY m.source " +
            "ORDER BY COUNT(m.source) DESC " +
            "LIMIT 5",
            nativeQuery = true)
    List<Object[]> findTopNMissionDetailCountGroupBySourcePdf(
            @Param("days") String days,
            @Param("level") String level
    );

    //最近七天告警关键词分布
    @Query(value = "SELECT m.date, m.keywords, COUNT(*) as warningCount " +
            "FROM xlevon.missiondetail m " +
            "WHERE m.is_warning = 1 " +
            "AND m.date >= CURRENT_DATE - INTERVAL '7 days' " +
            "GROUP BY m.date, m.keywords " +
            "ORDER BY COUNT(*) DESC " +
            "LIMIT 7", nativeQuery = true)
    List<Object[]> findTopKeywordsByWarningCountLast7Days();


    //通用测试
    @Query(value = "SELECT m.date, m.keywords, COUNT(*) as warningCount " +
            "FROM xlevon.missiondetail m " +
            "WHERE (CASE WHEN :level = '泄露' THEN m.is_mark " +
            "WHEN :level = '告警' THEN m.is_warning " +
            "ELSE 0 END) = 1 " +
            "AND m.date >= CURRENT_DATE - CAST(:days || ' days' AS INTERVAL) " +
            "GROUP BY m.date, m.keywords " +
            "ORDER BY COUNT(*) DESC " +
            "LIMIT 7",
            nativeQuery = true)
    List<Object[]> findTopKeywordsByAlertType(
            @Param("days") String days,
            @Param("level") String level
    );

    //数量最多的采集源
    @Query(value = "SELECT m.source, COUNT(*) as sourceCount " +
            "FROM xlevon.missiondetail m " +
            "WHERE (CASE WHEN :level = '泄露' THEN m.is_mark " +
            "WHEN :level = '告警' THEN m.is_warning " +
            "ELSE 0 END) = 1 " +
            "AND m.date >= CURRENT_TIMESTAMP - CAST(:days || ' days' AS INTERVAL) " +
            "GROUP BY m.source " +
            "ORDER BY COUNT(*) DESC " +
            "LIMIT 1",
            nativeQuery = true)
    List<Object[]> findTopSourceByLevel(@Param("days") String days, @Param("level") String level);

    //数量最多的关键词
    @Query(value = "SELECT m.keywords, COUNT(*) as keywordsCount " +
            "FROM xlevon.missiondetail m " +
            "WHERE (CASE WHEN :level = '泄露' THEN m.is_mark " +
            "WHEN :level = '告警' THEN m.is_warning " +
            "ELSE 0 END) = 1 " +
            "AND m.date >= CURRENT_TIMESTAMP - CAST(:days || ' days' AS INTERVAL) " +
            "GROUP BY m.keywords " +
            "ORDER BY COUNT(*) DESC " +
            "LIMIT 1",
            nativeQuery = true)
    List<Object[]> findTopKeyWordsByLevel(@Param("days") String days, @Param("level") String level);


    //数量最多的一天
    @Query(value = "SELECT m.date, COUNT(*) as dateCount " +
            "FROM xlevon.missiondetail m " +
            "WHERE (CASE WHEN :level = '泄露' THEN m.is_mark " +
            "WHEN :level = '告警' THEN m.is_warning " +
            "ELSE 0 END) = 1 " +
            "AND m.date >= CURRENT_TIMESTAMP - CAST(:days || ' days' AS INTERVAL) " +
            "GROUP BY m.date " +
            "ORDER BY COUNT(*) DESC " +
            "LIMIT 1",
            nativeQuery = true)
    List<Object[]> findTopDayByLevel(
            @Param("days") String days,
            @Param("level") String level
    );

    //概率最高的前十条
    @Query(value = "SELECT m.date, m.source, m.keywords, m.title, m.overall_rate,m.mission_id " +
            "FROM xlevon.missiondetail m " +
            "WHERE (CASE WHEN :level = '泄露' THEN m.is_mark " +
            "WHEN :level = '告警' THEN m.is_warning " +
            "ELSE 0 END) = 1 " +
            "AND m.date >= CURRENT_TIMESTAMP - CAST(:days || ' days' AS INTERVAL) " +
            "ORDER BY m.overall_rate DESC " +
            "LIMIT 10",
            nativeQuery = true)
    List<Object[]> findTop10ByOverallRate(
            @Param("days") String days,
            @Param("level") String level
    );


    // 查询平台在指定日期前的任务信息数
    @Query("select count(m.source) from MissionDetail m where m.isWarning = 1 and m.date is not null and m.date <= :date and m.source = :source")
    Long countMissionDetailBySourceBeforeDate(@Param("date") LocalDateTime date, @Param("source") String source);

    // 根据采集源查询任务详情 精确匹配
    List<MissionDetail> findByKeywords(String keywords);


    @Query(value = "SELECT * FROM xlevon.missiondetail WHERE (:isWarning IS NULL OR is_warning = :isWarning) AND " +
            "(:isMark IS NULL OR is_mark = :isMark) AND " +
            "(:missionType IS NULL OR mission_type = :missionType) AND " +
            "(:level IS NULL OR level = :level) AND " +
            "(CAST(:startDate AS TIMESTAMP) IS NULL OR (date >= CAST(:startDate AS TIMESTAMP) AND date < CAST(:endDate AS TIMESTAMP))) AND " +
            "(:userId IS NULL OR user_id = :userId) AND " +
            "(:missionId IS NULL OR mission_id LIKE CONCAT('%', :missionId, '%')) AND " +
            "(:keywords IS NULL OR keywords = :keywords) AND " +
            "(:source IS NULL OR source LIKE CONCAT('%', :source, '%')) ORDER BY id DESC LIMIT :limit OFFSET :offset", nativeQuery = true)
    List<MissionDetail> findMissionDetailsByKeywords(
            @Param("isWarning") Integer isWarning,
            @Param("isMark") Integer isMark,
            @Param("userId") Integer userId,
            @Param("missionId") String missionId,
            @Param("keywords") String keywords,
            @Param("source") String source,
            @Param("limit") Integer limit,
            @Param("offset") Integer offset,
            @Param("missionType") Integer missionType,
            @Param("level") String level,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query(value = "SELECT COUNT(*) FROM xlevon.missiondetail WHERE (:isWarning IS NULL OR is_warning = :isWarning) AND " +
            "(:isMark IS NULL OR is_mark = :isMark) AND " +
            "(:missionType IS NULL OR mission_type = :missionType) AND " +
            "(:level IS NULL OR level = :level) AND " +
            "(CAST(:startDate AS TIMESTAMP) IS NULL OR (date >= CAST(:startDate AS TIMESTAMP) AND date < CAST(:endDate AS TIMESTAMP))) AND " +
            "(:userId IS NULL OR user_id = :userId) AND " +
            "(:missionId IS NULL OR mission_id LIKE CONCAT('%', :missionId, '%')) AND " +
            "(:keywords IS NULL OR keywords = :keywords) AND " +
            "(:source IS NULL OR source LIKE CONCAT('%', :source, '%'))", nativeQuery = true)
    long countByKeywords(
            @Param("isWarning") Integer isWarning,
            @Param("isMark") Integer isMark,
            @Param("userId") Integer userId,
            @Param("missionId") String missionId,
            @Param("keywords") String keywords,
            @Param("source") String source,
            @Param("missionType") Integer missionType,
            @Param("level") String level,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
}
