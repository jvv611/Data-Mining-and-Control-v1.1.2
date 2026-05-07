package com.tutorial.boot_demo.integration.kafka;

import com.exposure.common.kafka.MissionDispatchMessage;
import com.tutorial.boot_demo.integration.mybatis.MissionOutboxMapper;
import com.tutorial.boot_demo.model.Mission;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class MissionKafkaDispatchService {

	private final ObjectProvider<KafkaTemplate<String, MissionDispatchMessage>> kafkaTemplate;
	private final ObjectProvider<MissionOutboxMapper> outboxMapper;

	@Value("${exposure.kafka.dispatch-enabled:false}")
	private boolean dispatchEnabled;

	@Value("${exposure.kafka.topic.dispatch:mission-dispatch}")
	private String topic;

	public MissionKafkaDispatchService(
			ObjectProvider<KafkaTemplate<String, MissionDispatchMessage>> kafkaTemplate,
			ObjectProvider<MissionOutboxMapper> outboxMapper) {
		this.kafkaTemplate = kafkaTemplate;
		this.outboxMapper = outboxMapper;
	}

	public void maybeDispatch(Mission mission, boolean publishSocketOk) {
		if (!dispatchEnabled || mission == null || mission.getMissionId() == null) {
			return;
		}
		KafkaTemplate<String, MissionDispatchMessage> kt = kafkaTemplate.getIfAvailable();
		if (kt == null) {
			return;
		}
		String traceId = UUID.randomUUID().toString();
		MissionDispatchMessage msg = new MissionDispatchMessage(
				mission.getMissionId(),
				traceId,
				System.currentTimeMillis(),
				mission.getKeywords(),
				mission.getSite());
		kt.send(topic, String.valueOf(mission.getMissionId()), msg);
		MissionOutboxMapper mapper = outboxMapper.getIfAvailable();
		if (mapper != null) {
			try {
				mapper.insertOutbox(mission.getMissionId(), traceId, mission.getKeywords(), mission.getSite());
			} catch (Exception ignored) {
				// 表未创建或 Flyway 未启用时忽略
			}
		}
	}
}
