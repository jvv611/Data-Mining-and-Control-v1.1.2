package com.tutorial.boot_demo.controller;

import com.exposure.common.auth.RequireLogin;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tutorial.boot_demo.converter.PermissionConverter;
import com.tutorial.boot_demo.dao.CollectSourceRepository;
import com.tutorial.boot_demo.dto.MissionDTO;
import com.tutorial.boot_demo.dto.MissionDetailDTO;
import com.tutorial.boot_demo.dto.WarningCountDTO;
import com.tutorial.boot_demo.model.*;
import com.tutorial.boot_demo.service.MissionDetailService;
import com.tutorial.boot_demo.service.MissionService;
import com.tutorial.boot_demo.service.StatisticsInfoService;
import com.tutorial.boot_demo.service.UserService;
import com.tutorial.boot_demo.vo.LatestMissionVo;
import com.tutorial.boot_demo.vo.RealTimeMissionDetailVo;
import com.tutorial.boot_demo.vo.RealTimeMissionVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import org.springframework.security.core.GrantedAuthority;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Controller
public class DashboardController {

    @Autowired
    private StatisticsInfoService statisticsInfoService;
    @Autowired
    private MissionService missionService;
    @Autowired
    private MissionDetailService missionDetailService;
    @Autowired
    private CollectSourceRepository collectSourceRepository;

    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private final UserService userService;
    @Autowired
    private PermissionConverter permissionConverter;

    public DashboardController(UserService userService) {
        this.userService = userService;
    }


    //private final ObjectMapper objectMapper = new ObjectMapper();

