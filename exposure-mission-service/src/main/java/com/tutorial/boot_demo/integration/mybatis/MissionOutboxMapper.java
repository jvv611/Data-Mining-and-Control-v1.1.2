package com.tutorial.boot_demo.integration.mybatis;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MissionOutboxMapper {

	@Insert("""
			INSERT INTO xlevon.mission_kafka_outbox (mission_id, trace_id, keywords, site)
			VALUES (#{missionId}, #{traceId}, #{keywords}, #{site})
			ON CONFLICT (trace_id) DO NOTHING
			""")
	int insertOutbox(@Param("missionId") Integer missionId,
			@Param("traceId") String traceId,
			@Param("keywords") String keywords,
			@Param("site") String site);
}
