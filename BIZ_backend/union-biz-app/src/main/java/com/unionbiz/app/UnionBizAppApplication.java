package com.unionbiz.app;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 聚商盈一体化电商系统 - 前台商城模块启动类
 *
 * @author UnionBiz Team
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.unionbiz"})
@MapperScan(basePackages = {"com.unionbiz.service.**.mapper"})
public class UnionBizAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(UnionBizAppApplication.class, args);
        System.out.println("====================================");
        System.out.println("  UnionBiz App 启动成功！            ");
        System.out.println("  API文档: http://localhost:8081/swagger-ui.html");
        System.out.println("====================================");
    }
}