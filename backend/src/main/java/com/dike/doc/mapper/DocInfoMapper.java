package com.dike.doc.mapper;

import com.dike.doc.entity.DocInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 文档信息 Mapper 接口
 * 
 * 该接口定义了文档信息相关的数据库操作方法，
 * 包括文档的增删改查、审核状态更新、下载次数统计以及多维度统计分析。
 * 对应数据库表：doc_info
 * 
 * @author dike
 */
@Mapper
public interface DocInfoMapper {

    /**
     * 根据文档ID查询文档详细信息
     * 关联查询分类名称、项目名称、上传者姓名
     *
     * @param id 文档ID
     * @return 文档实体对象（包含关联信息）
     */
    DocInfo findById(Long id);

    /**
     * 条件查询文档列表
     * 支持多条件组合筛选，关联查询分类名称、项目名称、上传者姓名
     *
     * @param docTitle    文档标题（可选，模糊查询）
     * @param categoryId  分类ID（可选，精确查询）
     * @param projectId   项目ID（可选，精确查询）
     * @param auditStatus 审核状态（可选，精确查询）
     * @param riverBasin  所属流域（可选，精确查询）
     * @param startTime   开始时间（可选，范围查询）
     * @param endTime     结束时间（可选，范围查询）
     * @param uploadBy    上传者ID（可选，精确查询）
     * @return 文档列表
     */
    List<DocInfo> findList(@Param("docTitle") String docTitle,
                           @Param("categoryId") Long categoryId,
                           @Param("projectId") Long projectId,
                           @Param("auditStatus") Integer auditStatus,
                           @Param("riverBasin") String riverBasin,
                           @Param("startTime") String startTime,
                           @Param("endTime") String endTime,
                           @Param("uploadBy") Long uploadBy);

    /**
     * 新增文档
     *
     * @param docInfo 文档实体对象
     * @return 影响行数
     */
    int insert(DocInfo docInfo);

    /**
     * 更新文档信息
     *
     * @param docInfo 文档实体对象
     * @return 影响行数
     */
    int update(DocInfo docInfo);

    /**
     * 根据ID删除文档
     *
     * @param id 文档ID
     * @return 影响行数
     */
    int deleteById(Long id);

    /**
     * 更新文档审核状态
     *
     * @param id          文档ID
     * @param auditStatus 审核状态（0-待审核 1-审核通过 2-审核不通过）
     * @param auditRemark 审核备注
     * @param auditBy     审核人ID
     * @param auditTime   审核时间
     * @return 影响行数
     */
    int updateAuditStatus(@Param("id") Long id,
                          @Param("auditStatus") Integer auditStatus,
                          @Param("auditRemark") String auditRemark,
                          @Param("auditBy") Long auditBy,
                          @Param("auditTime") Date auditTime);

    /**
     * 文档下载次数自增1
     *
     * @param id 文档ID
     * @return 影响行数
     */
    int incrementDownloadCount(Long id);

    /**
     * 统计文档总数
     *
     * @return 文档总数
     */
    int countTotal();

    /**
     * 按审核状态统计文档数量
     *
     * @param auditStatus 审核状态
     * @return 对应状态的文档数量
     */
    int countByAuditStatus(Integer auditStatus);

    /**
     * 统计本月新增文档数量
     *
     * @return 本月文档数量
     */
    int countThisMonth();

    /**
     * 按月统计最近12个月的文档上传趋势
     * 用于仪表盘折线图展示
     *
     * @return 月份及对应文档数量列表
     */
    List<Map<String, Object>> countByMonth();

    /**
     * 按审核状态分组统计文档数量
     * 用于仪表盘饼图展示
     *
     * @return 审核状态及对应数量列表
     */
    List<Map<String, Object>> countByAuditStatusGroup();

    /**
     * 按文件类型分组统计文档数量
     * 用于仪表盘图表展示
     *
     * @return 文件类型及对应数量列表
     */
    List<Map<String, Object>> countByFileType();

    /**
     * 按所属流域分组统计文档数量
     * 用于仪表盘图表展示
     *
     * @return 流域名称及对应文档数量列表
     */
    List<Map<String, Object>> countByRiverBasin();

    /**
     * 统计最近7天每天的文档上传数量
     * 用于仪表盘图表展示
     *
     * @return 日期及对应文档数量列表
     */
    List<Map<String, Object>> countLast7Days();

    /**
     * 统计指定工程下的文档数量
     *
     * @param projectId 工程ID
     * @return 文档数量
     */
    int countByProjectId(Long projectId);

    /* ========== 按用户维度的统计查询（用于角色化首页） ========== */

    int countByUploadBy(@Param("userId") Long userId);

    int countByUploadByAndAuditStatus(@Param("userId") Long userId, @Param("auditStatus") Integer auditStatus);

    List<Map<String, Object>> countLast7DaysByUploadBy(@Param("userId") Long userId);

    List<Map<String, Object>> countByAuditStatusGroupByUser(@Param("userId") Long userId);

    List<DocInfo> findRecentByUploadBy(@Param("userId") Long userId, @Param("limit") int limit);

    List<DocInfo> findRecentPending(@Param("limit") int limit);

    /**
     * 智能检索候选集查询（语义检索）
     * 返回所有（可选审核状态过滤）拥有 embedding 的文档，
     * 由 Service 层按余弦相似度计算相关度并排序
     *
     * @param auditStatus 审核状态过滤（普通用户传1，其他角色传null）
     * @return 候选文档列表（含 embedding 字段）
     */
    List<DocInfo> findAllForSemanticSearch(@Param("auditStatus") Integer auditStatus);

    /**
     * 查询所有缺失 embedding 的文档（用于启动时回填语义向量）
     *
     * @return 尚未生成向量的文档列表
     */
    List<DocInfo> findWithoutEmbedding();

    /**
     * 更新指定文档的 embedding 字段
     *
     * @param id        文档ID
     * @param embedding 序列化后的向量 JSON 字符串
     * @return 影响行数
     */
    int updateEmbedding(@Param("id") Long id, @Param("embedding") String embedding);

    /* ========== 审核员维度的统计查询 ========== */

    int countAuditByUser(@Param("auditBy") Long auditBy);

    int countAuditByUserToday(@Param("auditBy") Long auditBy);

    int countAuditByUserThisMonth(@Param("auditBy") Long auditBy);

    List<Map<String, Object>> countLast7DaysAudit(@Param("auditBy") Long auditBy);
}
