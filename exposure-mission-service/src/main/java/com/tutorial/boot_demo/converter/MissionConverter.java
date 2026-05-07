package com.tutorial.boot_demo.converter;

import com.tutorial.boot_demo.dto.MissionDTO;
import com.tutorial.boot_demo.model.Mission;


public class MissionConverter {
    public static MissionDTO convertMission(Mission mission){
        MissionDTO MissionDto = new MissionDTO();
        MissionDto.setMissionId(mission.getMissionId());
        MissionDto.setKeywords(mission.getKeywords());
        MissionDto.setSite(mission.getSite());
        MissionDto.setCycleTime(mission.getCycleTime());
        MissionDto.setCycleFre(mission.getCycleFre());
        MissionDto.setDescription(mission.getDescription());
        MissionDto.setMissionSum(mission.getMissionSum());
        return MissionDto;
    }
}
