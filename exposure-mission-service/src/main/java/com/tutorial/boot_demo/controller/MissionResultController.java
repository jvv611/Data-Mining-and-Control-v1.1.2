package com.tutorial.boot_demo.controller;

import com.tutorial.boot_demo.dto.MissionDTO;
import com.tutorial.boot_demo.dto.MissionDetailDTO;
import com.tutorial.boot_demo.dto.MissionProgressDTO;
import com.tutorial.boot_demo.model.Mission;
import com.tutorial.boot_demo.model.MissionDetail;
import com.tutorial.boot_demo.model.MissionProgress;
import com.tutorial.boot_demo.model.User;
import com.tutorial.boot_demo.service.MissionDetailService;
import com.tutorial.boot_demo.service.MissionResultService;
import com.tutorial.boot_demo.service.MissionService;
import com.tutorial.boot_demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Controller
public class MissionResultController {

    @Autowired
    private MissionResultService missionResultService;

    @Autowired
    private UserService userService;

    @Autowired
    private MissionDetailService missionDetailService;

    @GetMapping("/missionProgressJson/{missionId}")
    @ResponseBody
    public List<MissionProgressDTO> showMissionProgresses(@PathVariable Integer missionId) {
        List<MissionProgress> missionProgresses=missionResultService.searchMissionProgressByMissionId(missionId);
        List<MissionProgressDTO> missionProgressesDTO=missionProgresses.stream()
                .map(MissionProgressDTO::from)
                .collect(Collectors.toList());
        return missionProgressesDTO;
    }
    @GetMapping("/missionJson/{missionId}")
    @ResponseBody
    public MissionDTO showMissionDetail(@PathVariable Integer missionId) {
        Mission mission=missionResultService.searchMissionByMissionId(missionId);
        MissionDTO missionDTO = MissionDTO.from(mission);
        return missionDTO;
    }
    @GetMapping("/missionProgresses/{missionId}")
    public String showDetail(Model model, @PathVariable Integer missionId) {
        List<MissionProgress> missionProgresses=missionResultService.searchMissionProgressByMissionId(missionId);
        model.addAttribute("missionProgresses", missionProgresses);
        // 获取当前登录的用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.findByUsername(username);
        model.addAttribute("currentUser", user);
        return "forward:/spa.html"; // 返回模板名称，对应 模板目录/missionCreate.html
    }


    @GetMapping("/warningDetailJson")
    @ResponseBody
    public ResponseEntity<Page<MissionDetailDTO>> showWarningDetail(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer isMark, //告警标识字段
            @RequestParam(required = false) String missionId, //按任务id查询
            @RequestParam(required = false) String keywords, //按关键词查询
            @RequestParam(required = false) String source,//按采集源查询
            @RequestParam(required = false) Integer type,//按任务类型查询
            @RequestParam(required = false) String warningLevel,
            @RequestParam(required = false) String title,//按告警等级查询
            @RequestParam(required = false) Integer isAttention,//按告警等级查询
            @RequestParam(required = false) String date) {//按时间查询

        System.out.println("页码： " + page+" "+size+"标记:"+isMark+"任务id:"+missionId+"关键词:"+keywords+"采集源:"+source);
        // 获取当前登录的用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.findByUsername(username);
        Integer userId = Math.toIntExact(user.getUserId());
        String userType = user.getUserType();

        //转换轻度告警等级
        if(warningLevel != null && warningLevel.equals("轻")){
            warningLevel = "低";
        }

        //转换日期
        // 定义日期格式
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        // 将字符串转换为 LocalDate 对象
        LocalDateTime startDate = null;
        LocalDateTime endDate = null;
        if (date != null && !date.isEmpty()) {
            // 解析为 LocalDate
            LocalDate queryDate = LocalDate.parse(date, formatter);
            startDate = queryDate.atStartOfDay();
            endDate = startDate.plusDays(1);
        }

        Pageable pageable = PageRequest.of(page-1, size);
        // 如果 isMark 等于 3，则将其设为 null，否则保持原值
        isMark = (isMark != null && isMark == 3) ? null : isMark;

        //若isAttention为2，则将其设为null
        isAttention = (isAttention != null && isAttention == 2) ? null : isAttention;

        Page<MissionDetail> missionDetails;
        if (Objects.equals(userType, "ADMIN") || user.getWarningPer() == 1) {
            missionDetails = missionDetailService.findWarningDetail(1, isMark, null, missionId, keywords, source, pageable,type,warningLevel,title,isAttention,startDate,endDate);
        } else {
            missionDetails = missionDetailService.findWarningDetail(1, isMark, userId, missionId, keywords, source, pageable,type,warningLevel,title,isAttention,startDate,endDate);
        }

//        Page<MissionDetailDTO> missionDetailDTOs = missionDetails.map(MissionDetailDTO::from);
//        return ResponseEntity.ok(missionDetailDTOs);

        // 处理特殊逻辑：source == "微信公众号" && missionType == 1 && date 与当前时间 >= 1天
        missionDetails = processMissionDetails(missionDetails);

        Page<MissionDetailDTO> missionDetailDTOs = missionDetails.map(MissionDetailDTO::from);
        return ResponseEntity.ok(missionDetailDTOs);
    }


