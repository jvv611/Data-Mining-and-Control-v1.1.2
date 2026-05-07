package com.tutorial.boot_demo.service;

import com.tutorial.boot_demo.dao.MissionDetailRepository;
import com.tutorial.boot_demo.dao.MissionProgressRepository;
import com.tutorial.boot_demo.model.*;
import com.tutorial.boot_demo.dao.MissionRepository;
import com.tutorial.boot_demo.vo.LatestMissionVo;
import com.tutorial.boot_demo.vo.RealTimeMissionVo;
import jakarta.transaction.Transactional;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class MissionService {
    private static final Logger logger = LoggerFactory.getLogger(MissionService.class);

    @Autowired
    private MissionRepository missionRepository;
    @Autowired
    private MissionDetailRepository missionDetailRepository;


    public Page<Mission> findMissionsByDateRange(Integer userId, Date startDate, Date endDate, Pageable pageable) {
        if (startDate == null || endDate == null) {
            // 如果没有传入日期范围，则返回所有记录
            return findAll(pageable);
        }

        // 将日期转换为当天的开始和结束时间
        Calendar startCalendar = Calendar.getInstance();
        startCalendar.setTime(startDate);
        startCalendar.set(Calendar.HOUR_OF_DAY, 0);
        startCalendar.set(Calendar.MINUTE, 0);
        startCalendar.set(Calendar.SECOND, 0);
        Date startDateTime = startCalendar.getTime();

        Calendar endCalendar = Calendar.getInstance();
        endCalendar.setTime(endDate);
        endCalendar.set(Calendar.HOUR_OF_DAY, 23);
        endCalendar.set(Calendar.MINUTE, 59);
        endCalendar.set(Calendar.SECOND, 59);
        Date endDateTime = endCalendar.getTime();

        // 计算分页参数
        int limit = pageable.getPageSize();
        int offset = pageable.getPageNumber() * pageable.getPageSize();

        // 调用Repository方法进行查询
        List<Mission> missions = missionRepository.findByDateRange(userId, startDateTime, endDateTime, limit, offset);
        long total = missionRepository.countByDateRange(userId, startDateTime, endDateTime);

        return new PageImpl<>(missions, pageable, total);
    }


    public Page<Mission> findAll(Pageable pageable) {
        int limit = pageable.getPageSize();
        int offset = pageable.getPageNumber() * pageable.getPageSize();

        List<Mission> requests =missionRepository.findAllWithPagination(limit, offset);
        long total = missionRepository.countAll();

        return new PageImpl<>(requests, pageable, total);
    }
    public void saveMission(Mission mission) {
        logger.info("Saving mission: " + mission);
        missionRepository.save(mission);
    }

    public void updateAttention(Integer missionId, Integer isAttention) {
        Mission mission = missionRepository.findMissionByMissionId(missionId);
        mission.setIsAttention(isAttention);
        missionRepository.save(mission);
    }
    public List<Mission> findMissionsByUser(User user) {
        return missionRepository.findByUserAndIsSentFalseOrderByDateDesc(user);
    }

    public Page<Mission> findMissions(Integer userId, String keywords, String missionId,Pageable pageable,LocalDateTime startDate,LocalDateTime endDate) {
        int offset = pageable.getPageNumber() * pageable.getPageSize();
        int limit = pageable.getPageSize();
        List<Mission> missions = missionRepository.findMissionsByParams(userId, keywords, missionId, limit, offset,startDate,endDate);
        long total = missionRepository.countByParams(userId, keywords, missionId,startDate,endDate);
        return new PageImpl<>(missions, pageable, total);
    }
//    public Page<Mission> findMissions(Integer userId, String keywords, Integer missionId, Pageable pageable) {
//        int offset = pageable.getPageNumber() * pageable.getPageSize();
//        int limit = pageable.getPageSize();
//        List<Mission> missions = missionRepository.findMissionsByParams(userId, keywords, missionId, limit, offset);
//        long total = missionRepository.countByParams(userId, keywords, missionId);
//        return new PageImpl<>(missions, pageable, total);
//    }
    public List<Mission> findAllMissions() {
        
        return missionRepository.findAllByOrderByDateDesc();
    }

    public Mission getMissionByMissionId(Integer missionId){
        return missionRepository.findMissionByMissionId(missionId);
    }

    public int calculateMissionSum(List<String> dataResource, int cycleTime, int fre, String deviceId) {
        int sum = 0;
        for (String resource : dataResource) {
            // 提取 # 后面的数字并累加
            String[] parts = resource.split("\\*");
            if (parts.length > 1) {
                try {
                    sum += Integer.parseInt(parts[1]);
                } catch (NumberFormatException e) {
                    // 处理数字格式异常
                    e.printStackTrace();
                }
            }
        }

        // 计算 deviceId 数量
        int deviceCount = deviceId.split(",").length;

        return (sum * deviceCount) * (cycleTime / fre);
    }

    public boolean deleteMissionById(Integer missionId) {
        Optional<Mission> mission = missionRepository.findById(missionId);

        // 检查任务是否存在
        if (mission.isPresent()) {
            // 删除任务，级联删除相关的 MissionProgress 和 MissionDetail
            missionRepository.delete(mission.get());
            return true;
        } else {
            return false;
        }
    }

    public List<Mission> findPendingMissions() {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        return missionRepository.findPendingMissions(today);
    }

    public List<Mission> findPendingMissionsAndIsSent() {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        return missionRepository.findPendingMissionsAndIsSent(today);
    }

    public List<Mission> findPendingMissionsAndIsRestart() {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        return missionRepository.findPendingMissionsAndIsRestart(today);
    }


    public void updateMission(Mission mission) {
        System.out.println("Updating mission status to sent: " + mission);
        missionRepository.save(mission);
    }

    //驾驶舱
    public ResponseEntity<RealTimeMissionVo> getRealtimeMission(Integer missionId) {
        Mission mission = missionRepository.findMissionLessThanId(missionId);
        if (mission == null) {
            mission = missionRepository.findMissionLessThanId(Integer.MAX_VALUE);
        }
        List<MissionDetail> details = missionDetailRepository.findMissionDetailByMissionId(mission.getMissionId());

        RealTimeMissionVo vo = new RealTimeMissionVo();
        int high = 0, mid = 0, low = 0;
        for (MissionDetail detail : details) {
            if(detail.getLevel() == null) {
                continue;
            }
            if("高".equals(detail.getLevel())) {
                high++;
            }else if("中".equals(detail.getLevel())) {
                mid++;
            }else if ("低".equals(detail.getLevel())) {
                low++;
            }
        }
        vo.setHighLevelsCount(high);
        vo.setMidLevelsCount(mid);
        vo.setLowLevelsCount(low);
        vo.setSources(mission.getSiteSum());
        vo.setMissionId(mission.getMissionId());
        vo.setKeywords(mission.getKeywords());
        vo.setDeviceId(mission.getDeviceId());
        vo.setCollectSum(mission.getCollectCount());
        vo.setWarningSum(mission.getWarningNum());
        vo.setProgress(mission.getProgress());
        vo.setMissionSum(details.size());

        return ResponseEntity.ok(vo);
    }


    /**
     * 驾驶舱 最新研判任务
     * @return
     */
    public ResponseEntity<LatestMissionVo> getLatestMission(Integer id) {
        LatestMissionVo vo = new LatestMissionVo();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy年MM月dd日 HH:mm:ss");
        MissionDetail missionDetail = missionRepository.findLatestMission(id);
        if(missionDetail == null) {
            missionDetail = missionRepository.findLatestMission(Integer.MAX_VALUE);
        }

        Mission mission = missionRepository.findMissionByMissionId(missionDetail.getMissionId());
        vo.setMissionId(mission.getMissionId());
        vo.setKeywords(mission.getKeywords());
        vo.setTitle(missionDetail.getTitle());
        vo.setLink(missionDetail.getLink());
        vo.setTextSimilarityRate(missionDetail.getTextSimilarityRate());
        vo.setImageRate(missionDetail.getImageRate());
        vo.setAudioRate(missionDetail.getAudioRate());
        vo.setVideoRate(missionDetail.getVideoRate());
        vo.setOverallRate(missionDetail.getOverallRate());
        vo.setDate(dtf.format(mission.getDate()));
        vo.setWarningGrade(missionDetail.getLevel());
        vo.setSources(missionDetail.getSource());

        return ResponseEntity.ok(vo);
    }

    /**
     * 驾驶舱 预警信息Top5
     * @param limit
     * @return
     */
    public ResponseEntity<List<Mission>> getTopMissionsByWarningNum(Integer limit) {
        List<Object> missions = missionRepository.countMissionByKeywords(limit);
        List<Mission> results = new ArrayList<>();
        for (Object o : missions) {
            Object[] rows = (Object[]) o;
            Mission mission = new Mission();
            mission.setKeywords((String) rows[0]);
            mission.setWarningNum((int) ((long) rows[1]));
            results.add(mission);
        }
        return ResponseEntity.ok(results);
    }

}