    @GetMapping("/api/user/roles")
    @ResponseBody
    @RequireLogin
    public List<String> getUserRoles() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
    }

    @GetMapping("/index")
    public String showDashboard(Model model) {

        return "forward:/spa.html"; // 返回模板名称，对应 模板目录/missionCreate.html
    }

    @GetMapping("/home")
    public String showHomePage(Model model) {
        // 获取当前登录的用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.findByUsername(username);
        model.addAttribute("currentUser", user);
        return "forward:/spa.html";
    }

    @GetMapping("/warningNotice")
    public String warningNotice(Model model) {
        // 获取当前登录的用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.findByUsername(username);
        model.addAttribute("currentUser", user);
        return "forward:/spa.html";
    }

    @GetMapping(value = "/dashboard", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @ResponseBody
    public SseEmitter getDashboardData() {
        SseEmitter emitter = new SseEmitter(120000L); // 设置超时时间为 60 秒

        ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
        executor.scheduleAtFixedRate(() -> {
            try {
                // 查询前八条任务显示任务进度表
                List<Mission> missions = statisticsInfoService.getMissionsTop10();
                List<MissionDTO> missionDTOs = missions.stream()
                        .map(MissionDTO::fromWithout)
                        .collect(Collectors.toList());
                List<CollectSource> collectSources = statisticsInfoService.getAllCollectSources();
                List<Mission> attentionMissions = statisticsInfoService.getMissionsByAttention();
                List<MissionDTO> attentionMissionDTOs = attentionMissions.stream()
                        .map(MissionDTO::fromWithout)
                        .collect(Collectors.toList());
                StatisticsInfo statisticsInfo = statisticsInfoService.getStatisticsInfo();

                // Create a map to hold the data
                HashMap<String, Object> data = new HashMap<>();
                data.put("statisticsInfo", statisticsInfo);
                data.put("missions", missionDTOs);
                data.put("attentionMissions", attentionMissionDTOs);
                data.put("collectSources", collectSources);

                //预警发布源
                List<CollectSource> warningSources = statisticsInfoService.getTop6CollectSourcesByWarningNum();
                data.put("warningSources", warningSources);

                //预警数量变化
                List<WarningCountDTO> warningCountDTOs = statisticsInfoService.getWarningCountsForLastSevenDays();
                data.put("warningCountDTOs", warningCountDTOs);
                //结果详情数据相似度大于80的显示
                List<MissionDetail> details = statisticsInfoService.searchTop20Detail();
                List<MissionDetailDTO> detailDTOs = details.stream()
                        .map(MissionDetailDTO::from)
                        .collect(Collectors.toList());
                data.put("missionDetails", detailDTOs);


                // Convert the data to JSON
                String jsonData = objectMapper.writeValueAsString(data);
                // Send the data to the client
                emitter.send(SseEmitter.event().data(jsonData));
                System.out.println("Data sent successfully");
            } catch (IOException e) {
                e.printStackTrace();
                System.out.println("Error sending data: " + e.getMessage());
                // 尝试重新连接
                try {
                    emitter.send(SseEmitter.event().data("Error: " + e.getMessage()));
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("Error processing data: " + e.getMessage());
            }
        }, 0, 20, TimeUnit.SECONDS); // Send data every 20 seconds

        emitter.onCompletion(() -> {
            executor.shutdown();
            System.out.println("SseEmitter completed");
        });

        emitter.onTimeout(() -> {
            executor.shutdown();
            System.out.println("SseEmitter timed out");
        });

        emitter.onError(e -> {
            System.out.println("SseEmitter error: " + e.getMessage());
            executor.shutdown();
        });

        return emitter;
    }

    @GetMapping(value = "/homeData", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @ResponseBody
    public SseEmitter getHomeData() {
        SseEmitter emitter = new SseEmitter(120000L); // 设置超时时间为 60 秒

        ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
        // 获取当前登录的用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.findByUsername(username);
        Integer warningPer = user.getWarningPer();
        String userType = user.getUserType();
        Integer userId = Math.toIntExact(user.getUserId());
        executor.scheduleAtFixedRate(() -> {
            try {
                // 查询最新任务
                List<Mission> missions = statisticsInfoService.getMissionsTop10();
                List<MissionDTO> missionDTOs = missions.stream()
                        .map(MissionDTO::fromWithout)
                        .collect(Collectors.toList());


                // Create a map to hold the data
                HashMap<String, Object> data = new HashMap<>();
                data.put("missions", missionDTOs);
                //查询权限修改日志
                data.put("permission", permissionConverter.convertPermissionDTOTop5());
                //告警展示数据
                if (userType.equalsIgnoreCase("ADMIN") || warningPer == 1) {
                    List<MissionDetail> details = statisticsInfoService.searchTop20Detail();
                    List<MissionDetailDTO> detailDTOs = details.stream()
                            .map(MissionDetailDTO::from)
                            .collect(Collectors.toList());
                    data.put("missionDetails", detailDTOs);
                } else {
                    List<MissionDetail> details = statisticsInfoService.searchTop20DetailByUserId(userId);
                    List<MissionDetailDTO> detailDTOs = details.stream()
                            .map(MissionDetailDTO::from)
                            .collect(Collectors.toList());
                    data.put("missionDetails", detailDTOs);
                }


                // Convert the data to JSON
                String jsonData = objectMapper.writeValueAsString(data);
                // Send the data to the client
                emitter.send(SseEmitter.event().data(jsonData));
                System.out.println("Data sent successfully");
            } catch (IOException e) {
                e.printStackTrace();
                System.out.println("Error sending data: " + e.getMessage());
                // 尝试重新连接
                try {
                    emitter.send(SseEmitter.event().data("Error: " + e.getMessage()));
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("Error processing data: " + e.getMessage());
            }
        }, 0, 20, TimeUnit.SECONDS); // Send data every 20 seconds

        emitter.onCompletion(() -> {
            executor.shutdown();
            System.out.println("SseEmitter completed");
        });

        emitter.onTimeout(() -> {
            executor.shutdown();
            System.out.println("SseEmitter timed out");
        });

        emitter.onError(e -> {
            System.out.println("SseEmitter error: " + e.getMessage());
            executor.shutdown();
        });

        return emitter;
    }


    @ResponseBody
    @PostMapping("/dashboard/system-info")
    public ResponseEntity<Map<String, Object>> getSystemTotalInfo() {
        return statisticsInfoService.getSystemInfo();
    }

    @ResponseBody
    @PostMapping("/dashboard/day-info")
    public ResponseEntity<Map<String, Object>> getCurrentDayInfo() {
        return statisticsInfoService.getCurrentDayInfo();
    }

    @ResponseBody
    @GetMapping("/statistics/warning_weeks")
    public ResponseEntity<ArrayList[]> getWeeksWarningNum() {
        return statisticsInfoService.getWeeksWarningNum();
    }

    /**
     * 获取信息源热度topN
     *
     * @param topN
     * @return
     * @throws InterruptedException
     */
    @ResponseBody
    @PostMapping("/statistics/top_sources")
    public ResponseEntity getSourcesEverydayCount(
            @RequestParam(value = "topN", defaultValue = "5") Integer topN) throws InterruptedException {
        return statisticsInfoService.getEverydaySourcesCount(topN);
    }

    /**
     * 驾驶舱任务详情 获取最新任务数据, 无新数据按时间顺序轮播
     *
     * @return
     */
    @ResponseBody
    @PostMapping("/mission/realtime")
    public ResponseEntity<RealTimeMissionVo> getMissions(@RequestParam(value = "missionId", defaultValue = "0xfffffff") Integer missionId) {
        return missionService.getRealtimeMission(missionId);
    }

    /**
     * 最新研判任务
     *
     * @return
     */
    @ResponseBody
    @PostMapping("/mission/latest")
    public ResponseEntity<LatestMissionVo> getLatestMission(@RequestParam(value = "id", defaultValue = "0xfffffff") Integer id) {
        return missionService.getLatestMission(id);
    }

    /**
     * 预警信息Top5
     *
     * @param limit
     * @return
     */
    @ResponseBody
    @PostMapping("/mission/mostWarning")
    public ResponseEntity<List<Mission>> getTopNMissionsByWarning(
            @RequestParam(value = "limit", defaultValue = "5") Integer limit) {
        return missionService.getTopMissionsByWarningNum(limit);
    }

    /**
     * 实时预警信息 展示最新5条消息
     *
     * @return
     */
    @ResponseBody
    @PostMapping("/api/missiondetail/realtime")
    public ResponseEntity<List<RealTimeMissionDetailVo>> getRealtimeMissionDetail(
            @RequestParam(value = "limit", defaultValue = "5") Integer limit) {
        return missionDetailService.getRealtimeMissionDetails(limit);
    }

    /**
     * @param page
     * @return
     */
    @PostMapping("/api/total")
    @ResponseBody
    public ResponseEntity<List<CollectSource>> getCollectSourcePage(
            @RequestParam(value = "page", defaultValue = "-1") Integer page) {
        List<CollectSource> list = collectSourceRepository.findAll();
        if (page < 0) {
            return ResponseEntity.ok(list);
        }
        List<CollectSource> result = new ArrayList<>();
        for (int i = 0; i < page; i++) {
            int randomIdx = (int) (Math.random() * list.size());
            result.add(list.get(randomIdx));
            list.remove(randomIdx);
        }
        return ResponseEntity.ok(result);
    }
}

//    /**
//     * 预警
//     * @return
//     */
//    @ResponseBody
//    @GetMapping("/api/warningTopN")
//    public ResponseEntity<List<CollectSource>> getTopNSources() {
//        return ResponseEntity.ok(collectSourceRepository.findTop6ByOrderByWarningNumDesc());
//    }

