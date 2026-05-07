package com.tutorial.boot_demo.dao;

import com.tutorial.boot_demo.model.Mission;
import com.tutorial.boot_demo.model.Template;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TemplateRepository extends JpaRepository<Template, Integer> {

    Template findTemplateByMissionId(Integer missionId);
    @Query(value = "SELECT * FROM xlevon.template WHERE is_template = :isTemplate " +
            "AND (:userId IS NULL OR user_id = :userId) " +
            "AND (:keywords IS NULL OR keywords LIKE CONCAT('%', :keywords, '%')) " +
            "AND (:description IS NULL OR description LIKE CONCAT('%', :description, '%')) " +
            "AND (:name IS NULL OR name LIKE CONCAT('%', :name, '%')) " +
            "ORDER BY date DESC LIMIT :limit OFFSET :offset", nativeQuery = true)
    List<Template> findMissionsByIsTemplate(@Param("isTemplate") Integer isTemplate,
                                           @Param("userId") Integer userId,
                                           @Param("keywords") String keywords,
                                           @Param("description") String description,
                                           @Param("name") String name,
                                           @Param("limit") Integer limit,
                                           @Param("offset") Integer offset);

    @Query(value = "SELECT COUNT(*) FROM xlevon.template WHERE is_template = :isTemplate " +
            "AND (:userId IS NULL OR user_id = :userId) " +
            "AND (:keywords IS NULL OR keywords LIKE CONCAT('%', :keywords, '%')) " +
            "AND (:description IS NULL OR description LIKE CONCAT('%', :description, '%')) " +
            "AND (:name IS NULL OR name LIKE CONCAT('%', :name, '%'))", nativeQuery = true)
    long countByIsTemplate(@Param("isTemplate") Integer isTemplate,
                           @Param("userId") Integer userId,
                           @Param("keywords") String keywords,
                           @Param("description") String description,
                           @Param("name") String name);

}
