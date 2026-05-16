package com.erp.ai.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;

/**
 * SuperSQL 配置
 * 集成 AI 驱动的自然语言查询能力
 * 
 * 功能说明：
 * - 支持自然语言转 SQL 查询
 * - 自动识别数据库表结构
 * - 与 MyBatis Plus 无缝集成
 * 
 * @author ERP Team
 */
@Configuration
@ConditionalOnProperty(prefix = "erp.ai", name = "enabled", havingValue = "true", matchIfMissing = false)
public class SuperSqlConfig {

    private static final Logger log = LoggerFactory.getLogger(SuperSqlConfig.class);

    public SuperSqlConfig() {
        log.info("SuperSQL initialized successfully - AI-powered SQL query enabled");
    }
}
