package com.tutorial.boot_demo.dao;

import com.tutorial.boot_demo.model.CollectSource;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CollectSourceRepository extends JpaRepository<CollectSource, Integer> {
    public List<CollectSource> findCollectSourcesByType(Integer type);

    public List<CollectSource> findCollectSourcesBySourceName(String sourceName);
    @Query("SELECT m FROM CollectSource m ORDER BY m.warningNum DESC LIMIT 6")
    List<CollectSource> findTop6ByOrderByWarningNumDesc();

    List<CollectSource> findCollectSourcesBySourceNameAndType(String sourceName, Integer type);


}
