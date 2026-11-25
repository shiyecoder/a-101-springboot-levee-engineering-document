package com.dike.doc.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.util.Date;

/**
 * 文档信息实体类
 * 系统的核心业务实体，存储堤防工程相关文档的完整信息
 * 包括文档基本属性、文件存储信息、审核状态以及关联的项目和分类信息
 * 支持文档上传、审核、下载等全生命周期管理
 */
@Data
public class DocInfo {

    /** 文档ID，主键，自增 */
    private Long id;

    /** 文档标题 */
    private String docTitle;

    /** 文档分类ID，关联doc_category表 */
    private Long categoryId;

    /** 所属工程项目ID，关联dike_project表 */
    private Long projectId;

    /** 所属流域，冗余字段，方便按流域检索 */
    private String riverBasin;

    /** 文档关键词，多个关键词以逗号分隔，用于全文检索 */
    private String keywords;

    /** 文档描述/摘要信息 */
    private String description;

    /** 原始文件名称 */
    private String fileName;

    /** 文件在服务器上的存储路径 */
    private String filePath;

    /** 文件大小（单位：字节） */
    private Long fileSize;

    /** 文件类型/扩展名，如：pdf、docx、xlsx、dwg */
    private String fileType;

    /** 审核状态（0-待审核 1-审核通过 2-审核驳回） */
    private Integer auditStatus;

    /** 审核备注/意见 */
    private String auditRemark;

    /** 审核人用户ID */
    private Long auditBy;

    /** 审核时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date auditTime;

    /** 文档下载次数，用于统计热门文档 */
    private Integer downloadCount;

    /** 上传人用户ID */
    private Long uploadBy;

    /** 创建时间（即上传时间） */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date updateTime;

    // ========== 以下为非数据库字段，用于前端展示 ==========

    /** 文档分类名称（非数据库字段，关联查询时填充） */
    private String categoryName;

    /** 所属工程项目名称（非数据库字段，关联查询时填充） */
    private String projectName;

    /** 上传人姓名（非数据库字段，关联查询时填充） */
    private String uploadByName;

    /** 审核人姓名（非数据库字段，关联查询时填充） */
    private String auditByName;

    /** 智能检索匹配度评分（0-100，仅在智能搜索接口下返回） */
    private Integer relevanceScore;

    /** 智能检索命中字段说明，例如 "标题/关键词/描述" */
    private String matchFields;

    /**
     * 文档语义向量（JSON字符串，512维float数组）
     * 用于语义检索；体积较大，对外不返回，仅服务端内部使用
     */
    @JsonIgnore
    private String embedding;
}
