package com.tutorial.boot_demo.controller;

import com.tutorial.boot_demo.dao.MissionRepository;
import com.tutorial.boot_demo.dto.MissionDTO;
import com.tutorial.boot_demo.dto.TemplateDTO;
import com.tutorial.boot_demo.model.Mission;
import com.tutorial.boot_demo.model.Template;
import com.tutorial.boot_demo.model.User;
import com.tutorial.boot_demo.service.MissionService;
import com.tutorial.boot_demo.service.MissionTemplateService;
import com.tutorial.boot_demo.service.TemplateService;
import com.tutorial.boot_demo.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
public class MissionTemplateController {
    private static final Logger logger = LoggerFactory.getLogger(MissionController.class);

    @Autowired
    private MissionTemplateService missionTemplateService;
    @Autowired
    private TemplateService templateService;
    @Autowired
    private UserService userService;

//    @GetMapping("/manageTemplate")
//    public String showMissionTemplateList(Model model) {
//        // 获取当前登录的用户
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        String username = authentication.getName();
//        User user = userService.findByUsername(username);
//        model.addAttribute("currentUser", user);
//        //判断用户权限
//        if(user.getTemplatePer() == 0){//未授权用户
//            List<Mission> missions=missionTemplateService.searchMissionTemplateByUserId(user.getUserId());
//            List<MissionDTO> missionDTOS= missions.stream()
//                    .map(MissionDTO::fromWithout)
//                    .toList();
//            model.addAttribute("missions", missionDTOS);
//        }
//
//        if(user.getTemplatePer() == 1){//已授权用户
//            List<Mission> missions=missionTemplateService.searchMissionTemplate();
//            List<MissionDTO> missionDTOS= missions.stream()
//                    .map(MissionDTO::fromWithout)
//                    .toList();
//            model.addAttribute("missions", missionDTOS);
//        }
//
//        return "templateManage"; // 返回模板名称，对应 模板目录
//    }

//    @GetMapping("/missionTemplateList")
//    @ResponseBody
//    public ResponseEntity<Page<MissionDTO>> showMissionTemplateList(
//            @RequestParam(defaultValue = "1") int page,
//            @RequestParam(defaultValue = "10") int size) {
//
//        // 获取当前登录的用户
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        String username = authentication.getName();
//        User user = userService.findByUsername(username);
//
//        Pageable pageable = PageRequest.of(page-1, size);
//
//        Page<Mission> missions;
//        if (user.getTemplatePer() == 0) { // 未授权用户
//            missions = missionTemplateService.searchMissionTemplate(Math.toIntExact(user.getUserId()), pageable);
//        } else if (user.getTemplatePer() == 1) { // 已授权用户
//            missions = missionTemplateService.searchMissionTemplate(null, pageable);
//        } else {
//            return ResponseEntity.status(HttpStatus.FORBIDDEN).build(); // 返回403 Forbidden
//        }
//
//        Page<MissionDTO> missionDTOS = missions.map(MissionDTO::fromWithout);
//        return ResponseEntity.ok(missionDTOS);
//    }

    @PostMapping("/missionTemplateList")
    @ResponseBody
    public ResponseEntity<Page<TemplateDTO>> showMissionTemplateList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keywords,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String name) {

        System.out.println("页码： " + page+" "+size+"关键词:"+keywords+"模版名:"+name+"描述:"+description);

        // 获取当前登录的用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.findByUsername(username);

        Pageable pageable = PageRequest.of(page - 1, size);

        Page<Template> missions;
        if (user.getTemplatePer() == 0) { // 未授权用户
            missions = templateService.searchMissionTemplate(Math.toIntExact(user.getUserId()), keywords, description, name, pageable);
        } else if (user.getTemplatePer() == 1) { // 已授权用户
            missions = templateService.searchMissionTemplate(null, keywords, description, name, pageable);
        } else {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build(); // 返回403 Forbidden
        }

        Page<TemplateDTO> missionDTOS = missions.map(TemplateDTO::fromWithout);
        return ResponseEntity.ok(missionDTOS);
    }

    @PostMapping("/userMissionTemplate")
    @ResponseBody
    public ResponseEntity<TemplateDTO> userMissionTemplate(@RequestBody Map<String, Integer> request) {
        Integer missionId = request.get("missionId");

        Template template=templateService.getTemplate(missionId);

       TemplateDTO missionDTOS = TemplateDTO.fromWithout(template);
        return ResponseEntity.ok(missionDTOS);
    }

    @DeleteMapping ("/deleteTemplate")
    @ResponseBody
    public ResponseEntity<String> deleteMissionTemplate(@RequestBody Map<String, Integer> request) {
        Integer missionId = request.get("missionId");
        logger.info("Deleting mission with ID: {}", missionId);

        try {
            // 调用服务方法删除任务
            boolean isDeleted = templateService.deleteMissionById(missionId);

            if (isDeleted) {
                logger.info("Template with ID {} deleted successfully", missionId);
                // 如果删除成功，返回204 No Content
                return ResponseEntity.ok("操作成功");
            } else {
                logger.warn("Template with ID {} not found", missionId);
                // 如果任务不存在，返回404 Not Found
                return ResponseEntity.status(500).body("操作失败: 未找到任务");
            }
        } catch (Exception e) {
            logger.error("Error deleting Template with ID: {}", missionId, e);
            // 如果发生异常，返回500 Internal Server Error
            return ResponseEntity.status(500).body("出现异常 ");
        }
    }
}