    @GetMapping("/missionInfo/{missionId}")
    public String showMissionInfo(Model model, @PathVariable Integer missionId) {
        MissionDTO missionDTO = missionResultService.findMissionByMissionId(missionId);
        model.addAttribute("mission", missionDTO);
        // 获取当前登录的用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.findByUsername(username);
        model.addAttribute("currentUser", user);
        return "forward:/spa.html"; // 返回模板名称，对应 模板目录/missionCreate.html
    }

    @GetMapping("/warningDetails")
    public String showWarningDetail(Model model) {
        // 获取当前登录的用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.findByUsername(username);
        model.addAttribute("currentUser", user);
        return "forward:/spa.html"; // 返回模板名称，对应 模板目录/missionCreate.html
    }

    @PostMapping("/mark-leak")
    public ResponseEntity<String> markLeak(@RequestBody Map<String, Integer> request) {
        try {
            Integer missionDetailId = request.get("missionDetailId");
            if (missionDetailId == null) {
                return ResponseEntity.badRequest().body("missionDetailId 不能为空");
            }

            // 处理忽略的逻辑
            boolean success = missionDetailService.updateIsMarkToOne(missionDetailId);
            if (!success) {
                return ResponseEntity.status(500).body("更新操作失败:" + missionDetailId);
            }
            return ResponseEntity.ok("操作成功");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("操作失败: " + e.getMessage());
        }
    }
    @PostMapping("/ignore")
    public ResponseEntity<String> ignore(@RequestBody Map<String, Integer> request) {
        try {
            Integer missionDetailId = request.get("missionDetailId");
            if (missionDetailId == null) {
                return ResponseEntity.badRequest().body("missionDetailId 不能为空");
            }

            // 处理忽略的逻辑
            boolean success = missionDetailService.updateIsMarkToZero(missionDetailId);
            if (!success) {
                return ResponseEntity.status(500).body("更新操作失败:" + missionDetailId);
            }
            return ResponseEntity.ok("操作成功");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("操作失败: " + e.getMessage());
        }
    }

    // 按采集源查询任务详情 精确匹配
//    @GetMapping("/missionDetailsBySource")
//    @ResponseBody
//    public ResponseEntity<List<MissionDetailDTO>> getMissionDetailsBySource(
//            @RequestParam String keywords) {
//
//        if (keywords == null || keywords.isEmpty()) {
//            return ResponseEntity.badRequest().build();
//        }
//
//        List<MissionDetail> missionDetails = missionDetailService.findBykeywords(keywords);
//
//        List<MissionDetailDTO> dtos = missionDetails.stream()
//                .map(MissionDetailDTO::from)
//                .collect(Collectors.toList());
//
//        return ResponseEntity.ok(dtos);
//    }

