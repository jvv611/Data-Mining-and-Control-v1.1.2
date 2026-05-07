package com.tutorial.boot_demo.controller;

import com.tutorial.boot_demo.dao.MissionRepository;
import com.tutorial.boot_demo.dto.MissionDTO;
import com.tutorial.boot_demo.dto.MissionDetailDTO;
import com.tutorial.boot_demo.dto.MissionProgressDTO;
import com.tutorial.boot_demo.dto.MissionResponse;
import com.tutorial.boot_demo.model.*;
import com.tutorial.boot_demo.dao.HeartbeatRepository;
import com.tutorial.boot_demo.service.MissionResultService;
import com.tutorial.boot_demo.service.MissionService;
import com.tutorial.boot_demo.service.TemplateService;
import com.tutorial.boot_demo.service.UserService;
import com.tutorial.boot_demo.transfer.FtpServer;
import com.tutorial.boot_demo.transfer.HeartbeatServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.ui.Model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

@Controller
public class MissionController {
    private static final Logger logger = LoggerFactory.getLogger(MissionController.class);

    @Autowired
    private HeartbeatRepository heartbeatRepository;

    @Autowired
    private MissionRepository missionRepository;

    @Autowired
    private HeartbeatServer heartbeatServer;

    @Autowired
    private MissionService missionService;

    @Autowired
    private FtpServer ftpServer;

    @Autowired
    private MissionService missionservice;

    @Autowired
    private MissionResultService missionResultService;

    @Autowired
    private UserService userService;

    @Autowired
    private TemplateService templateService;

    @GetMapping("/Create")
    public String showForm(Model model) {
// 获取当前登录的用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.findByUsername(username);
        model.addAttribute("currentUser", user);
        return "missionCreate"; // 返回模板名称，对应 模板目录/missionCreate.html
    }
    //特殊引擎任务创建页面
    @GetMapping("/createSpecial")
    public String showSpecialForm(Model model) {
    // 获取当前登录的用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.findByUsername(username);
        model.addAttribute("currentUser", user);
        return "specialCreate"; // 返回模板名称，对应 模板目录/missionCreate.html
    }
    //图片任务创建页面
    @GetMapping("/createImg")
    public String showImgForm(Model model) {
        // 获取当前登录的用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.findByUsername(username);
        model.addAttribute("currentUser", user);
        return "imageCreate"; // 返回模板名称
    }



    @GetMapping("/create-missionByTemplate/{missionId}")
    public String createMission(@PathVariable Integer missionId, Model model) {
        Mission mission = missionService.getMissionByMissionId(missionId);
        MissionDTO missionDTO = MissionDTO.fromWithout(mission);
        // 获取当前登录的用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.findByUsername(username);
        model.addAttribute("currentUser", user);
        model.addAttribute("mission", missionDTO);
        model.addAttribute("missionId", missionId);
        return "missionCreate";
    }

    @GetMapping("/Create/devices")
    @ResponseBody
    public List<Heartbeat> getDevicesByType(@RequestParam String type) {
        String deviceStatus = "Idle";
        return heartbeatRepository.findByDeviceTypeAndDeviceStatus(type, deviceStatus);
    }

    //普通任务发布
    @PostMapping("/create/publish")
    @ResponseBody
    public String publishMission(
            @RequestParam String keywords,           //关键词
            @RequestParam List<String> dataResource, //采集源
            @RequestParam Integer cycleTime,         //采集天数
            @RequestParam Integer fre,               //采集频率
            @RequestParam String platform,           //设备类型 pc或者mobile
            @RequestParam String deviceId,           //设备ID
            @RequestParam String description,        //任务描述
            @RequestParam Integer warningValue,      //相似度预警
            @RequestParam(value = "fileMultipleInput",required = false) MultipartFile[] files,//文件
            @RequestParam String collectType,        //关注信息类型：0对应文本；1对应图片；2对应视频 多选拼接格式：0,1
            @RequestParam Integer isTemplate,        //是否模板任务：否0，是1
            @RequestParam String name,
            @RequestParam Integer isAttention,
            @RequestParam Integer focusType,
            //模板名称
            Model model
    ) {
        // 获取当前登录的用户
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String username;
        if (principal instanceof UserDetails) {
            username = ((UserDetails) principal).getUsername();
        } else {
            username = principal.toString();
        }

        // 查找用户对象
        User currentUser = userService.findByUsername(username);
        int missionSum = missionService.calculateMissionSum(dataResource, 1, 1, deviceId);

        // 检查是否为周期任务
        boolean isPeriodic = fre != 0;

        Integer tFre = fre;
        Integer tCycle = cycleTime;


        if (isPeriodic) {
            // 计算总发送任务次数
            int totalSendCount = (int) Math.ceil((cycleTime * 24.0) / fre);

//            int totalSendCount = (int) Math.ceil((double) cycleTime / fre);
            cycleTime = 1;
            fre =1;
            // 首先发送一个任务
            Mission initialMission = createMission(keywords, dataResource, cycleTime, fre, platform, deviceId,
                    description, warningValue, collectType, isTemplate, missionSum, name,currentUser,isAttention,focusType);

            if(isTemplate == 1)
            {
                templateService.createTemplate(templateService.createTemplateFromMission(initialMission,tFre,tCycle));
            }

            initialMission.setSent(true);
            missionService.saveMission(initialMission);
            handleSingleTaskFileUpload(initialMission, files, model);
            System.out.println("主任务周期记录： "+"任务id："+initialMission.getMissionId()+"频率："+tFre+"天数："+tCycle);

            // 处理剩余的周期任务
            isTemplate = 0;
            scheduleRemainingPeriodicTasks(keywords, dataResource, tCycle, tFre, platform, deviceId, description,
                    warningValue, collectType, isTemplate, missionSum, currentUser,
                    files, model, totalSendCount - 1,isAttention,focusType);
        } else {
            // 非周期任务，直接上传并发送
            Mission mission = createMission(keywords, dataResource, cycleTime, fre, platform, deviceId,
                    description, warningValue, collectType, isTemplate, missionSum,name,
                    currentUser,isAttention,focusType);
            if(isTemplate == 1)
            {
                templateService.createTemplate(templateService.createTemplateFromMission(mission,tFre,tCycle));
            }
            mission.setSent(true);
            missionService.saveMission(mission);

            //pc爬取逻辑
            mission.setCycleFre(1);
            handleSingleTaskFileUpload(mission, files, model);
        }
        return "创建成功";
    }

