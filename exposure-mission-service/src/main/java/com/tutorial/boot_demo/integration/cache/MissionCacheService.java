package com.tutorial.boot_demo.integration.cache;

import com.exposure.common.redis.RedisKeys;
import com.tutorial.boot_demo.dao.MissionRepository;
import com.tutorial.boot_demo.model.Mission;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 任务状态/热点读：空值短 TTL + 随机 TTL，降低穿透与雪崩风险；调度防重可用 dispatch lock。
 */
@Service
public class MissionCacheService {

	private static final String NULL_MARK = "__NULL__";

	@Autowired(required = false)
	private StringRedisTemplate redis;

	@Autowired
	private MissionRepository missionRepository;

	public Optional<Double> getMissionProgressCached(Integer missionId) {
		if (redis == null) {
			return missionRepository.findById(missionId).map(Mission::getProgress);
		}
		String key = RedisKeys.missionState(missionId);
		String v = redis.opsForValue().get(key);
		if (NULL_MARK.equals(v)) {
			return Optional.empty();
		}
		if (v != null) {
			return Optional.of(Double.parseDouble(v));
		}
		Optional<Mission> m = missionRepository.findById(missionId);
		if (m.isEmpty()) {
			int jitter = ThreadLocalRandom.current().nextInt(10);
			redis.opsForValue().set(key, NULL_MARK, Duration.ofSeconds(5 + jitter));
			return Optional.empty();
		}
		double p = m.get().getProgress();
		int ttl = 60 + ThreadLocalRandom.current().nextInt(60);
		redis.opsForValue().set(key, String.valueOf(p), Duration.ofSeconds(ttl));
		return Optional.of(p);
	}

	/** 防重复调度：SETNX + 短 TTL */
	public boolean tryAcquireDispatchLock(Integer missionId, int ttlSeconds) {
		if (redis == null) {
			return true;
		}
		Boolean ok = redis.opsForValue()
				.setIfAbsent(RedisKeys.missionDispatchLock(missionId), "1", Duration.ofSeconds(ttlSeconds));
		return Boolean.TRUE.equals(ok);
	}

	public void invalidateMissionProgress(Integer missionId) {
		if (redis == null) {
			return;
		}
		redis.delete(RedisKeys.missionState(missionId));
	}
}
