package com.tutorial.boot_demo.service;

import com.tutorial.boot_demo.model.ReportGenerationException;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@Slf4j
public class ReportService {

    @Autowired
    private StatisticsInfoService statisticsInfoService;

    @Value("${report.temp.dir:./reports}")
    private String reportTempDir;

    @PostConstruct
    public void init() throws IOException {
        // 确保报表目录存在
        Path path = Paths.get(reportTempDir);
        if (!Files.exists(path)) {
            Files.createDirectories(path);
        }
    }




    // 其他图表方法类似...
}