    //特殊引擎任务发布
    @PostMapping("/create/specialPublish")
    @ResponseBody
    public String specialPublishMission(
            @RequestParam String keywords,
            @RequestParam List<String> dataResource,
            @RequestParam Integer cycleTime,
            @RequestParam Integer fre,
            @RequestParam String platform,
            @RequestParam Integer warningValue,
            @RequestParam String deviceId,
            @RequestParam String description,
            @RequestParam(value = "fileMultipleInput",required = false) MultipartFile[] files,
            @RequestParam String name,
            @RequestParam Integer isAttention,
            @RequestParam Integer isTemplate,
            Model model
    ) {
        //获取当前登录的用户
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String username;
        if (principal instanceof UserDetails) {
            username = ((UserDetails)principal).getUsername();
        } else {
            username = principal.toString();
        }

        // 通过用户名查找用户对象
        User currentUser = userService.findByUsername(username);
        // 计算MissionSum
        int missionSum = missionservice.calculateMissionSum(dataResource, 1, 1, deviceId);

        // 检查是否为周期任务
        boolean isPeriodic = fre != 0;

        // 特殊引擎任务，默认关注类型为精确
        Integer focusType = 1;

        String collectType = "0,1";

        Integer tFre = fre;
        Integer tCycle = cycleTime;

        if (isPeriodic) {
            int totalSendCount = (int) Math.ceil((cycleTime * 24.0) / fre);
//            int totalSendCount = (int) Math.ceil((double) cycleTime / fre);
            cycleTime = 1;
            fre =1;
            // 首先发送一个任务
            Mission initialMission = createSpecialMission(keywords, dataResource, cycleTime, fre, platform, deviceId,
                    description, warningValue, collectType, isTemplate, missionSum,currentUser,name,isAttention,focusType);

            if(isTemplate == 1)
            {
                templateService.createTemplate(templateService.createTemplateFromMission(initialMission,tFre,tCycle));
            }

            initialMission.setSent(true);
            missionService.saveMission(initialMission);
            handleSingleTaskFileUpload(initialMission, files, model);

            // 处理剩余的周期任务
            isTemplate = 0;
            scheduleRemainingPeriodicSpecialTasks(keywords, dataResource, cycleTime, tFre, platform, deviceId, description,
                    warningValue, collectType, isTemplate, missionSum, currentUser,name,
                    files, model, totalSendCount - 1,isAttention,focusType);
        } else {
            // 非周期任务，直接上传并发送
            Mission mission = createSpecialMission(keywords, dataResource, cycleTime, fre, platform, deviceId,
                    description, warningValue, collectType, isTemplate, missionSum, currentUser,name,isAttention,focusType);
            if(isTemplate == 1)
            {
                templateService.createTemplate(templateService.createTemplateFromMission(mission,tFre,tCycle));
            }
            mission.setSent(true);
            missionService.saveMission(mission);

            //pc爬取逻辑
            mission.setCycleFre(1);
            handleSingleTaskFileUpload(mission, files, model);
        }
        return "创建成功";
    }

