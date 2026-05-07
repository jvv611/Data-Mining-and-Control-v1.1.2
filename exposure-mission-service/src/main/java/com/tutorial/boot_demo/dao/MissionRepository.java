package com.tutorial.boot_demo.dao;

import com.tutorial.boot_demo.model.Mission;
import com.tutorial.boot_demo.model.MissionDetail;
import com.tutorial.boot_demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

public interface MissionRepository extends JpaRepository<Mission, Integer> {
    public Mission getMissionByMissionId(int missionId);
    public Mission findMissionByMissionId(Integer missionId);
    public List<Mission> findMissionsByIsTemplate(Integer templateFlag);
//    List<Mission> findByUserOrderByDateDesc(User user);

    //查询任务模版
//    @Query(value = "SELECT * FROM xlevon.mission WHERE is_template = :isTemplate AND (:userId IS NULL OR user_id = :userId) ORDER BY date DESC LIMIT :limit OFFSET :offset", nativeQuery = true)
//    List<Mission> findMissionsByIsTemplate(@Param("isTemplate") Integer isTemplate, @Param("userId") Integer userId, @Param("limit") Integer limit, @Param("offset") Integer offset);
//
//    @Query(value = "SELECT COUNT(*) FROM xlevon.mission WHERE is_template = :isTemplate AND (:userId IS NULL OR user_id = :userId)", nativeQuery = true)
//    long countByIsTemplate(@Param("isTemplate") Integer isTemplate, @Param("userId") Integer userId);

