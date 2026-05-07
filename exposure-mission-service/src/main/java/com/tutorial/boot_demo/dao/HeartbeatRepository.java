package com.tutorial.boot_demo.dao;

import com.tutorial.boot_demo.model.Heartbeat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface HeartbeatRepository extends JpaRepository<Heartbeat, Integer> {

    //新
    //根据设备类型查询
    @Query(value = "SELECT * FROM xlevon.heartbeats WHERE device_type = :deviceType LIMIT :limit OFFSET :offset", nativeQuery = true)
    List<Heartbeat> findByDeviceType(@Param("deviceType") String deviceType, @Param("limit") Integer limit, @Param("offset") Integer offset);

    @Query(value = "SELECT COUNT(*) FROM xlevon.heartbeats WHERE device_type = :deviceType", nativeQuery = true)
    long countByDeviceType(@Param("deviceType") String deviceType);

    //查询pc和mobile全部设备
    @Query(value = "SELECT * FROM xlevon.heartbeats WHERE device_type IN (:deviceType1, :deviceType2) LIMIT :limit OFFSET :offset", nativeQuery = true)
    List<Heartbeat> findByDeviceType(@Param("deviceType1") String deviceType1, @Param("deviceType2") String deviceType2, @Param("limit") Integer limit, @Param("offset") Integer offset);

    @Query(value = "SELECT COUNT(*) FROM xlevon.heartbeats WHERE device_type IN (:deviceType1, :deviceType2)", nativeQuery = true)
    long countByDeviceType(@Param("deviceType1") String deviceType1, @Param("deviceType2") String deviceType2);

    Optional<Heartbeat> findByDeviceId(String deviceId);
    List<Heartbeat> findByDeviceTypeAndDeviceStatus(String deviceType, String deviceStatus);
    void deleteById(Integer id);

    @Query(value = """
        SELECT CAST(MAX(CAST(SUBSTRING(device_id FROM 'Device([0-9]+)') AS INTEGER)) AS INTEGER)
        FROM xlevon.heartbeats
        WHERE device_id ~ '^Device[0-9]+$'
        """, nativeQuery = true)
    Optional<Integer> findMaxDeviceIdNumber();
}
