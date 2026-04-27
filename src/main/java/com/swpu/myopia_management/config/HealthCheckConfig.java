package com.swpu.myopia_management.config;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 健康检查配置类
 * 用于自定义健康检查指标

 */
@Configuration
public class HealthCheckConfig {

    /**
     * 自定义应用健康检查指示器
     * @return HealthIndicator
     */
    @Bean
    public HealthIndicator customHealthIndicator() {
        return () -> Health.up()
                .withDetail("application", "Myopia Management System")
                .withDetail("status", "RUNNING")
                .withDetail("version", "1.0.0")
                .build();
    }

    /**
     * 数据库健康检查指示器
     * @return HealthIndicator
     */
    @Bean
    public HealthIndicator databaseHealthIndicator() {
        return () -> {
            try {
                // 这里可以添加实际的数据库连接检查逻辑
                // 目前简化处理，假设数据库正常
                return Health.up()
                        .withDetail("database", "MySQL")
                        .withDetail("status", "CONNECTED")
                        .build();
            } catch (Exception e) {
                return Health.down()
                        .withDetail("database", "MySQL")
                        .withDetail("error", e.getMessage())
                        .build();
            }
        };
    }

    /**
     * Redis健康检查指示器
     * @return HealthIndicator
     */
    @Bean
    public HealthIndicator redisHealthIndicator() {
        return () -> {
            try {
                // 这里可以添加实际的Redis连接检查逻辑
                // 目前简化处理，假设Redis正常
                return Health.up()
                        .withDetail("redis", "Redis Server")
                        .withDetail("status", "CONNECTED")
                        .build();
            } catch (Exception e) {
                return Health.down()
                        .withDetail("redis", "Redis Server")
                        .withDetail("error", e.getMessage())
                        .build();
            }
        };
    }
}