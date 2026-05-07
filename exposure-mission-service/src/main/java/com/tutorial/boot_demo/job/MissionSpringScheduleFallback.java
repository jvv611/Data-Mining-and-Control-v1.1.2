package com.tutorial.boot_demo.job;

import com.tutorial.boot_demo.controller.MissionController;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;

/**
 * 本地开发或未接入 XXL-Job Admin 时，沿用 Spring 定时触发 MissionController 周期逻辑。
 * 生产切换为 xxl 模式：{@code exposure.scheduler.mode=xxl} 并配置 XXL 任务与同名 JobHandler。
 */
@Configuration
@ConditionalOnProperty(name = "exposure.scheduler.mode", havingValue = "spring", matchIfMissing = true)
public class MissionSpringScheduleFallback {

	private final MissionController missionController;

	public MissionSpringScheduleFallback(MissionController missionController) {
		this.missionController = missionController;
	}

	@Scheduled(cron = "0 */5 * * * ?")
	public void checkAndSendTasks() {
		missionController.checkAndSendTasks();
	}

	@Scheduled(cron = "0 */10 * * * *")
	public void updateProgressForOldMissions() {
		missionController.updateProgressForOldMissions();
	}

	@Scheduled(cron = "0 */1 * * * ?")
	public void checkAndSendRestart() {
		missionController.checkAndSendRestart();
	}

	@Scheduled(cron = "0 */1 * * * ?")
	public void checkAndSendMission() {
		missionController.checkAndSendMission();
	}
}
