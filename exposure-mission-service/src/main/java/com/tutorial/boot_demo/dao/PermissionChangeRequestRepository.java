package com.tutorial.boot_demo.dao;

import com.tutorial.boot_demo.model.PermissionChangeRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;

import java.util.Date;
import java.util.List;

@Repository
public interface PermissionChangeRequestRepository extends JpaRepository<PermissionChangeRequest, Long> {

    // 查询所有状态为 "PENDING" 的权限变更请求
    List<PermissionChangeRequest> findByStatusOrderByRequestDateDesc(String status);

    @Query("SELECT p FROM PermissionChangeRequest p ORDER BY p.requestDate DESC LIMIT 5")
    List<PermissionChangeRequest> findRequestsByRequestdateTop5();

    @Query("SELECT p FROM PermissionChangeRequest p ORDER BY p.requestDate DESC")
    List<PermissionChangeRequest> findAllRequestsByRequestdate();

    // 根据用户ID和状态查询
    List<PermissionChangeRequest> findByUserIdAndStatus(Integer userId, String status);

//    @Query(value = "SELECT * FROM xlevon.permissionchangerequest " +
//            "WHERE (:requestDate IS NULL OR request_date = :requestDate::timestamp) " +
//            "ORDER BY request_date DESC " +
//            "LIMIT :limit OFFSET :offset", nativeQuery = true)
//    List<PermissionChangeRequest> findByRequestDate(
//            @Param("requestDate") Date requestDate,
//            @Param("limit") Integer limit,
//            @Param("offset") Integer offset
//    );
//
//    @Query(value = "SELECT COUNT(*) FROM xlevon.permissionchangerequest " +
//            "WHERE (:requestDate IS NULL OR request_date = :requestDate)", nativeQuery = true)
//    long countByRequestDate(
//            @Param("requestDate") Date requestDate
//    );

    @Query(value = "SELECT * FROM xlevon.permissionchangerequest ORDER BY request_date DESC LIMIT :limit OFFSET :offset", nativeQuery = true)
    List<PermissionChangeRequest> findAllWithPagination(
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query(value = "SELECT COUNT(*) FROM xlevon.permissionchangerequest", nativeQuery = true)
    long countAll();
    @Query(value = "SELECT * FROM xlevon.permissionchangerequest WHERE request_date BETWEEN :startDateTime AND :endDateTime ORDER BY request_date DESC LIMIT :limit OFFSET :offset", nativeQuery = true)
    List<PermissionChangeRequest> findByRequestDateBetween(
            @Param("startDateTime") Date startDateTime,
            @Param("endDateTime") Date endDateTime,
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query(value = "SELECT COUNT(*) FROM xlevon.permissionchangerequest WHERE request_date BETWEEN :startDateTime AND :endDateTime", nativeQuery = true)
    long countByRequestDateBetween(
            @Param("startDateTime") Date startDateTime,
            @Param("endDateTime") Date endDateTime);
}
