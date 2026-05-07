package com.tutorial.boot_demo.job;

import com.xxl.job.core.executor.impl.XxlJobSpringExecutor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "exposure.scheduler.mode", havingValue = "xxl")
public class XxlJobExecutorConfiguration {

	@Bean
	public XxlJobSpringExecutor xxlJobSpringExecutor(
			@Value("${xxl.job.admin.addresses:http://127.0.0.1:9080/xxl-job-admin}") String adminAddresses,
			@Value("${xxl.job.executor.appname:mission-service}") String appname,
			@Value("${xxl.job.executor.port:9999}") int port) {
		XxlJobSpringExecutor executor = new XxlJobSpringExecutor();
		executor.setAdminAddresses(adminAddresses);
		executor.setAppname(appname);
		executor.setPort(port);
		executor.setLogPath("./logs/xxl-job");
		executor.setLogRetentionDays(7);
		return executor;
	}
}
