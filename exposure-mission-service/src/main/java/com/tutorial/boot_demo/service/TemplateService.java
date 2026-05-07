package com.tutorial.boot_demo.service;

import com.tutorial.boot_demo.dao.TemplateRepository;
import com.tutorial.boot_demo.model.Mission;
import com.tutorial.boot_demo.model.Template;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TemplateService {
    @Autowired
    private TemplateRepository templateRepository;

    public Template createTemplate(Template template) {
        // 保存模板到数据库
        return templateRepository.save(template);
    }

    public Template getTemplate(Integer missionId) {
        // 保存模板到数据库
        return templateRepository.findTemplateByMissionId(missionId);
    }

    public boolean deleteMissionById(Integer missionId) {
        Optional<Template> mission = templateRepository.findById(missionId);

        // 检查任务是否存在
        if (mission.isPresent()) {
            // 删除任务，级联删除相关的 MissionProgress 和 MissionDetail
            templateRepository.deleteById(missionId);
            return true;
        } else {
            return false;
        }
    }

    public Template createTemplateFromMission(Mission mission,Integer tFre,Integer tCycle) {
        Template template = new Template();

        // 设置 Template 的属性值，从 Mission 中获取
        //template.setMissionId(mission.getMissionId());
        template.setKeywords(mission.getKeywords());
        template.setSite(mission.getSite());
        template.setCycleTime(tCycle);
        template.setCycleFre(tFre);
        template.setDescription(mission.getDescription());
        template.setName(mission.getName());
        template.setCollectType(mission.getCollectType());
        template.setDeviceType(mission.getDeviceType());
        template.setDeviceId(null);
        template.setIsTemplate(mission.getIsTemplate());
        template.setProgress(mission.getProgress());
        template.setMissionSum(mission.getMissionSum());
        template.setWarningNum(mission.getWarningNum());
        template.setCollectCount(mission.getCollectCount());
        template.setWarningValue(mission.getWarningValue());
        template.setIsAttention(mission.getIsAttention());
        template.setFileRoute(mission.getFileRoute());
        template.setSent(mission.isSent());
        template.setSiteSum(mission.getSiteSum());
        template.setUser(mission.getUser());
        template.setDate(mission.getDate());
        template.setDate(mission.getDate());
        template.setFocusType(mission.getFocusType());

        return template;
    }

    public Page<Template> searchMissionTemplate(Integer userId, String keywords, String description, String name, Pageable pageable) {
        int offset = pageable.getPageNumber() * pageable.getPageSize();
        int limit = pageable.getPageSize();
        List<Template> missions = templateRepository.findMissionsByIsTemplate(1, userId, keywords, description, name, limit, offset);
        long total = templateRepository.countByIsTemplate(1, userId, keywords, description, name);
        return new PageImpl<>(missions, pageable, total);
    }


}
