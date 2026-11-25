package com.dike.doc.mapper;

import com.dike.doc.entity.DocAuditRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 文档审核记录 Mapper 接口
 * 
 * 该接口定义了文档审核记录相关的数据库操作方法，
 * 包括审核记录的新增和查询功能。
 * 对应数据库表：doc_audit_record
 * 
 * @author dike
 */
@Mapper
public interface DocAuditRecordMapper {

    /**
     * 新增文档审核记录
     *
     * @param record 审核记录实体
     * @return 影响行数
     */
    int insert(DocAuditRecord record);

    /**
     * 条件查询审核记录列表
     * 关联查询文档标题和审核人姓名
     *
     * @param docTitle    文档标题（可选，模糊查询）
     * @param auditStatus 审核状态（可选，精确查询）
     * @param auditBy     审核人ID（可选，精确查询）
     * @return 审核记录列表
     */
    List<DocAuditRecord> findList(@Param("docTitle") String docTitle,
                                  @Param("auditStatus") Integer auditStatus,
                                  @Param("auditBy") Long auditBy);

    /**
     * 根据文档ID查询所有审核记录
     * 用于查看某个文档的完整审核历史
     *
     * @param docId 文档ID
     * @return 该文档的审核记录列表
     */
    List<DocAuditRecord> findByDocId(Long docId);
}