    @GetMapping("/missionDetailsBySource")
    @ResponseBody
    public ResponseEntity<Page<MissionDetailDTO>> getMissionDetailsBySource(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer isMark, //告警标识字段
            @RequestParam(required = false) String missionId, //按任务id查询
            @RequestParam(required = false) String keywords, //按关键词查询
            @RequestParam(required = false) String source,//按采集源查询
            @RequestParam(required = false) Integer type,//按任务类型查询
            @RequestParam(required = false) String warningLevel,//按告警等级查询
            @RequestParam(required = false) String date) {//按时间查询

        System.out.println("页码： " + page+" "+size+"标记:"+isMark+"任务id:"+missionId+"关键词:"+keywords+"采集源:"+source);
        // 获取当前登录的用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.findByUsername(username);
        Integer userId = Math.toIntExact(user.getUserId());
        String userType = user.getUserType();

        //转换轻度告警等级
        if(warningLevel != null && warningLevel.equals("轻")){
            warningLevel = "低";
        }

        //转换日期
        // 定义日期格式
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        // 将字符串转换为 LocalDate 对象
        LocalDateTime startDate = null;
        LocalDateTime endDate = null;
        if (date != null && !date.isEmpty()) {
            // 解析为 LocalDate
            LocalDate queryDate = LocalDate.parse(date, formatter);
            startDate = queryDate.atStartOfDay();
            endDate = startDate.plusDays(1);
        }

        Pageable pageable = PageRequest.of(page-1, size);
        // 如果 isMark 等于 3，则将其设为 null，否则保持原值
        isMark = (isMark != null && isMark == 3) ? null : isMark;

        Page<MissionDetail> missionDetails;
        if (Objects.equals(userType, "ADMIN") || user.getWarningPer() == 1) {
            missionDetails = missionDetailService.findWarningDetailByKeywords(1, isMark, null, missionId, keywords, source, pageable,type,warningLevel,startDate,endDate);
        } else {
            missionDetails = missionDetailService.findWarningDetailByKeywords(1, isMark, userId, missionId, keywords, source, pageable,type,warningLevel,startDate,endDate);
        }

//        Page<MissionDetailDTO> missionDetailDTOs = missionDetails.map(MissionDetailDTO::from);
//        return ResponseEntity.ok(missionDetailDTOs);
        // 处理特殊逻辑：source == "微信公众号" && missionType == 1 && date 与当前时间 >= 1天
        missionDetails = processMissionDetails(missionDetails);

        Page<MissionDetailDTO> missionDetailDTOs = missionDetails.map(MissionDetailDTO::from);
        return ResponseEntity.ok(missionDetailDTOs);
    }

    private Page<MissionDetail> processMissionDetails(Page<MissionDetail> missionDetails) {
        LocalDateTime now = LocalDateTime.now();
        return missionDetails.map(missionDetail -> {
            if ("微信公众号".equals(missionDetail.getSource())
                    && missionDetail.getMissionType() != null
                    && missionDetail.getMissionType() == 1) {

                LocalDateTime date = missionDetail.getDate();
                if (date != null && Duration.between(date, now).toHours() >= 12) {
                    String newLink = constructLinkFromResultRoute(missionDetail.getResultRoute());
                    if (newLink != null) {
                        missionDetail.setLink(newLink);
                    }
                }
            }
            return missionDetail;
        });
    }

    private String constructLinkFromResultRoute(String resultRoute) {
        if (resultRoute == null || resultRoute.isEmpty()) {
            return null;
        }

        String[] paths = resultRoute.split(",");
        if (paths.length == 0) {
            return null;
        }

        String firstPath = paths[0].trim();
        if (firstPath.isEmpty()) {
            return null;
        }

        String[] parts = firstPath.split("/");
        if (parts.length < 2) {
            return parts.length == 1 ? parts[0] + "/data.txt" : null;
        }

        return parts[0] + "/" + parts[1] + "/data.txt";
    }



}



