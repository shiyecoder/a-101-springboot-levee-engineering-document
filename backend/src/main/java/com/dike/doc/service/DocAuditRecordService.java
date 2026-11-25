package com.dike.doc.service;

import com.dike.doc.common.PageResult;
import com.dike.doc.entity.DocAuditRecord;

import java.util.List;

/**
 * 文档审核记录服务接口
 *
 * <p>定义文档审核记录管理相关的业务方法，包括：</p>
 * <ul>
 *     <li>新增审核记录</li>
 *     <li>分页查询审核记录列表</li>
 *     <li>查询指定文档的所有审核记录</li>
 * </ul>
 *
 * @author dike
 * @version 1.0
 */
public interface DocAuditRecordService {

    /**
     * 新增审核记录
     *
     * @param record 审核记录实体对象
     */
    void add(DocAuditRecord record);

    /**
     * 分页查询审核记录列表
     * <p>支持根据文档标题、审核状态、审核人进行条件筛选</p>
     *
     * @param docTitle    文档标题（模糊查询，可为null）
     * @param auditStatus 审核状态（精确查询，可为null）
     * @param auditBy     审核人用户ID（精确查询，可为null）
     * @param pageNum     当前页码（从1开始）
     * @param pageSize    每页显示条数
     * @return 分页结果，包含总记录数和当前页数据列表
     */
    PageResult<DocAuditRecord> findList(String docTitle, Integer auditStatus, Long auditBy,
                                         int pageNum, int pageSize);

    /**
     * 查询指定文档的所有审核记录
     * <p>用于查看某个文档的完整审核历史</p>
     *
     * @param docId 文档ID
     * @return 该文档的所有审核记录列表，按时间降序排列
     */
    List<DocAuditRecord> findByDocId(Long docId);
}
