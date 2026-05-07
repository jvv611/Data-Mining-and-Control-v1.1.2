package com.tutorial.boot_demo.service;

import com.tutorial.boot_demo.model.MissionDetail;
import com.tutorial.boot_demo.dao.MissionDetailRepository;
import com.tutorial.boot_demo.vo.RealTimeMissionDetailVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class MissionDetailService {

    @Autowired
    private MissionDetailRepository missionDetailRepository;

    // 从配置文件中读取基础路径
    @Value("${spring.servlet.multipart.location}")
    private String baseDirectory;

    public String getFullPathResultRouteById(int id) {

        Optional<MissionDetail> missionDetail = Optional.ofNullable(missionDetailRepository.findById(id));

        return missionDetail
                .map(MissionDetail::getResultRoute)
                .map(this::extractPrefix)
                .map(prefix -> formatPathForLinux(baseDirectory + "/" + prefix)) // 使用正斜杠拼接路径
                .orElse(null);
    }

    private String extractPrefix(String resultRoute) {
        // 用逗号分隔，获取第一个路径
        String[] paths = resultRoute.split(",");
        if (paths.length > 0) {
            // 获取第一个路径的父目录路径
            int lastSlashIndex = paths[0].lastIndexOf('/');
            if (lastSlashIndex > 0) {
                return paths[0].substring(0, lastSlashIndex);
            }
        }
        return null; // 如果路径不符合预期格式，返回 null
    }

    private String formatPathForLinux(String path) {
        // 将所有反斜杠 \ 替换为正斜杠 /
        return path.replace("\\", "/");
    }

    public Page<MissionDetail> findWarningDetail(Integer isWarning, Integer isMark, Integer userId, String missionId, String keywords, String source, Pageable pageable,Integer missionType,String warningLevel,String title,Integer isAttention,LocalDateTime startDate,LocalDateTime endDate){
        int offset = pageable.getPageNumber() * pageable.getPageSize();
        int limit = pageable.getPageSize();
        List<MissionDetail> missionDetails = missionDetailRepository.findMissionDetailsByParams(isWarning, isMark, userId, missionId, keywords, source, limit, offset,missionType,warningLevel,title,isAttention,startDate,endDate);
        long total = missionDetailRepository.countByParams(isWarning, isMark, userId, missionId, keywords, source,missionType,warningLevel,title,isAttention,startDate,endDate);
        return new PageImpl<>(missionDetails, pageable, total);
    }

    //根据Keywords精确匹配
    public Page<MissionDetail> findWarningDetailByKeywords(Integer isWarning, Integer isMark, Integer userId, String missionId, String keywords, String source, Pageable pageable,Integer missionType,String warningLevel,LocalDateTime startDate,LocalDateTime endDate){
        int offset = pageable.getPageNumber() * pageable.getPageSize();
        int limit = pageable.getPageSize();
        List<MissionDetail> missionDetails = missionDetailRepository.findMissionDetailsByKeywords(isWarning, isMark, userId, missionId, keywords, source, limit, offset,missionType,warningLevel,startDate,endDate);
        long total = missionDetailRepository.countByKeywords(isWarning, isMark, userId, missionId, keywords, source,missionType,warningLevel,startDate,endDate);
        return new PageImpl<>(missionDetails, pageable, total);
    }

    public List<MissionDetail> getMissionDetails(Integer isWarning, Integer isMark, int page, int size) {
        int offset = page * size;
        return missionDetailRepository.findMissionDetailsByIsWarningAndIsMarkWithPagination(isWarning, isMark, size, offset);
    }
    public List<MissionDetail> findWarningDetailByUserIdAndWarningLevel(Integer userId, Integer warningLevel) {
        LocalDateTime startDate = LocalDate.now().minusDays(1).atStartOfDay();
        LocalDateTime endDate = LocalDateTime.now();// 结束时间为当前时间
        if (warningLevel == 0) {
            return missionDetailRepository.findByUserIdAndLevelHeavyAndDateBetween(userId, startDate, endDate);
        } else if (warningLevel == 1) {
            return missionDetailRepository.findByUserIdAndLevelHeavyOrModerateAndDateBetween(userId, startDate, endDate);
        } else {
            return missionDetailRepository.findByUserIdAndLevelHeavyModerateOrLightAndDateBetween(userId, startDate, endDate);
        }
    }


    public boolean updateIsWarningToZero(Integer id) {
        int updatedRows = missionDetailRepository.updateIsWarningToZero(id);
        return updatedRows > 0;
    }
    public boolean updateIsMarkToZero(Integer id) {
        int updatedRows = missionDetailRepository.updateIsMarkToZero(id);
        return updatedRows > 0;
    }

    public boolean updateIsMarkToOne(Integer id) {
        int updatedRows = missionDetailRepository.updateIsMarkToOne(id);
        return updatedRows > 0;
    }
    public ResponseEntity<List<RealTimeMissionDetailVo>> getRealtimeMissionDetails(Integer limit) {
        List<MissionDetail> missionDetailList = missionDetailRepository.findNewestMissionDetailByPage(limit);
        missionDetailList = processMissionDetails(missionDetailList);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy年MM月dd日 HH:mm:ss");
        List<RealTimeMissionDetailVo> results = new ArrayList<>();

        for (MissionDetail missionDetail : missionDetailList) {
            if(missionDetail != null) {
                RealTimeMissionDetailVo vo = new RealTimeMissionDetailVo();
                vo.setKeywords(missionDetail.getKeywords() == null ? "" : missionDetail.getKeywords());
                vo.setTitle(missionDetail.getTitle() == null ? "" : missionDetail.getTitle());
                vo.setWarningValue((int) missionDetail.getOverallRate());
                vo.setDate(dtf.format(missionDetail.getDate()));
                vo.setSource(missionDetail.getSource());
                vo.setLevel(missionDetail.getLevel());
                vo.setLink(missionDetail.getLink());
                results.add(vo);
            }
        }
        return ResponseEntity.ok(results);
    }

    // 根据source查询missionDetail 精确匹配
    public List<MissionDetail> findBykeywords(String source) {
        return missionDetailRepository.findByKeywords(source);
    }

    private List<MissionDetail> processMissionDetails(List<MissionDetail> missionDetails) {
        LocalDateTime now = LocalDateTime.now();

        for (MissionDetail missionDetail : missionDetails) {
            if ("微信公众号".equals(missionDetail.getSource())
                    && missionDetail.getMissionType() != null
                    && missionDetail.getMissionType() == 1) {

                LocalDateTime date = missionDetail.getDate();
                if (date != null && Duration.between(date, now).toHours() >= 24) {
                    String newLink = constructLinkFromResultRoute(missionDetail.getResultRoute());
                    if (newLink != null) {
                        missionDetail.setLink(newLink);
                    }
                }
            }
        }
        return missionDetails;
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
        if (parts.length == 0) {
            return null;
        }

        String firstLevelDir = parts[0];
        return firstLevelDir + "/data.txt";
    }


}
