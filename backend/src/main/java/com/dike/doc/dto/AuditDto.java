package com.dike.doc.dto;

import lombok.Data;

/**
 * 文档审核请求数据传输对象
 * 用于接收审核人员对文档进行审核操作时提交的数据
 * 包括要审核的文档ID、审核结果和审核意见
 */
@Data
public class AuditDto {

    /** 要审核的文档ID */
    private Long docId;

    /** 审核状态（1-审核通过 2-审核驳回） */
    private Integer auditStatus;

    /** 审核备注/意见，驳回时建议填写驳回原因 */
    private String auditRemark;
}
