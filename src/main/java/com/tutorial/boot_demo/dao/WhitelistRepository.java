package com.tutorial.boot_demo.dao;

import com.tutorial.boot_demo.model.Whitelist;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WhitelistRepository extends JpaRepository<Whitelist, Integer> {
    @Query(value = "SELECT * FROM xlevon.whitelist LIMIT :limit OFFSET :offset", nativeQuery = true)
    List<Whitelist> findAllWhitelists(@Param("limit") Integer limit, @Param("offset") Integer offset);

    @Query(value = "SELECT COUNT(*) FROM xlevon.whitelist", nativeQuery = true)
    long countAllWhitelists();

}