    @Query(value = "SELECT * FROM xlevon.mission WHERE is_sent = true ORDER BY date DESC LIMIT :limit OFFSET :offset", nativeQuery = true)
    List<Mission> findAllWithPagination(
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query(value = "SELECT COUNT(*) FROM xlevon.mission WHERE is_sent = true", nativeQuery = true)
    long countAll();
    @Query(value = "SELECT * FROM xlevon.mission WHERE (:userId IS NULL OR user_id = :userId)  AND is_sent = true AND date BETWEEN :startDateTime AND :endDateTime ORDER BY date DESC LIMIT :limit OFFSET :offset", nativeQuery = true)
    List<Mission> findByDateRange(
            @Param("userId") Integer userId,
            @Param("startDateTime") Date startDateTime,
            @Param("endDateTime") Date endDateTime,
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query(value = "SELECT COUNT(*) FROM xlevon.mission WHERE (:userId IS NULL OR user_id = :userId) AND is_sent = true AND date BETWEEN :startDateTime AND :endDateTime", nativeQuery = true)
    long countByDateRange(
            @Param("userId") Integer userId,
            @Param("startDateTime") Date startDateTime,
            @Param("endDateTime") Date endDateTime);
    @Query(value = "SELECT * FROM xlevon.mission WHERE is_template = :isTemplate " +
            "AND (:userId IS NULL OR user_id = :userId) " +
            "AND is_sent = true " +
            "AND (:keywords IS NULL OR keywords LIKE CONCAT('%', :keywords, '%')) " +
            "AND (:description IS NULL OR description LIKE CONCAT('%', :description, '%')) " +
            "AND (:name IS NULL OR name LIKE CONCAT('%', :name, '%')) " +
            "ORDER BY date DESC LIMIT :limit OFFSET :offset", nativeQuery = true)
    List<Mission> findMissionsByIsTemplate(@Param("isTemplate") Integer isTemplate,
                                           @Param("userId") Integer userId,
                                           @Param("keywords") String keywords,
                                           @Param("description") String description,
                                           @Param("name") String name,
                                           @Param("limit") Integer limit,
                                           @Param("offset") Integer offset);

    @Query(value = "SELECT COUNT(*) FROM xlevon.mission WHERE is_template = :isTemplate " +
            "AND (:userId IS NULL OR user_id = :userId) " +
            "AND is_sent = true " +
            "AND (:keywords IS NULL OR keywords LIKE CONCAT('%', :keywords, '%')) " +
            "AND (:description IS NULL OR description LIKE CONCAT('%', :description, '%')) " +
            "AND (:name IS NULL OR name LIKE CONCAT('%', :name, '%'))", nativeQuery = true)
    long countByIsTemplate(@Param("isTemplate") Integer isTemplate,
                           @Param("userId") Integer userId,
                           @Param("keywords") String keywords,
                           @Param("description") String description,
                           @Param("name") String name);

    //获取任务列表
//    @Query(value = "SELECT * FROM xlevon.mission WHERE (:userId IS NULL OR user_id = :userId) AND (:keywords IS NULL OR keywords LIKE CONCAT('%', :keywords, '%')) AND (:missionId IS NULL OR mission_id = :missionId) ORDER BY date DESC LIMIT :limit OFFSET :offset", nativeQuery = true)
//    List<Mission> findMissionsByParams(@Param("userId") Integer userId, @Param("keywords") String keywords, @Param("missionId") Integer missionId, @Param("limit") Integer limit, @Param("offset") Integer offset);

//    @Query(value = "SELECT COUNT(*) FROM xlevon.mission WHERE (:userId IS NULL OR user_id = :userId) AND (:keywords IS NULL OR keywords LIKE CONCAT('%', :keywords, '%')) AND (:missionId IS NULL OR mission_id = :missionId)", nativeQuery = true)
//    long countByParams(@Param("userId") Integer userId, @Param("keywords") String keywords, @Param("missionId") Integer missionId);


    @Query(value = "SELECT * FROM xlevon.mission WHERE is_sent = true ORDER BY date DESC LIMIT :limit OFFSET :offset", nativeQuery = true)
    Mission findLatest(@Param("limit") int limit,@Param("offset") int offset);
    @Query("SELECT m FROM Mission m WHERE m.user = :user AND m.isSent = true ORDER BY m.date DESC")
    List<Mission> findByUserAndIsSentFalseOrderByDateDesc(@Param("user") User user);
    @Query("SELECT m FROM Mission m WHERE m.isSent = true ORDER BY m.date DESC LIMIT 10")
    List<Mission> findAllByOrderByDateDescTop10();


    @Query("SELECT m FROM Mission m WHERE m.isSent = true ORDER BY m.date DESC")
    List<Mission> findAllByOrderByDateDesc();

//    List<Mission> findAllByOrderByDateDesc();
    @Query("SELECT m FROM Mission m WHERE m.isAttention = :flag AND m.isSent = true ORDER BY m.date DESC LIMIT 6")
    List<Mission> findMissionsByIsAttentionAndIsSentTrueByDateDesc(@Param("flag") Integer flag);
    public List<Mission> findTop8ByOrderByDateDesc();
    @Query("SELECT m FROM Mission m WHERE m.isSent = false AND to_char(m.date, 'YYYY-MM-DD') = :currentDate")
    List<Mission> findPendingMissions(@Param("currentDate") String currentDate);

    @Query("SELECT m FROM Mission m WHERE m.isSent = true AND m.restart = 0 AND to_char(m.date, 'YYYY-MM-DD') = :currentDate")
    List<Mission> findPendingMissionsAndIsSent(@Param("currentDate") String currentDate);

    @Query("SELECT m FROM Mission m WHERE m.isSent = true AND m.restart >= 1 AND m.restart <= 6 AND to_char(m.date, 'YYYY-MM-DD') = :currentDate")
    List<Mission> findPendingMissionsAndIsRestart(@Param("currentDate") String currentDate);

    @Query("SELECT m FROM Mission m WHERE m.isTemplate = :isTemplate AND m.user.userId = :userId")
    List<Mission> findMissionsByIsTemplateAndUserId(@Param("isTemplate") int isTemplate, @Param("userId") int userId);


    //驾驶舱
    @Query("SELECT count(*) from Mission WHERE date >= :date")
    Long countMissionsByDate(@Param("date") LocalDateTime date);
//    List<Mission> findByIsSentFalseAndDateBefore(LocalDateTime now);

    @Query("select m from Mission m where m.missionId < :missionId order by m.missionId desc LIMIT 1")
    Mission findMissionLessThanId(@Param("missionId")Integer missionId);


    // 最多告警的平台数量
    @Query("select m.keywords, count(m.id) as warningNum from MissionDetail m where m.isWarning=1 AND m.keywords is not null group by m.keywords order by warningNum desc limit 5")
    List<Object> countMissionByKeywords(@Param("pageSize") Integer limit);

    @Query("SELECT m FROM Mission m WHERE m.date >= :datetime")
    List<Mission> queryMissionsAfterDate(@Param("datetime") LocalDateTime dateTime);

    //驾驶舱研判数据
    @Query("SELECT md FROM MissionDetail md " +
            "LEFT JOIN Mission m " +
            "ON md.missionId = m.missionId " +
            "WHERE md.missionId < :missionId " +
            "AND md.title != '无标题' " +
            "ORDER BY md.date DESC LIMIT 1")
    MissionDetail findLatestMission(@Param("missionId") Integer missionId);


    List<Mission> findByIsSentTrueAndProgressLessThan(double v);

    //任务模糊查找
    @Query(value = "SELECT * FROM xlevon.mission WHERE (:userId IS NULL OR user_id = :userId) " +
            "AND (:keywords IS NULL OR keywords LIKE CONCAT('%', :keywords, '%')) " +
            "AND (:missionId IS NULL OR mission_id LIKE CONCAT('%', :missionId, '%')) " +
            "AND is_sent = true " +
            "AND (CAST(:startDate AS TIMESTAMP) IS NULL OR (date >= CAST(:startDate AS TIMESTAMP) AND date < CAST(:endDate AS TIMESTAMP))) " + // 按日期匹配
            "ORDER BY date DESC LIMIT :limit OFFSET :offset", nativeQuery = true)
    List<Mission> findMissionsByParams(@Param("userId") Integer userId,
                                       @Param("keywords") String keywords,
                                       @Param("missionId") String missionId,
                                       @Param("limit") Integer limit,
                                       @Param("offset") Integer offset,
                                       @Param("startDate") LocalDateTime startDate,
                                       @Param("endDate") LocalDateTime endDate);

    @Query(value = "SELECT COUNT(*) FROM xlevon.mission WHERE (:userId IS NULL OR user_id = :userId) " +
            "AND (:keywords IS NULL OR keywords LIKE CONCAT('%', :keywords, '%')) " +
            "AND (:missionId IS NULL OR mission_id LIKE CONCAT('%', :missionId, '%'))" +
            "AND is_sent = true " +
            "AND (CAST(:startDate AS TIMESTAMP) IS NULL OR (date >= CAST(:startDate AS TIMESTAMP) AND date < CAST(:endDate AS TIMESTAMP)))", nativeQuery = true)
    long countByParams(@Param("userId") Integer userId,
                       @Param("keywords") String keywords,
                       @Param("missionId") String missionId,
                       @Param("startDate") LocalDateTime startDate,
                       @Param("endDate") LocalDateTime endDate);

}