    //图片监测任务发布
    @PostMapping("/create/imgPublish")
    @ResponseBody
    public String imgPublishMission(
            @RequestParam List<String> dataResource,
            @RequestParam Integer cycleTime,
            @RequestParam Integer fre,
            @RequestParam String platform,
            @RequestParam String deviceId,
            @RequestParam String description,
            @RequestParam Integer warningValue,
            @RequestParam String name,
            @RequestParam Integer isTemplate,
            @RequestParam(required = false) Integer isAttention,
            @RequestParam(value = "fileMultipleInput",required = false) MultipartFile[] files,Model model
    ) {
        // 获取当前登录的用户
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String username;
        if (principal instanceof UserDetails) {
            username = ((UserDetails)principal).getUsername();
        } else {
            username = principal.toString();
        }

        // 默认关注类型为模糊
        Integer focusType = 2;

        // 通过用户名查找用户对象
        User currentUser = userService.findByUsername(username);
        // 计算MissionSum
        int missionSum = missionservice.calculateMissionSum(dataResource, 1, 1, deviceId);

        String keywords = "图片任务";
        String collectType = "1";
        // 检查是否为周期任务
        boolean isPeriodic = fre != 0;

        Integer tFre = fre;
        Integer tCycle = cycleTime;

        if (isPeriodic) {
            int totalSendCount = (int) Math.ceil((cycleTime * 24.0) / fre);
//            int totalSendCount = (int) Math.ceil((double) cycleTime / fre);
            cycleTime = 1;
            fre =1;
            // 首先发送一个任务
            Mission initialMission = createImageMission(keywords, dataResource, cycleTime, fre, platform, deviceId,
                    description, warningValue, collectType, isTemplate, missionSum,currentUser,name,isAttention,focusType);
            if(isTemplate == 1)
            {

                templateService.createTemplate(templateService.createTemplateFromMission(initialMission,tFre,tCycle));
            }
            initialMission.setSent(true);
            missionService.saveMission(initialMission);
            handleSingleTaskFileUpload(initialMission, files, model);

            // 处理剩余的周期任务
            isTemplate = 0;
            scheduleRemainingPeriodicImageTasks(keywords, dataResource, cycleTime, tFre, platform, deviceId, description,
                    warningValue, collectType, isTemplate, missionSum, currentUser,name,
                    files, model, totalSendCount - 1,isAttention,focusType);
        } else {
            // 非周期任务，直接上传并发送
            Mission mission = createImageMission(keywords, dataResource, cycleTime, fre, platform, deviceId,
                    description, warningValue, collectType, isTemplate, missionSum, currentUser,name,isAttention,focusType);
            if(isTemplate == 1)
            {
                templateService.createTemplate(templateService.createTemplateFromMission(mission,tFre,tCycle));
            }
            mission.setSent(true);
            missionService.saveMission(mission);

            //pc爬取逻辑
            mission.setCycleFre(1);
            handleSingleTaskFileUpload(mission, files, model);
        }
        return "创建成功";
    }


    @GetMapping("/manageMission")
    public String showMissionList(Model model) {
        // 获取当前登录的用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User currentUser = userService.findByUsername(username);
        // 获取用户类型
        String userType = currentUser.getUserType();
        model.addAttribute("currentUser", currentUser);
        return "missionManage"; // 返回模板名称
    }


    @GetMapping("/manageMissionJson")
    @ResponseBody
    public ResponseEntity<Page<MissionDTO>> getMissions(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keywords,
            @RequestParam(required = false) String missionId,
            @RequestParam(required = false) String date) {

        // 获取当前登录的用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.findByUsername(username);
        Integer userId = Math.toIntExact(user.getUserId());
        String userType = user.getUserType();

        // 处理日期查询
        // 定义日期格式
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDateTime startDate = null;
        LocalDateTime endDate = null;
        if (date != null && !date.isEmpty()) {
            try {
                LocalDate queryDate = LocalDate.parse(date, formatter);
                startDate = queryDate.atStartOfDay();
                endDate = startDate.plusDays(1);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Invalid date format. Please use yyyy-MM-dd");
            }
        }

        Pageable pageable = PageRequest.of(page - 1, size);

        Page<Mission> missions;
        if ("ADMIN".equals(userType)) {
            missions = missionService.findMissions(null, keywords, missionId, pageable,startDate,endDate);
        } else {
            missions = missionService.findMissions(userId, keywords, missionId, pageable,startDate,endDate);
        }

        Page<MissionDTO> missionDTOS = missions.map(MissionDTO::fromWithout);
        return ResponseEntity.ok(missionDTOS);
    }

