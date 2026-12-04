package com.gec.bookwiki;

import org.mybatis.spring.annotation.MapperScan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.gec.bookwiki.mapper")
@EnableScheduling // 启动定时任务
@EnableAsync // 启动异步任务
public class BookWikiApplication {
    private static final Logger LOG = LoggerFactory.getLogger(BookWikiApplication.class);
    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(BookWikiApplication.class);
        ConfigurableEnvironment env = app.run(args).getEnvironment();
        LOG.info("项目启动成功!");
        LOG.info("地址:\thttp://127.0.0.1:{}",env.getProperty("server.port"));
    }
}
