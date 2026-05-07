package com.tutorial.boot_demo.converter;


import com.tutorial.boot_demo.dto.MissionToDevice;
import com.tutorial.boot_demo.model.Mission;
import com.tutorial.boot_demo.model.Whitelist;
import com.tutorial.boot_demo.service.WhitelistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class MissionToDeviceConverter {

    @Autowired
    private WhitelistService whitelistService;

    public MissionToDevice convertMission(Mission mission) {
        if (mission == null) {
            return null;
        }

        MissionToDevice missionDto = new MissionToDevice();
        missionDto.setMissionId(mission.getMissionId());
        missionDto.setKeywords(mission.getKeywords());
        missionDto.setSite(mission.getSite());
        missionDto.setCycleTime(mission.getCycleTime());
        missionDto.setCycleFre(mission.getCycleFre());
        missionDto.setMissionSum(mission.getMissionSum());
        missionDto.setWarningValue(mission.getWarningValue());
        missionDto.setCollectType(mission.getCollectType());
        missionDto.setFocusType(mission.getFocusType());

        // 拼接Description和Keywords
        String originalDescription = mission.getDescription() != null ? mission.getDescription() : "";
        String keywords = mission.getKeywords();
        String keywordStr = "";
        if (keywords != null && !keywords.isEmpty()) {
            keywordStr = String.join(", ", keywords);
        }
        // 处理拼接后的格式
        String combinedDescription;
        if (!keywordStr.isEmpty()) {
            combinedDescription = originalDescription.isEmpty()
                    ? keywordStr
                    : originalDescription + " " + keywordStr;
        } else {
            combinedDescription = originalDescription;
        }
        missionDto.setDescription(combinedDescription);

        List<Whitelist> whitelists = whitelistService.getAllWhitelists();
        String whitelistStr = whitelists.stream()
                .map(w -> {
                    try {
                        return URLDecoder.decode(w.getContent(), StandardCharsets.UTF_8);
                    } catch (IllegalArgumentException e) {
                        // 处理异常，例如返回原始值或记录日志
                        return w.getContent();
                    }
                })
                .collect(Collectors.joining(","));

        missionDto.setWhitelist(whitelistStr);

        return missionDto;
    }
}


