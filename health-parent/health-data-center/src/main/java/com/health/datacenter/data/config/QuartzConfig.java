package com.health.datacenter.data.config;

import org.quartz.Scheduler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;

import javax.sql.DataSource;
import java.util.Properties;

/**
 * Quartz调度器配置
 * 配置Quartz集群和JobStore
 */
@Configuration
@ConditionalOnClass(name = "org.quartz.Scheduler")
@ConditionalOnProperty(name = "quartz.enabled", havingValue = "true", matchIfMissing = false)
public class QuartzConfig {

    @Value("${quartz.enabled:true}")
    private boolean quartzEnabled;

    @Value("${spring.application.name:health-data-service}")
    private String applicationName;

    /**
     * 配置SchedulerFactoryBean
     */
    @Bean
    public SchedulerFactoryBean schedulerFactoryBean(DataSource dataSource) {
        SchedulerFactoryBean factory = new SchedulerFactoryBean();

        // 配置数据源，用于持久化任务
        factory.setDataSource(dataSource);

        // 配置属性
        Properties props = new Properties();

        // 调度器实例名称
        props.put("org.quartz.scheduler.instanceName", "HealthCDRScheduler");
        // 调度器实例ID，使用AUTO时自动生成
        props.put("org.quartz.scheduler.instanceId", "AUTO");
        // 跳过更新检查
        props.put("org.quartz.scheduler.skipUpdateCheck", "true");

        // 线程池配置
        props.put("org.quartz.threadPool.class", "org.quartz.simpl.SimpleThreadPool");
        props.put("org.quartz.threadPool.threadCount", "10");
        props.put("org.quartz.threadPool.threadPriority", "5");
        props.put("org.quartz.threadPool.threadsInheritContextClassLoaderOfInitializingThread", "true");

        // JobStore配置 - 使用JDBC持久化
        props.put("org.quartz.jobStore.class", "org.quartz.impl.jdbcjobstore.JobStoreTX");
        props.put("org.quartz.jobStore.driverDelegateClass", "org.quartz.impl.jdbcjobstore.PostgreSQLDelegate");
        props.put("org.quartz.jobStore.tablePrefix", "QRTZ_");
        props.put("org.quartz.jobStore.isClustered", "true");
        props.put("org.quartz.jobStore.clusterCheckinInterval", "20000");
        props.put("org.quartz.jobStore.maxMisfiresToHandleAtATime", "1");
        props.put("org.quartz.jobStore.misfireThreshold", "60000");
        props.put("org.quartz.jobStore.selectWithLockSQL", "SELECT * FROM {0}LOCKS WHERE SCHED_NAME = {1} AND LOCK_NAME = ? FOR UPDATE");

        // 集群配置
        props.put("org.quartz.jobStore.acquireTriggersWithinLock", "true");

        // 插件配置
        props.put("org.quartz.plugin.triggHistory.class", "org.quartz.plugins.history.LoggingJobHistoryPlugin");
        props.put("org.quartz.plugin.triggHistory.triggerFiredMessage", "Trigger [{1}.{0}] fired job [{6}.{5}] at: {4, date, HH:mm:ss dd-MM-yyyy}");
        props.put("org.quartz.plugin.shutdownhook.class", "org.quartz.plugins.management.ShutdownHookPlugin");
        props.put("org.quartz.plugin.shutdownhook.cleanShutdown", "true");

        factory.setQuartzProperties(props);

        // 设置自动启动
        factory.setAutoStartup(quartzEnabled);

        // 延迟启动，等待应用初始化完成
        factory.setStartupDelay(30);

        return factory;
    }

    /**
     * 获取Scheduler Bean
     */
    @Bean
    public Scheduler scheduler(DataSource dataSource) throws Exception {
        return schedulerFactoryBean(dataSource).getScheduler();
    }
}
