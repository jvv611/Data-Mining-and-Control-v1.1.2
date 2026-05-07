package com.tutorial.boot_demo.controller;


import com.tutorial.boot_demo.Generator.PdfChartGenerator;
import com.tutorial.boot_demo.Generator.PdfGenerator;
import com.tutorial.boot_demo.service.MissionService;
import com.tutorial.boot_demo.service.StatisticsInfoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.thymeleaf.context.Context;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;

@Controller
public class ReportController {
    @Autowired
    private StatisticsInfoService statsService;

    @Autowired
    private PdfGenerator pdfGenerator;

    private final PdfChartGenerator pdfChartGenerator;

    public ReportController(PdfChartGenerator pdfChartGenerator) {
        this.pdfChartGenerator = pdfChartGenerator;
    }

    // 测试页面
    @GetMapping("/report-en")
    public String englishReportPage() {
        return "forward:/spa.html";
    }

    @PostMapping("/download-chart-report")
    public ResponseEntity<?> downloadChartReport(@Valid @RequestBody ReportRequest request) {
        try {

            // 生成PDF
            byte[] pdfBytes = pdfChartGenerator.generateReportWithCharts(
                    request.getDays(),
                    request.getLevel()
            );

            // 构建RFC 5987编码文件名
            String rawFilename = String.format("chart-report-%s-%s.pdf",
                    request.getDays(),
                    request.getLevel());

            String encodedFilename = URLEncoder.encode(rawFilename, StandardCharsets.UTF_8)
                    .replaceAll("\\+", "%20");

            String contentDisposition = String.format(
                    "attachment; filename=\"%s\"; filename*=UTF-8''%s",
                    "report.pdf", // 兜底英文名
                    encodedFilename
            );

            return ResponseEntity.ok()
                    .header("Content-Type", "application/pdf")
                    .header("Content-Disposition", contentDisposition)
                    .body(pdfBytes);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }


//    @PostMapping("/download-chart-report")
//    public ResponseEntity<?> downloadChartReport(@Valid @RequestBody ReportRequest request) {
//        try {
//            // 参数校验（可结合Validation注解）
//            if (!Set.of("7", "15", "30").contains(request.getDays())) {
//                throw new IllegalArgumentException("无效天数参数");
//            }
//
//            byte[] pdfBytes = pdfChartGenerator.generateReportWithCharts(
//                    request.getDays(),
//                    request.getLevel()
//            );
//
//            String filename = String.format("chart-report-%s-%s.pdf",
//                    request.getDays(),
//                    request.getLevel());
//
//            return ResponseEntity.ok()
//                    .header("Content-Type", "application/pdf")
//                    .header("Content-Disposition", "attachment; filename=" + filename)
//                    .body(pdfBytes);
//
//        } catch (IllegalArgumentException e) {
//            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
//    }

//    @PostMapping("/download-chart-report")
//    public ResponseEntity<byte[]> downloadChartReport() {
//        try {
//            byte[] pdfBytes = pdfChartGenerator.generateReportWithCharts();
//            return ResponseEntity.ok()
//                    .header("Content-Type", "application/pdf")
//                    .header("Content-Disposition", "attachment; filename=chart-report.pdf")
//                    .body(pdfBytes);
//        } catch (IOException e) {
//            return ResponseEntity.internalServerError().build();
//        }
//    }

    // PDF生成端点
//    @PostMapping("/download-en-report")
//    public ResponseEntity<byte[]> downloadEnglishReport() {
//        try {
//            int warnings = statsService.getStatisticsInfo().getWarningNumDay();
//            int collects = statsService.getStatisticsInfo().getCollectNumDay();
//
//            byte[] pdfBytes = pdfGenerator.generateEnglishReport(warnings, collects);
//
//            return ResponseEntity.ok()
//                    .header("Content-Type", "application/pdf")
//                    .header("Content-Disposition", "attachment; filename=daily-report-en.pdf")
//                    .body(pdfBytes);
//        } catch (IOException e) {
//            return ResponseEntity.internalServerError().build();
//        }
//    }

    @Data // Lombok注解
    static class ReportRequest {
        @NotBlank
        private String days;

        @NotBlank
        private String level;
    }

    static class ErrorResponse {
        private String message;

        public ErrorResponse(String message) {
            this.message = message;
        }
    }
}

