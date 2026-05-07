package com.tutorial.boot_demo.dao;
import com.tutorial.boot_demo.model.ScheduledTask;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ScheduledTaskRepository extends JpaRepository<ScheduledTask, Long> {
    List<ScheduledTask> findAll();
    ScheduledTask findByEmail(String email);

    ScheduledTask findByUserId(Integer userId);
    ScheduledTask findByUserId(Long userId);
}
