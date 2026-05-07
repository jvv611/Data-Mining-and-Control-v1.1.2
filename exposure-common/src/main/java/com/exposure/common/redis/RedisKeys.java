package com.exposure.common.redis;

public final class RedisKeys {

	private RedisKeys() {
	}

	/** 登录后 Token 与主体载荷（JSON） */
	public static String authToken(String tokenHash) {
		return "auth:token:" + tokenHash;
	}

	/** 在线用户最近一次 Token 摘要 */
	public static String authOnline(Long userId) {
		return "auth:online:" + userId;
	}

	public static String missionState(Integer missionId) {
		return "mission:state:" + missionId;
	}

	public static String missionDispatchLock(Integer missionId) {
		return "mission:dispatch:lock:" + missionId;
	}

	public static String dashboardStats(String scope) {
		return "dashboard:stats:" + scope;
	}
}
