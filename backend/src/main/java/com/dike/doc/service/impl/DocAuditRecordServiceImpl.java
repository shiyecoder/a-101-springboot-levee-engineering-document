package com.dike.doc.service.impl;

import com.dike.doc.common.PageResult;
import com.dike.doc.entity.DocAuditRecord;
import com.dike.doc.mapper.DocAuditRecordMapper;
import com.dike.doc.service.DocAuditRecordService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 文档审核记录服务实现类
 *
 * <p>实现文档审核记录管理的所有业务逻辑，包括：</p>
 * <ul>
 *     <li>新增审核记录</li>
 *     <li>分页查询审核记录列表</li>
 *     <li>查询指定文档的所有审核历史</li>
 * </ul>
 *
 * @author dike
 * @version 1.0
 */
@Service
public class DocAuditRecordServiceImpl implements DocAuditRecordService {

    /** 文档审核记录数据访问对象 */
    @Autowired
    private DocAuditRecordMapper auditRecordMapper;

    /**
     * 新增审核记录
     *
     * @param record 审核记录实体对象
     */
    @Override
    public void add(DocAuditRecord record) {
        auditRecordMapper.insert(record);
    }

    /**
     * 分页查询审核记录列表
     * <p>使用PageHelper插件实现物理分页，支持多条件筛选</p>
     *
     * @param docTitle    文档标题（模糊查询）
     * @param auditStatus 审核状态（精确查询）
     * @param auditBy     审核人用户ID（精确查询）
     * @param pageNum     当前页码
     * @param pageSize    每页条数
     * @return 分页结果
     */
    @Override
    public PageResult<DocAuditRecord> findList(String docTitle, Integer auditStatus, Long auditBy,
                                                int pageNum, int pageSize) {
        /* 使用PageHelper开启分页 */
        PageHelper.startPage(pageNum, pageSize);
        /* 执行带条件的查询 */
        List<DocAuditRecord> list = auditRecordMapper.findList(docTitle, auditStatus, auditBy);
        /* 包装分页信息并返回 */
        PageInfo<DocAuditRecord> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 查询指定文档的所有审核记录
     * <p>用于查看某个文档完整的审核历史轨迹，按时间降序排列</p>
     *
     * @param docId 文档ID
     * @return 该文档的所有审核记录
     */
    @Override
    public List<DocAuditRecord> findByDocId(Long docId) {
        return auditRecordMapper.findByDocId(docId);
    }
}