    //用户创建任务日志
    @PostMapping("/byDateRange")
    public ResponseEntity<Page<MissionDTO>> getMissionsByDateRange(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {

        // 获取当前登录的用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.findByUsername(username);
        Integer userId = Math.toIntExact(user.getUserId());
        String userType = user.getUserType();

        Pageable pageable = PageRequest.of(page - 1, size);

        Page<Mission> missions;
        if ("ADMIN".equals(userType)) {
            missions = missionService.findMissionsByDateRange(null, startDate, endDate, pageable);
        } else {
            missions = missionService.findMissionsByDateRange(userId, startDate, endDate, pageable);
        }

        Page<MissionDTO> missionDTOS = missions.map(MissionDTO::fromWithout);
        return ResponseEntity.ok(missionDTOS);
    }

    // 用户查看任务详情
    @PostMapping("/missionDetail")
    @ResponseBody
    public MissionResponse showMissionDetail(@RequestBody Map<String, Integer> request) {
        System.out.println("页码： " + request.get("page")+" "+request.get("size")+"任务id:"+request.get("missionId"));

        // 从请求体中获取 missionId, page, size
        Integer missionId = request.get("missionId");
        Integer page = request.get("page");
        Integer size = request.get("size");
        // 创建 Pageable 对象
        Pageable pageable = PageRequest.of(page-1, size);

        // 调用服务方法获取任务详情
        Mission mission = missionResultService.searchMissionByMissionId(missionId);
        MissionDTO missionDTO = MissionDTO.fromWithout(mission);

        // 调用服务方法获取分页的任务详情
        Page<MissionDetail> missionDetailPage = missionResultService.searchMissionDetailByMissionId(missionId, pageable);
        missionDetailPage = processMissionDetails(missionDetailPage);


        List<MissionDetailDTO> missionDetailDTOs = missionDetailPage.getContent().stream()
                .map(MissionDetailDTO::from)
                .collect(Collectors.toList());

        // 构建响应对象
        MissionResponse response = new MissionResponse();
        response.setMission(missionDTO);
        response.setMissionDetails(missionDetailDTOs);
        response.setTotalPages(missionDetailPage.getTotalPages());
        response.setTotalElements(missionDetailPage.getTotalElements());
        response.setCurrentPage(missionDetailPage.getNumber());
        response.setPageSize(missionDetailPage.getSize());

        return response;
    }


    @DeleteMapping("/deleteMission")
    public ResponseEntity<String> deleteMission(@RequestBody Map<String, Integer> request) {
        // 从请求体中获取 missionId
        Integer missionId = request.get("missionId");

        logger.info("Deleting mission with ID: {}", missionId);

        try {
            // 调用服务方法删除任务
            boolean isDeleted = missionService.deleteMissionById(missionId);

            if (isDeleted) {
                logger.info("Mission with ID {} deleted successfully", missionId);
                // 如果删除成功，返回204 No Content
                return ResponseEntity.ok("操作成功");
            } else {
                logger.warn("Mission with ID {} not found", missionId);
                // 如果任务不存在，返回404 Not Found
                return ResponseEntity.status(500).body("操作失败: 未找到任务");
            }
        } catch (Exception e) {
            logger.error("Error deleting mission with ID: {}", missionId, e);
            // 如果发生异常，返回500 Internal Server Error
            return ResponseEntity.status(500).body("出现异常 ");
        }
    }

    private Mission createMission(String keywords, List<String> dataResource, Integer cycleTime,
                                  Integer fre, String platform, String deviceId, String description,
                                  Integer warningValue, String collectType, Integer isTemplate,
                                  int missionSum,String name,User currentUser,Integer isAttention,Integer focusType) {
        Mission mission = new Mission();
        mission.setKeywords(keywords);
        mission.setSite(String.join(",", dataResource));
        mission.setCycleTime(cycleTime);
        mission.setCycleFre(fre);
        mission.setDeviceType(platform.equals("pc") ? 1 : 2);
        mission.setDeviceId(deviceId);
        mission.setDescription(description);
        mission.setIsTemplate(isTemplate);
        mission.setWarningValue(warningValue);
        mission.setMissionSum(missionSum);
        mission.setWarningNum(0);
        mission.setCollectCount(0);
        mission.setRestart(0);
        mission.setCollectType(collectType);
        mission.setDate(LocalDateTime.now());
        mission.setUser(currentUser);
        mission.setSent(false); // 初始状态为未发送
        mission.setIsAttention(isAttention);
        mission.setName(name);
        mission.setFocusType(focusType);
        // 用来存储转换后的站点信息
        List<String> siteSumList = new ArrayList<>();
        for (String resource : dataResource) {
            // 通过 * 分割站点和数字
            String[] parts = resource.split("\\*");

            // 获取站点名并构造新的格式“站点名*0”
            String siteWithZero = parts[0] + "*0";

            // 将结果加入到列表中
            siteSumList.add(siteWithZero);
        }
        // 使用逗号连接各个站点并赋值给 Sitesum
        String siteSum = String.join(",", siteSumList);
        mission.setSiteSum(siteSum);  // 将转换后的数据赋给Sitesum


        return mission;
    }

    private Mission createSpecialMission(String keywords, List<String> dataResource, Integer cycleTime,
                                           Integer fre, String platform, String deviceId, String description,
                                           Integer warningValue, String collectType, Integer isTemplate,
                                           int missionSum,User currentUser,String name,Integer isAttention,Integer focusType) {
        Mission mission = new Mission();
        mission.setKeywords(keywords);
        mission.setSite(String.join(",", dataResource));
        mission.setCycleTime(cycleTime);
        mission.setCycleFre(fre);
        //特殊引擎任务类型为0
        mission.setDeviceType(0);
        mission.setDeviceId(deviceId);
        mission.setDescription(description);
        mission.setName(name);
        mission.setIsTemplate(isTemplate);
        mission.setWarningNum(0);
        mission.setCollectCount(0);
        mission.setRestart(0);
        mission.setWarningValue(warningValue);
        mission.setMissionSum(missionSum);
        mission.setUser(currentUser);
        mission.setCollectType("0,1");
        mission.setIsAttention(isAttention);
        mission.setSent(false);
        mission.setFocusType(1);
        //存储任务创建时间
        LocalDateTime now = LocalDateTime.now();
        mission.setDate(now);

        // 用来存储转换后的站点信息
        List<String> siteSumList = new ArrayList<>();
        for (String resource : dataResource) {
            // 通过 * 分割站点和数字
            String[] parts = resource.split("\\*");

            // 获取站点名并构造新的格式“站点名*0”
            String siteWithZero = parts[0] + "*0";

            // 将结果加入到列表中
            siteSumList.add(siteWithZero);
        }
        // 使用逗号连接各个站点并赋值给 Sitesum
        String siteSum = String.join(",", siteSumList);
        mission.setSiteSum(siteSum);  // 将转换后的数据赋给Sitesum

        return mission;
    }

    private Mission createImageMission(String keywords, List<String> dataResource, Integer cycleTime,
                                         Integer fre, String platform, String deviceId, String description,
                                         Integer warningValue, String collectType, Integer isTemplate,
                                         int missionSum,User currentUser,String name,Integer isAttention,Integer focusType) {
        // 保存任务信息到数据库
        Mission mission = new Mission();
        mission.setKeywords(keywords);
        mission.setSite(String.join(",", dataResource));
        mission.setCycleTime(cycleTime);
        mission.setCycleFre(fre);
        mission.setDeviceType(3);
        mission.setDeviceId(deviceId);
        mission.setDescription(description);
        mission.setIsTemplate(isTemplate);
        mission.setWarningValue(warningValue);
        mission.setName(name);
        mission.setMissionSum(missionSum);
        mission.setWarningNum(0);
        mission.setCollectCount(0);
        mission.setRestart(0);
        mission.setIsAttention(isAttention);
        mission.setCollectType("1");
        mission.setSent(false);

        mission.setIsAttention(1);
        //存储任务创建时间
        LocalDateTime now = LocalDateTime.now();
        mission.setDate(now);
        mission.setUser(currentUser);
        mission.setFocusType(1);
        // 用来存储转换后的站点信息
        List<String> siteSumList = new ArrayList<>();
        for (String resource : dataResource) {
            // 通过 * 分割站点和数字
            String[] parts = resource.split("\\*");

            // 获取站点名并构造新的格式“站点名*0”
            String siteWithZero = parts[0] + "*0";

            // 将结果加入到列表中
            siteSumList.add(siteWithZero);
        }
        // 使用逗号连接各个站点并赋值给 Sitesum
        String siteSum = String.join(",", siteSumList);
        mission.setSiteSum(siteSum);  // 将转换后的数据赋给Sitesum

        return mission;
    }

    //周期 普通任务
    private void scheduleRemainingPeriodicTasks(String keywords, List<String> dataResource,
                                                Integer cycleTime, Integer fre, String platform,
                                                String deviceId, String description, Integer warningValue,
                                                String collectType, Integer isTemplate, int missionSum,
                                                User currentUser, MultipartFile[] files, Model model,
                                                int remainingCount,Integer isAttention,int focusType) {
        LocalDateTime nextDate = LocalDateTime.now().plusHours(fre); // 从下一次发送时间开始
        for (int i = 0; i < remainingCount; i++) {
            String name = "子任务";
            // 为每次独立任务创建新的 Mission 对象
            Mission mission = createMission(keywords, dataResource, 1, 1, platform, deviceId,
                    description, warningValue, collectType, isTemplate, missionSum,name,
                    currentUser,isAttention,focusType);
            mission.setDate(nextDate); // 设置任务的下发时间
            missionService.saveMission(mission); // 保存到数据库等待后续发送
            OnlyHandleSingleTaskFileUpload(mission, files, model);

            // 将下发时间推进 fre 天
            nextDate = nextDate.plusHours(fre);
        }
    }

    //周期 特殊任务
    private void scheduleRemainingPeriodicSpecialTasks(String keywords, List<String> dataResource,
                                                Integer cycleTime, Integer fre, String platform,
                                                String deviceId, String description, Integer warningValue,
                                                String collectType, Integer isTemplate, int missionSum,
                                                User currentUser, String name,MultipartFile[] files, Model model,
                                                int remainingCount,Integer isAttention,Integer focusType) {
        LocalDateTime nextDate = LocalDateTime.now().plusHours(fre); // 从下一次发送时间开始
        for (int i = 0; i < remainingCount; i++) {
            // 为每次独立任务创建新的 Mission 对象
            Mission mission = createSpecialMission(keywords, dataResource, 1, 1, platform, deviceId,
                    description, warningValue, collectType, isTemplate, missionSum,
                    currentUser,name,isAttention,focusType);
            mission.setDate(nextDate); // 设置任务的下发时间
            missionService.saveMission(mission); // 保存到数据库等待后续发送
            OnlyHandleSingleTaskFileUpload(mission, files, model);

            // 将下发时间推进 fre 天
            nextDate = nextDate.plusHours(fre);
        }
    }

    // 周期 图片任务
    private void scheduleRemainingPeriodicImageTasks(String keywords, List<String> dataResource,
                                                       Integer cycleTime, Integer fre, String platform,
                                                       String deviceId, String description, Integer warningValue,
                                                       String collectType, Integer isTemplate, int missionSum,
                                                       User currentUser, String name,MultipartFile[] files, Model model,
                                                       int remainingCount,Integer isAttention,Integer focusType) {
        LocalDateTime nextDate = LocalDateTime.now().plusHours(fre); // 从下一次发送时间开始
        for (int i = 0; i < remainingCount; i++) {
            // 为每次独立任务创建新的 Mission 对象
            Mission mission = createImageMission(keywords, dataResource, 1, 1, platform, deviceId,
                    description, warningValue, collectType, isTemplate, missionSum,
                    currentUser,name,isAttention,focusType);
            mission.setDate(nextDate); // 设置任务的下发时间
            missionService.saveMission(mission); // 保存到数据库等待后续发送
            OnlyHandleSingleTaskFileUpload(mission, files, model);

            // 将下发时间推进 fre 天
            nextDate = nextDate.plusHours(fre);
        }
    }


    private void handleSingleTaskFileUpload(Mission mission, MultipartFile[] files, Model model) {
        String result = null;
        // 调用FTP服务上传文件到服务器
        if(files != null && files.length > 0)
        {
            result = ftpServer.uploadFilesToFTP(mission, files, model);
        }

        if ("success".equals(result)) {
            logger.info("文件上传成功");
            heartbeatServer.publishMissionToClient(mission);
        } else {
            logger.error("无文件或文件上传失败");
            heartbeatServer.publishMissionToClient(mission);
        }
    }



    // 周期任务检查与发送逻辑
    @Scheduled(cron = "0 */5 * * * ?") // 每5分钟触发一次
    public void checkAndSendTasks() {
        System.out.println("周期任务检查时间点: " + LocalDateTime.now());

        List<Mission> missionsToSend = missionService.findPendingMissions();
        System.out.println("检测到未发的周期任务数量: " + missionsToSend.size());

        LocalDateTime now = LocalDateTime.now();

        for (Mission mission : missionsToSend) {
            // 比较日期部分
            if (!mission.isSent() && (now.isAfter(mission.getDate()) || now.isEqual(mission.getDate()))) {

                // 检查设备状态，如果有设备在运行则延迟发送
                if (shouldDelayMission(mission)) {
                    System.out.println("Mission " + mission.getMissionId() + " 存在正在执行任务的设备，推迟发送时间: " + now.plusMinutes(20));
                    mission.setDate(now.plusMinutes(20)); // 延迟20分钟
                    missionService.updateMission(mission);
                    continue; // 跳过本次发送
                }else {

                    // 所有设备都可用，正常发送任务
                    heartbeatServer.publishMissionToClient(mission);
                    mission.setSent(true); // 更新任务为已发送
                    mission.setDate(LocalDateTime.now()); // 更新任务的发送时间为当前时间
                    missionService.updateMission(mission);
                }
            }
        }
    }

    /**
     * 检查任务是否需要延迟发送
     * @param mission 任务对象
     * @return true-需要延迟, false-可以立即发送
     */
    private boolean shouldDelayMission(Mission mission) {
        if (mission.getDeviceId() == null || mission.getDeviceId().trim().isEmpty()) {
            return false; // 没有设备ID，按原计划发送
        }

        // 解析设备ID，支持逗号分隔的多个设备
        String[] deviceIds = mission.getDeviceId().split(",");

        for (String deviceId : deviceIds) {
            String trimmedDeviceId = deviceId.trim();
            if (!trimmedDeviceId.isEmpty()) {
                // 查询设备状态
                Optional<Heartbeat> heartbeatOpt = heartbeatRepository.findByDeviceId(trimmedDeviceId);

                if (heartbeatOpt.isPresent()) {
                    Heartbeat heartbeat = heartbeatOpt.get();
                    // 如果设备状态为"Running"，需要延迟发送
                    if ("Active".equalsIgnoreCase(heartbeat.getDeviceStatus())) {
                        System.out.println("设备 " + trimmedDeviceId + " 正在执行任务, 任务将会推迟。");
                        return true;
                    }else{
                        System.out.println("设备 " + trimmedDeviceId + "处于空闲状态，将会发送周期任务");
                    }
                } else {
                    // 设备不存在于心跳表中，记录日志但继续检查其他设备
                    System.out.println("Device " + trimmedDeviceId + " not found in heartbeat table.");
                }
            }
        }

        // 所有设备都不在运行状态，可以立即发送
        return false;
    }

//    @Scheduled(cron = "0 0 6 * * ?")
//    @Scheduled(cron = "0 */5 * * * ?") // 每5分钟触发一次
//    public void checkAndSendTasks() {
//        System.out.println("Scheduled task triggered at " + LocalDateTime.now());
//
//        List<Mission> missionsToSend = missionService.findPendingMissions();
//
//        System.out.println("Number of pending missions: " + missionsToSend.size());
//
//        LocalDateTime now = LocalDateTime.now();
//
//        for (Mission mission : missionsToSend) {
//
//            // 比较日期部分
//            if (!mission.isSent() && now.isAfter(mission.getDate()) || now.isEqual(mission.getDate())) {
//                heartbeatServer.publishMissionToClient(mission);
//                mission.setSent(true); // 更新任务为已发送
//                mission.setDate(LocalDateTime.now()); // 更新任务的发送时间为当前时间
//                missionService.updateMission(mission);
//            }
//        }
//    }

    // 每10分钟执行一次（cron表达式：秒 分 时 日 月 周）
    @Scheduled(cron = "0 */10 * * * *")
    public void updateProgressForOldMissions() {
        LocalDateTime now = LocalDateTime.now();

        // 1. 查询符合条件的任务
        List<Mission> missions = missionRepository.findByIsSentTrueAndProgressLessThan(100.0);

        // 2. 遍历处理
        missions.forEach(mission -> {
            if (isOlderThanSixHours(mission.getDate(), now)) {
                mission.setProgress(100.0); 
                missionRepository.save(mission); // 3. 更新数据库
            }
        });
    }

    private boolean isOlderThanSixHours(LocalDateTime missionDate, LocalDateTime now) {
        if (missionDate == null) return false;
        Duration duration = Duration.between(missionDate, now);
        return duration.toHours() >= 6; // 大于等于6小时
    }

    private void OnlyHandleSingleTaskFileUpload(Mission mission, MultipartFile[] files, Model model) {
        if(files == null || files.length == 0){
            logger.info("子任务文件为空");
        }else {
            String result = ftpServer.uploadFilesToFTP(mission, files, model);
            if ("success".equals(result)) {
                logger.info("文件上传成功");
            } else {
                logger.error("文件上传失败");
            }
        }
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

    //重启逻辑
    @Scheduled(cron = "0 */1 * * * ?") // 每1分钟触发一次
    public void checkAndSendRestart() {

        List<Mission> missionsToSend = missionService.findPendingMissionsAndIsSent();


        LocalDateTime now = LocalDateTime.now();

        for (Mission mission : missionsToSend) {

            // 检查siteSum字段中是否有平台数量为0
            String zeroPlatforms = extractZeroPlatforms(mission.getSite(),mission.getSiteSum());
            boolean hasZeroCount = !zeroPlatforms.isEmpty();
            if(hasZeroCount)
            {
                // 比较当前时间是否比任务时间多60分钟
                LocalDateTime missionTimePlus60 = mission.getDate().plusMinutes(120);

                // 比较日期部分
                if (now.isAfter(missionTimePlus60) && hasDeviceHeartbeatTimeout(mission)) {
//                    if(shouldDelayMission(mission))
//                    {
//                        System.out.println("Mission " + mission.getMissionId() + " 存在正在执行任务的设备，第一次重启指令推迟发送时间: " + now.plusMinutes(20));
//                        mission.setDate(mission.getDate().plusMinutes(20)); // 延迟20分钟
//                        missionService.updateMission(mission);
//                        continue; // 跳过本次发送
//                    }
                    mission.setRestart(mission.getRestart() + 1);
                    mission.setRestartTime(now);
                    System.out.println("即将发送重启指令" + LocalDateTime.now() +" 任务id为：" + mission.getMissionId());
                    // 发送重启指令到客户端
                    String clientId = mission.getDeviceId();
                    boolean isSent = heartbeatServer.sendReStartToClient(clientId);
                    if(isSent) {
                        missionRepository.save(mission);
                    }
                }
            }
        }
    }

    //重发任务逻辑
    @Scheduled(cron = "0 */1 * * * ?") // 每1分钟触发一次
    public void checkAndSendMission() {
        List<Mission> missionsToSend = missionService.findPendingMissionsAndIsRestart();
        LocalDateTime now = LocalDateTime.now();

        for (Mission mission : missionsToSend) {
            // 重启后第一次发送任务时间为10分钟，之后为60分钟
            if(mission.getRestart() == 1) {
                LocalDateTime missionTimePlus10 = mission.getRestartTime().plusMinutes(10);
                if (now.isAfter(missionTimePlus10)) {
                    String zeroPlatforms = extractZeroPlatforms(mission.getSite(),mission.getSiteSum());
                    if(!zeroPlatforms.isEmpty() && hasDeviceHeartbeatTimeout(mission)) {
                        if(shouldDelayMission(mission))
                        {
                            System.out.println("Mission " + mission.getMissionId() + " 存在正在执行任务的设备，第1次重启任务推迟发送时间: " + now.plusMinutes(20));
                            mission.setRestartTime(mission.getRestartTime().plusMinutes(20)); // 延迟20分钟
                            missionService.updateMission(mission);
                            continue; // 跳过本次发送
                        }
                        mission.setRestart(mission.getRestart() + 1); // restart从1变为2
                        mission.setRestartTime(now);
                        String site = mission.getSite();
                        System.out.println("即将发送重启任务" + LocalDateTime.now());
                        mission.setSite(zeroPlatforms);
                        boolean isSent = heartbeatServer.publishMissionToClient(mission);
                        if(isSent){
                            mission.setSite(site);
                            missionRepository.save(mission);
                        }
                    }
                }
            } else {
                // restart >= 2的情况
                LocalDateTime missionTimePlus50 = mission.getRestartTime().plusMinutes(50); // 60-10=50
                LocalDateTime missionTimePlus60 = mission.getRestartTime().plusMinutes(60);

                // 检查是否到达发送重启指令的时间（任务发送前10分钟）
                // 只有当restart是偶数时（2,4,6...）才发送重启指令，发送后变为奇数（3,5,7...）
                if (now.isAfter(missionTimePlus50) && now.isBefore(missionTimePlus60)
                        && mission.getRestart() % 2 == 0 && hasDeviceHeartbeatTimeout(mission)) {
//                    if(shouldDelayMission(mission))
//                    {
//                        System.out.println("Mission " + mission.getMissionId() + " 存在正在执行任务的设备，第"+ (mission.getRestart()/2)+1 +"重启指令推迟发送时间: " + now.plusMinutes(20));
//                        mission.setRestartTime(mission.getRestartTime().plusMinutes(20)); // 延迟20分钟
//                        missionService.updateMission(mission);
//                        continue; // 跳过本次发送
//                    }

                    // 发送重启指令到客户端
                    String clientId = mission.getDeviceId();
                    boolean isSent = heartbeatServer.sendReStartToClient(clientId);
                    if(isSent){
                        // 将restart加1，使其变为奇数，避免重复发送
                        mission.setRestart(mission.getRestart() + 1);
                        missionRepository.save(mission);
                        System.out.println("在发送任务前10分钟发送重启指令，restart变为: " + mission.getRestart());
                    }
                }

                // 检查是否到达发送任务的时间
                if (now.isAfter(missionTimePlus60)) {
                    String zeroPlatforms = extractZeroPlatforms(mission.getSite(), mission.getSiteSum());
                    if (!zeroPlatforms.isEmpty()) {
                        if(shouldDelayMission(mission))
                        {
                            System.out.println("Mission " + mission.getMissionId() + " 存在正在执行任务的设备，第"+ (mission.getRestart()/2)+1 +"重启任务推迟发送时间: " + now.plusMinutes(20));
                            mission.setRestartTime(mission.getRestartTime().plusMinutes(20)); // 延迟20分钟
                            missionService.updateMission(mission);
                            continue; // 跳过本次发送
                        }

                        if (mission.getRestart() > 6) {
                            mission.setProgress(100);
                            missionRepository.save(mission);
                            System.out.println("任务已经重发三次，结束任务！");
                        } else {
                            // 如果restart是奇数（3,5...），先加1变为偶数，为下一次循环做准备
                            if (mission.getRestart() % 2 == 1) {
                                // 正常的任务发送计数
                                mission.setRestart(mission.getRestart() + 1);
                                mission.setRestartTime(now);
                                String site = mission.getSite();
                                mission.setSite(zeroPlatforms);
                                boolean isSent = heartbeatServer.publishMissionToClient(mission);
                                if(isSent){
                                    System.out.println("发送重启任务成功，restart变为: " + mission.getRestart());
                                    mission.setSite(site);
                                    missionRepository.save(mission);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * 根据siteSum中数量为0的平台，从site中筛选对应的平台信息
     * @param site 原始平台信息，格式：平台1*数量,平台2*数量,...
     * @param siteSum 汇总信息，用于判断哪些平台数量为0
     * @return 数量为0的平台信息字符串
     */
    private String extractZeroPlatforms(String site, String siteSum) {
        if (siteSum == null || siteSum.trim().isEmpty() || site == null || site.trim().isEmpty()) {
            return "";
        }

        // 1. 先从siteSum中找出数量为0的平台名称
        Set<String> zeroPlatformNames = new HashSet<>();
        String[] sumPlatforms = siteSum.split(",");

        for (String platform : sumPlatforms) {
            String[] parts = platform.split("\\*");
            if (parts.length == 2) {
                try {
                    int count = Integer.parseInt(parts[1].trim());
                    if (count == 0) {
                        zeroPlatformNames.add(parts[0].trim()); // 只保存平台名称
                    }
                } catch (NumberFormatException e) {
                    System.out.println("解析siteSum平台数量失败: " + platform);
                }
            }
        }

        if (zeroPlatformNames.isEmpty()) {
            return "";
        }

        // 2. 从site中筛选出对应的平台信息
        List<String> zeroPlatformList = new ArrayList<>();
        String[] sitePlatforms = site.split(",");

        for (String platform : sitePlatforms) {
            String[] parts = platform.split("\\*");
            if (parts.length == 2) {
                String platformName = parts[0].trim();
                if (zeroPlatformNames.contains(platformName)) {
                    zeroPlatformList.add(platform.trim()); // 保存完整的平台信息
                }
            }
        }

        return String.join(",", zeroPlatformList);
    }

    /**
     * 检查任务关联的设备是否有超过两小时未更新心跳的设备
     * @param mission 任务对象
     * @return true-有设备心跳超时, false-所有设备心跳正常
     */
    public boolean hasDeviceHeartbeatTimeout(Mission mission) {
        if (mission.getDeviceId() == null || mission.getDeviceId().trim().isEmpty()) {
            System.out.println("Mission " + mission.getDeviceId() + " has no device IDs, heartbeat check passed.");
            return false; // 没有设备ID，默认心跳正常
        }

        // 解析设备ID
        String[] deviceIds = mission.getDeviceId().split(",");
        System.out.println("检测 " + deviceIds.length + " 台设备的心跳，任务id为: " + mission.getDeviceId());

        LocalDateTime twoHoursAgo = LocalDateTime.now().minusHours(2);
//        LocalDateTime twoHoursAgo = LocalDateTime.now().minusMinutes(5);

        for (String deviceId : deviceIds) {
            String trimmedDeviceId = deviceId.trim();
            if (!trimmedDeviceId.isEmpty()) {
                // 查询设备心跳信息
                Optional<Heartbeat> heartbeatOpt = heartbeatRepository.findByDeviceId(trimmedDeviceId);

                if (heartbeatOpt.isPresent()) {
                    Heartbeat heartbeat = heartbeatOpt.get();
                    LocalDateTime liveTime = heartbeat.getLiveTime(); // 假设Heartbeat实体有liveTime字段

                    if (liveTime == null) {
                        System.out.println("设备 " + trimmedDeviceId + " 的liveTime为空。");
                        return true; // 心跳时间为空，认为设备异常
                    }

                    // 检查心跳时间是否超过两小时
                    if (liveTime.isBefore(twoHoursAgo)) {
                        System.out.println("设备 " + trimmedDeviceId + "liveTime超过两小时。最后一次liveTime: " + liveTime + ", 现在时间: " + LocalDateTime.now());
                        return true; // 发现心跳超时的设备
                    } else {
                        System.out.println("设备 " + trimmedDeviceId + "liveTime未超时。最后一次liveTime: " + liveTime);
                    }
                } else {
                    // 设备不存在于心跳表中，认为设备异常
                    System.out.println("设备 " + trimmedDeviceId + " 未检测到。");
                    return true;
                }
            }
        }

        // 所有设备心跳都正常
        System.out.println("所有设备liveTime正常 " + mission.getDeviceId());
        return false;
    }

}

