package com.tutorial.boot_demo.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import com.tutorial.boot_demo.model.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {

    @Query(value = "SELECT * FROM xlevon.users WHERE user_type = :userType " +
            "AND (:userName IS NULL OR user_name LIKE CONCAT('%', :userName, '%')) " +
            "AND (:realName IS NULL OR real_name LIKE CONCAT('%', :realName, '%')) " +
            "AND (:email IS NULL OR email LIKE CONCAT('%', :email, '%')) " +
            "LIMIT :limit OFFSET :offset", nativeQuery = true)
    List<User> findByUserType(@Param("userType") String userType,
                              @Param("limit") Integer limit,
                              @Param("offset") Integer offset,
                              @Param("userName") String userName,
                              @Param("realName") String realName,
                              @Param("email") String email);

    @Query(value = "SELECT COUNT(*) FROM xlevon.users WHERE user_type = :userType " +
            "AND (:userName IS NULL OR user_name LIKE CONCAT('%', :userName, '%')) " +
            "AND (:realName IS NULL OR real_name LIKE CONCAT('%', :realName, '%')) " +
            "AND (:email IS NULL OR email LIKE CONCAT('%', :email, '%'))", nativeQuery = true)
    long countByUserType(@Param("userType") String userType,
                         @Param("userName") String userName,
                         @Param("realName") String realName,
                         @Param("email") String email);
    Optional<User> findByUserName(String userName);


    User findByUserNameAndEmailAndRealName(String username, String email, String realName);


    @Query("SELECT u.userName FROM User u WHERE u.userId = :userId")
    String findUserNameByUserId(@Param("userId") Integer userId);

    List<User> findByUserType(String userType);

    User findByUserTypeAndUserName(String userType, String username);
}
