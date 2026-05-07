package com.exposure.common.kafka;

import java.io.Serializable;

/**
 * Mission 下发至 Kafka 的载荷（由 mission-service 生产、crawler-worker 消费）。
 */
public class MissionDispatchMessage implements Serializable {

	private Integer missionId;
	private String traceId;
	private long dispatchAt;
	private String keywords;
	private String site;

	public MissionDispatchMessage() {
	}

	public MissionDispatchMessage(Integer missionId, String traceId, long dispatchAt, String keywords, String site) {
		this.missionId = missionId;
		this.traceId = traceId;
		this.dispatchAt = dispatchAt;
		this.keywords = keywords;
		this.site = site;
	}

	public Integer getMissionId() {
		return missionId;
	}

	public void setMissionId(Integer missionId) {
		this.missionId = missionId;
	}

	public String getTraceId() {
		return traceId;
	}

	public void setTraceId(String traceId) {
		this.traceId = traceId;
	}

	public long getDispatchAt() {
		return dispatchAt;
	}

	public void setDispatchAt(long dispatchAt) {
		this.dispatchAt = dispatchAt;
	}

	public String getKeywords() {
		return keywords;
	}

	public void setKeywords(String keywords) {
		this.keywords = keywords;
	}

	public String getSite() {
		return site;
	}

	public void setSite(String site) {
		this.site = site;
	}
}
