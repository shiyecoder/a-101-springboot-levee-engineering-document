package com.dike.doc.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 文档下载记录实体类
 * 记录每一次文档下载行为，用于：
 *   1. 普通用户首页展示「我的下载记录」
 *   2. 文档热度统计（与download_count互为补充）
 */
@Data
public class DocDownloadRecord {

    /** 主键ID，自增 */
    private Long id;

    /** 文档ID，关联doc_info表 */
    private Long docId;

    /** 下载用户ID */
    private Long userId;

    /** 下载用户名（冗余字段，便于历史记录展示） */
    private String username;

    /** 客户端IP地址 */
    private String ip;

    /** 下载时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    // ========== 以下为非数据库字段，用于前端展示 ==========

    /** 文档标题（关联查询填充） */
    private String docTitle;

    /** 文档分类名（关联查询填充） */
    private String categoryName;

    /** 文档所在流域（关联查询填充） */
    private String riverBasin;

    /** 文件类型（关联查询填充） */
    private String fileType;

    /** 文件大小（关联查询填充，单位：字节） */
    private Long fileSize;

    /** 关联工程名（关联查询填充） */
    private String projectName;
}
