package com.dike.doc.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 系统操作日志实体类
 * 用于记录用户在系统中的关键操作行为，便于安全审计和问题追踪
 * 记录内容包括：操作人、操作类型、调用方法、请求参数、访问IP等
 */
@Data
public class SysLog {

    /** 日志ID，主键，自增 */
    private Long id;

    /** 操作用户ID */
    private Long userId;

    /** 操作用户名 */
    private String username;

    /** 操作描述，如：用户登录、上传文档、审核文档、删除工程 */
    private String operation;

    /** 请求方法名，如：com.dike.doc.controller.DocController.upload */
    private String method;

    /** 请求参数（JSON格式存储） */
    private String params;

    /** 操作者IP地址 */
    private String ip;

    /** 操作时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;
}
