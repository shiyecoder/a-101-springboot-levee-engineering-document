package com.dike.doc.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 文档审核记录实体类
 * 用于记录文档每次审核操作的详细信息，形成完整的审核历史轨迹
 * 每当文档被审核（通过或驳回）时，都会生成一条审核记录
 */
@Data
public class DocAuditRecord {

    /** 审核记录ID，主键，自增 */
    private Long id;

    /** 文档ID，关联doc_info表 */
    private Long docId;

    /** 审核状态（1-审核通过 2-审核驳回） */
    private Integer auditStatus;

    /** 审核备注/意见，驳回时必须填写原因 */
    private String auditRemark;

    /** 审核人用户ID */
    private Long auditBy;

    /** 审核时间（即记录创建时间） */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    // ========== 以下为非数据库字段，用于前端展示 ==========

    /** 文档标题（非数据库字段，关联查询时填充） */
    private String docTitle;

    /** 审核人姓名（非数据库字段，关联查询时填充） */
    private String auditByName;
}
