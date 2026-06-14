package com.unionbiz.admin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 聚商盈一体化电商系统 - 后台管理模块启动类
 *
 * @author UnionBiz Team
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.unionbiz"})
@MapperScan(basePackages = {"com.unionbiz.service.**.mapper"})
@EnableScheduling
public class UnionBizAdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(UnionBizAdminApplication.class, args);
        System.out.println("====================================");
        System.out.println("  UnionBiz Admin 启动成功！         ");
        System.out.println("  API文档: http://localhost:8080/swagger-ui.html");
        System.out.println("====================================");
    }
}