package com.exposure.crawler.kafka;

import com.exposure.common.kafka.MissionDispatchMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class MissionDispatchListener {

	private static final Logger log = LoggerFactory.getLogger(MissionDispatchListener.class);

	private final JdbcTemplate jdbcTemplate;
	private final ObjectMapper objectMapper = new ObjectMapper();

	public MissionDispatchListener(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	@KafkaListener(
			topics = "${exposure.kafka.topic.dispatch:mission-dispatch}",
			groupId = "${spring.kafka.consumer.group-id:crawler-worker}")
	public void consume(String json) throws Exception {
		MissionDispatchMessage msg = objectMapper.readValue(json, MissionDispatchMessage.class);
		int inserted = jdbcTemplate.update(
				"""
						INSERT INTO xlevon.crawler_idempotent (mission_id, trace_id)
						VALUES (?, ?)
						ON CONFLICT (mission_id, trace_id) DO NOTHING
						""",
				msg.getMissionId(), msg.getTraceId());
		if (inserted == 0) {
			log.info("幂等跳过 missionId={} traceId={}", msg.getMissionId(), msg.getTraceId());
		} else {
			log.info("消费 Mission 下发 missionId={} traceId={} keywords={}",
					msg.getMissionId(), msg.getTraceId(), msg.getKeywords());
		}
	}
}
