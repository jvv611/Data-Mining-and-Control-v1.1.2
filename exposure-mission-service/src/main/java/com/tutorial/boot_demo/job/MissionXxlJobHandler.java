package com.tutorial.boot_demo.job;

import com.tutorial.boot_demo.controller.MissionController;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * XXL-Job 与 MissionController 周期逻辑对接（与 spring 模式互斥）。
 */
@Component
@ConditionalOnProperty(name = "exposure.scheduler.mode", havingValue = "xxl")
public class MissionXxlJobHandler {

	private final MissionController missionController;

	public MissionXxlJobHandler(MissionController missionController) {
		this.missionController = missionController;
	}

	@XxlJob("checkAndSendTasks")
	public void checkAndSendTasks() {
		XxlJobHelper.log("checkAndSendTasks start");
		missionController.checkAndSendTasks();
	}

	@XxlJob("updateProgressForOldMissions")
	public void updateProgressForOldMissions() {
		XxlJobHelper.log("updateProgressForOldMissions start");
		missionController.updateProgressForOldMissions();
	}

	@XxlJob("checkAndSendRestart")
	public void checkAndSendRestart() {
		XxlJobHelper.log("checkAndSendRestart start");
		missionController.checkAndSendRestart();
	}

	@XxlJob("checkAndSendMission")
	public void checkAndSendMission() {
		XxlJobHelper.log("checkAndSendMission start");
		missionController.checkAndSendMission();
	}
}
