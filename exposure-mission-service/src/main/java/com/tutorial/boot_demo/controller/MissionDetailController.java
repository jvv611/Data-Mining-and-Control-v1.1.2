package com.tutorial.boot_demo.controller;

import com.tutorial.boot_demo.model.ZipUtil;
import com.tutorial.boot_demo.service.MissionDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.io.*;
import java.util.Map;

@Controller
@RequestMapping("/api/missiondetail")
public class MissionDetailController {

    @Autowired
    private MissionDetailService missionDetailService;

    @GetMapping("/download")
    public String showDownloadPage() {
        return "forward:/spa.html"; // 返回 download.html 页面
    }

    @PostMapping("/downloadResultRoute")
    public ResponseEntity<?> downloadResultRoute(@RequestBody Map<String, String> request) {
     // 从请求体中获取ID
     String id = request.get("id");

        // 获取拼接后的完整路径
     String fullPathResultRoute = missionDetailService.getFullPathResultRouteById(Integer.parseInt(id));
     System.out.println("fullPathResultRoute = " + fullPathResultRoute);

     // 检查文件是否存在
     File sourceFile = new File(fullPathResultRoute);
     if (!sourceFile.exists() || !sourceFile.isDirectory()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("没有可下载文件！");
        }

     // 设置压缩文件的路径
     String zipFilePath = fullPathResultRoute + ".zip";

        try {
           // 调用工具方法压缩文件
         File zipFile = ZipUtil.createZip(fullPathResultRoute, zipFilePath);

            // 检查文件是否存在
                if (!zipFile.exists()) {
                 return ResponseEntity.status(HttpStatus.NOT_FOUND).body("压缩文件不存在！");
            }

            // 检查文件是否可读
            if (!zipFile.canRead()) {
             return ResponseEntity.status(HttpStatus.FORBIDDEN).body("压缩文件不可读！");
           }

          // 将压缩文件作为响应返回
         InputStreamResource resource = new InputStreamResource(new FileInputStream(zipFile));
          return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + zipFile.getName())
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                  .contentLength(zipFile.length())
                   .body(resource);
       } catch (IOException e) {
          e.printStackTrace(); // 打印详细的错误信息
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("压缩文件时发生错误！");
      }
     }
}

