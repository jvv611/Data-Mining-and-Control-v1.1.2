package com.tutorial.boot_demo.service;

import com.tutorial.boot_demo.dao.MissionRepository;
import com.tutorial.boot_demo.model.Mission;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MissionTemplateService {
    private static final Logger logger = LoggerFactory.getLogger(MissionTemplateService.class);

    @Autowired
    private MissionRepository missionRepository;

    //新
//    public Page<Mission> searchMissionTemplate(Integer userId, Pageable pageable) {
//        int offset = pageable.getPageNumber() * pageable.getPageSize();
//        int limit = pageable.getPageSize();
//        List<Mission> missions = missionRepository.findMissionsByIsTemplate(1, userId, limit, offset);
//        long total = missionRepository.countByIsTemplate(1, userId);
//        return new PageImpl<>(missions, pageable, total);
//    }

    public Page<Mission> searchMissionTemplate(Integer userId, String keywords, String description, String name, Pageable pageable) {
        int offset = pageable.getPageNumber() * pageable.getPageSize();
        int limit = pageable.getPageSize();
        List<Mission> missions = missionRepository.findMissionsByIsTemplate(1, userId, keywords, description, name, limit, offset);
        long total = missionRepository.countByIsTemplate(1, userId, keywords, description, name);
        return new PageImpl<>(missions, pageable, total);
    }

    //旧
    public List<Mission> searchMissionTemplate() {
        return missionRepository.findMissionsByIsTemplate(1);
    }

    public List<Mission> searchMissionTemplateByUserId(Long userId) {
        return missionRepository.findMissionsByIsTemplateAndUserId(1, Math.toIntExact(userId));
    }


    public void deleteMissionTemplate(Integer missionId) {
        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new RuntimeException("Mission not found with id " + missionId));

        mission.setIsTemplate(0); // 将 isTemplate 字段设置为 0
        missionRepository.save(mission);
    }
}

