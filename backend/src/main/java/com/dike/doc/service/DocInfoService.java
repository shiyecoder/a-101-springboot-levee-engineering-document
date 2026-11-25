package com.dike.doc.service;

import com.dike.doc.common.PageResult;
import com.dike.doc.entity.DocInfo;

import java.util.Map;

/**
 * 文档信息服务接口
 *
 * <p>定义文档信息管理相关的业务方法，是系统的核心业务接口，包括：</p>
 * <ul>
 *     <li>文档的增删改查操作</li>
 *     <li>文档审核功能</li>
 *     <li>文档下载计数</li>
 *     <li>文档统计信息（总数、待审核数、本月新增数）</li>
 *     <li>仪表盘综合统计数据</li>
 * </ul>
 *
 * @author dike
 * @version 1.0
 */
public interface DocInfoService {

    /**
     * 根据ID查询文档信息
     *
     * @param id 文档ID
     * @return 文档实体对象，不存在时返回null
     */
    DocInfo findById(Long id);

    /**
     * 分页查询文档列表
     * <p>支持多条件组合筛选，包括文档标题、分类、所属项目、审核状态、流域、时间范围、上传人等</p>
     *
     * @param docTitle    文档标题（模糊查询，可为null）
     * @param categoryId  文档分类ID（精确查询，可为null）
     * @param projectId   所属工程项目ID（精确查询，可为null）
     * @param auditStatus 审核状态：0-待审核 1-审核通过 2-审核驳回（可为null）
     * @param riverBasin  所属流域（精确查询，可为null）
     * @param startTime   创建时间起始（格式：yyyy-MM-dd，可为null）
     * @param endTime     创建时间截止（格式：yyyy-MM-dd，可为null）
     * @param uploadBy    上传人用户ID（精确查询，可为null）
     * @param pageNum     当前页码（从1开始）
     * @param pageSize    每页显示条数
     * @return 分页结果，包含总记录数和当前页数据列表
     */
    PageResult<DocInfo> findList(String docTitle, Long categoryId, Long projectId,
                                 Integer auditStatus, String riverBasin,
                                 String startTime, String endTime, Long uploadBy,
                                 int pageNum, int pageSize);

    /**
     * 新增文档
     *
     * @param docInfo 文档实体对象
     */
    void add(DocInfo docInfo);

    /**
     * 更新文档信息
     *
     * @param docInfo 文档实体对象
     */
    void update(DocInfo docInfo);

    /**
     * 删除文档
     *
     * @param id 文档ID
     */
    void delete(Long id);

    /**
     * 审核文档
     * <p>执行以下操作：</p>
     * <ul>
     *     <li>更新文档的审核状态、审核备注、审核人和审核时间</li>
     *     <li>插入一条审核记录到审核记录表</li>
     * </ul>
     *
     * @param docId       文档ID
     * @param auditStatus 审核状态（1-通过 2-驳回）
     * @param auditRemark 审核备注/意见
     * @param auditBy     审核人用户ID
     */
    void audit(Long docId, Integer auditStatus, String auditRemark, Long auditBy);

    /**
     * 增加文档下载次数
     * <p>每次文档被下载时调用，将下载计数加1</p>
     *
     * @param id 文档ID
     */
    void incrementDownloadCount(Long id);

    /**
     * 统计文档总数
     *
     * @return 系统中的文档总数
     */
    int countTotal();

    /**
     * 统计待审核文档数量
     * <p>统计审核状态为0（待审核）的文档数量</p>
     *
     * @return 待审核文档数量
     */
    int countPending();

    /**
     * 统计本月新增文档数量
     *
     * @return 本月新增的文档数量
     */
    int countThisMonth();

    /**
     * 获取仪表盘综合统计数据
     * <p>返回系统的各项统计数据，用于首页仪表盘展示，包含：</p>
     * <ul>
     *     <li>totalDocs - 文档总数</li>
     *     <li>totalUsers - 用户总数</li>
     *     <li>pendingDocs - 待审核文档数</li>
     *     <li>monthDocs - 本月新增文档数</li>
     *     <li>categoryStats - 按分类统计文档数量</li>
     *     <li>monthlyTrend - 月度文档新增趋势</li>
     *     <li>auditStatusStats - 按审核状态统计</li>
     *     <li>riverBasinStats - 按流域统计文档数量</li>
     *     <li>fileTypeStats - 按文件类型统计</li>
     *     <li>last7DaysStats - 最近7天文档上传统计</li>
     *     <li>roleStats - 按角色统计用户数量</li>
     * </ul>
     *
     * @return 包含各项统计数据的Map对象
     */
    Map<String, Object> getDashboardStats();

    /**
     * 获取审核员首页统计数据
     * @param userId 审核员用户ID
     * @return 审核维度的统计数据
     */
    Map<String, Object> getAuditorDashboardStats(Long userId);

    /**
     * 获取普通用户首页统计数据
     * @param userId 用户ID
     * @return 用户维度的统计数据
     */
    Map<String, Object> getUserDashboardStats(Long userId);

    /**
     * 智能检索（按相关度排序）
     * <p>对关键词在标题、关键词、描述、文件名、分类、工程、流域等字段进行匹配，
     * 综合计算每条记录的相关度评分（0-100），按评分从高到低返回。</p>
     *
     * @param keyword     检索关键词（必填）
     * @param onlyApproved 是否只返回审核通过文档（普通用户传 true）
     * @param pageNum     页码
     * @param pageSize    每页条数
     * @return 分页结果，每条记录含 relevanceScore 与 matchFields 字段
     */
    PageResult<DocInfo> searchByRelevance(String keyword, boolean onlyApproved,
                                          int pageNum, int pageSize);
}
