package com.dike.doc;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 堤防工程文档管理系统 - 启动类
 *
 * <p>该类是整个SpringBoot应用程序的入口类。</p>
 * <p>@SpringBootApplication 注解包含了以下三个核心注解：</p>
 * <ul>
 *     <li>@SpringBootConfiguration - 标识这是一个SpringBoot配置类</li>
 *     <li>@EnableAutoConfiguration - 开启自动配置功能</li>
 *     <li>@ComponentScan - 自动扫描当前包及子包下的组件</li>
 * </ul>
 * <p>@MapperScan 注解用于扫描MyBatis的Mapper接口所在的包路径，
 * 将其注册为Spring的Bean，无需在每个Mapper接口上添加@Mapper注解。</p>
 *
 * @author dike
 * @version 1.0
 */
@SpringBootApplication
@MapperScan("com.dike.doc.mapper")  // 扫描Mapper接口所在的包，自动注册为MyBatis的Mapper
public class DikeDocApplication {

    /**
     * 应用程序主入口方法
     *
     * @param args 命令行启动参数
     */
    public static void main(String[] args) {
        // 启动SpringBoot应用
        SpringApplication.run(DikeDocApplication.class, args);
        System.out.println("============================================");
        System.out.println("   堤防工程文档管理系统启动成功！");
        System.out.println("   访问地址：http://localhost:8084");
        System.out.println("============================================");
    }
}
