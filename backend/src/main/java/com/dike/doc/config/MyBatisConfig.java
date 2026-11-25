package com.dike.doc.config;

import org.springframework.context.annotation.Configuration;

/**
 * MyBatis 配置类
 *
 * <p>该配置类用于自定义MyBatis框架的行为。</p>
 * <p>当前为基础配置，MyBatis的主要配置已在application.yml中完成，包括：</p>
 * <ul>
 *     <li>mapper-locations: Mapper XML文件路径</li>
 *     <li>type-aliases-package: 实体类别名包路径</li>
 *     <li>map-underscore-to-camel-case: 下划线转驼峰映射</li>
 * </ul>
 * <p>如需自定义MyBatis的插件、类型处理器等高级功能，可在此类中进行配置。</p>
 *
 * @author dike
 * @version 1.0
 */
@Configuration
public class MyBatisConfig {

    // 当前使用application.yml中的配置即可满足需求
    // 如需添加自定义TypeHandler、Interceptor等，可在此处通过@Bean方式注册

}
