package com.dike.doc.service.impl;

import com.dike.doc.common.PageResult;
import com.dike.doc.entity.DocAuditRecord;
import com.dike.doc.entity.DocInfo;
import com.dike.doc.mapper.DocAuditRecordMapper;
import com.dike.doc.mapper.DocCategoryMapper;
import com.dike.doc.mapper.DocDownloadRecordMapper;
import com.dike.doc.mapper.DocInfoMapper;
import com.dike.doc.mapper.SysUserMapper;
import com.dike.doc.service.DocInfoService;
import com.dike.doc.service.EmbeddingService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import org.springframework.beans.factory.annotation.Value;

import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 文档信息服务实现类
 *
 * <p>系统的核心业务服务实现，负责文档全生命周期管理，包括：</p>
 * <ul>
 *     <li>文档的增删改查（CRUD）</li>
 *     <li>文档审核流程（审核通过/驳回，同时记录审核历史）</li>
 *     <li>文档下载计数</li>
 *     <li>多维度文档统计（总数、待审核数、本月新增数等）</li>
 *     <li>仪表盘综合数据统计</li>
 * </ul>
 *
 * @author dike
 * @version 1.0
 */
@Service
public class DocInfoServiceImpl implements DocInfoService {

    private static final Logger log = LoggerFactory.getLogger(DocInfoServiceImpl.class);

    /** 文档信息数据访问对象 */
    @Autowired
    private DocInfoMapper docInfoMapper;

    /** 文档审核记录数据访问对象 */
    @Autowired
    private DocAuditRecordMapper auditRecordMapper;

    /** 用户数据访问对象（用于仪表盘统计用户总数） */
    @Autowired
    private SysUserMapper userMapper;

    /** 文档分类数据访问对象（用于仪表盘分类统计） */
    @Autowired
    private DocCategoryMapper categoryMapper;

    /** 文档下载记录数据访问对象（用于普通用户首页统计） */
    @Autowired
    private DocDownloadRecordMapper downloadRecordMapper;

    /** 语义嵌入服务（用于智能检索） */
    @Autowired
    private EmbeddingService embeddingService;

    /** 文件上传根路径 */
    @Value("${file.upload.path}")
    private String uploadPath;

    /**
     * 根据ID查询文档信息
     *
     * @param id 文档ID
     * @return 文档实体对象
     */
    @Override
    public DocInfo findById(Long id) {
        return docInfoMapper.findById(id);
    }

    /**
     * 分页查询文档列表
     * <p>使用PageHelper插件实现物理分页，支持多条件组合筛选</p>
     *
     * @param docTitle    文档标题（模糊查询）
     * @param categoryId  分类ID（精确查询）
     * @param projectId   项目ID（精确查询）
     * @param auditStatus 审核状态（精确查询）
     * @param riverBasin  所属流域（精确查询）
     * @param startTime   起始时间
     * @param endTime     截止时间
     * @param uploadBy    上传人ID（精确查询）
     * @param pageNum     当前页码
     * @param pageSize    每页条数
     * @return 分页结果
     */
    @Override
    public PageResult<DocInfo> findList(String docTitle, Long categoryId, Long projectId,
                                         Integer auditStatus, String riverBasin,
                                         String startTime, String endTime, Long uploadBy,
                                         int pageNum, int pageSize) {
        /* 使用PageHelper开启分页 */
        PageHelper.startPage(pageNum, pageSize);
        /* 执行带条件的多表关联查询 */
        List<DocInfo> list = docInfoMapper.findList(docTitle, categoryId, projectId,
                auditStatus, riverBasin, startTime, endTime, uploadBy);
        /* 包装分页信息并返回 */
        PageInfo<DocInfo> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 新增文档
     *
     * @param docInfo 文档实体对象
     */
    @Override
    public void add(DocInfo docInfo) {
        docInfoMapper.insert(docInfo);
        // 计算并写入语义向量（失败不影响主流程，只记录日志）
        regenerateEmbedding(docInfo.getId());
    }

    /**
     * 更新文档信息
     *
     * @param docInfo 文档实体对象
     */
    @Override
    public void update(DocInfo docInfo) {
        docInfoMapper.update(docInfo);
        // 标题/关键词/描述等任何字段变化都可能影响语义，统一重算
        regenerateEmbedding(docInfo.getId());
    }

    /**
     * 删除文档
     *
     * @param id 文档ID
     */
    @Override
    public void delete(Long id) {
        DocInfo docInfo = docInfoMapper.findById(id);
        if (docInfo != null && docInfo.getFilePath() != null) {
            File file = new File(uploadPath + docInfo.getFilePath());
            if (file.exists()) {
                file.delete();
            }
        }
        docInfoMapper.deleteById(id);
    }

    /**
     * 审核文档
     * <p>处理流程：</p>
     * <ol>
     *     <li>更新doc_info表中的审核状态、审核备注、审核人和审核时间</li>
     *     <li>向doc_audit_record表插入一条审核记录，形成审核轨迹</li>
     * </ol>
     *
     * @param docId       文档ID
     * @param auditStatus 审核状态（1-通过 2-驳回）
     * @param auditRemark 审核备注
     * @param auditBy     审核人用户ID
     */
    @Override
    public void audit(Long docId, Integer auditStatus, String auditRemark, Long auditBy) {
        /* 更新文档的审核相关字段 */
        docInfoMapper.updateAuditStatus(docId, auditStatus, auditRemark, auditBy, new Date());

        /* 插入审核记录，形成完整的审核历史轨迹 */
        DocAuditRecord record = new DocAuditRecord();
        record.setDocId(docId);
        record.setAuditStatus(auditStatus);
        record.setAuditRemark(auditRemark);
        record.setAuditBy(auditBy);
        record.setCreateTime(new Date());
        auditRecordMapper.insert(record);
    }

    /**
     * 增加文档下载次数
     * <p>文档每被下载一次，downloadCount字段加1</p>
     *
     * @param id 文档ID
     */
    @Override
    public void incrementDownloadCount(Long id) {
        docInfoMapper.incrementDownloadCount(id);
    }

    /**
     * 统计文档总数
     *
     * @return 系统中的文档总数
     */
    @Override
    public int countTotal() {
        return docInfoMapper.countTotal();
    }

    /**
     * 统计待审核文档数量（auditStatus=0）
     *
     * @return 待审核文档数量
     */
    @Override
    public int countPending() {
        return docInfoMapper.countByAuditStatus(0);
    }

    /**
     * 统计本月新增文档数量
     *
     * @return 本月新增文档数量
     */
    @Override
    public int countThisMonth() {
        return docInfoMapper.countThisMonth();
    }

    /**
     * 获取仪表盘综合统计数据
     * <p>汇总系统各模块的统计数据，包括：</p>
     * <ul>
     *     <li>totalDocs - 文档总数</li>
     *     <li>totalUsers - 用户总数（通过userMapper获取）</li>
     *     <li>pendingDocs - 待审核文档数</li>
     *     <li>monthDocs - 本月新增文档数</li>
     *     <li>categoryStats - 按分类统计文档数量</li>
     *     <li>monthlyTrend - 月度文档新增趋势数据</li>
     *     <li>auditStatusStats - 按审核状态统计文档分布</li>
     *     <li>riverBasinStats - 按流域统计文档数量</li>
     *     <li>fileTypeStats - 按文件类型统计文档数量</li>
     *     <li>last7DaysStats - 最近7天每日文档上传统计</li>
     *     <li>roleStats - 按角色统计用户数量</li>
     * </ul>
     *
     * @return 包含各项统计数据的Map对象
     */
    @Override
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        /* 基础统计数据 */
        stats.put("totalDocs", docInfoMapper.countTotal());
        stats.put("totalUsers", userMapper.countTotal());
        stats.put("pendingDocs", docInfoMapper.countByAuditStatus(0));
        stats.put("monthDocs", docInfoMapper.countThisMonth());

        /* 按分类统计文档数量 */
        stats.put("categoryStats", categoryMapper.countByCategory());

        /* 月度文档新增趋势（近12个月） */
        stats.put("monthlyTrend", docInfoMapper.countByMonth());

        /* 按审核状态统计文档分布 */
        stats.put("auditStatusStats", docInfoMapper.countByAuditStatusGroup());

        /* 按流域统计文档数量 */
        stats.put("riverBasinStats", docInfoMapper.countByRiverBasin());

        /* 按文件类型统计文档数量 */
        stats.put("fileTypeStats", docInfoMapper.countByFileType());

        /* 最近7天每日文档上传统计 */
        stats.put("last7DaysStats", docInfoMapper.countLast7Days());

        /* 按角色统计用户数量 */
        stats.put("roleStats", userMapper.countByRole());

        return stats;
    }

    @Override
    public Map<String, Object> getAuditorDashboardStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("pendingDocs", docInfoMapper.countByAuditStatus(0));
        stats.put("todayAudit", docInfoMapper.countAuditByUserToday(userId));
        stats.put("monthAudit", docInfoMapper.countAuditByUserThisMonth(userId));
        stats.put("totalAudit", docInfoMapper.countAuditByUser(userId));
        stats.put("pendingList", docInfoMapper.findRecentPending(10));
        stats.put("auditStatusStats", docInfoMapper.countByAuditStatusGroup());
        stats.put("last7DaysAudit", docInfoMapper.countLast7DaysAudit(userId));
        return stats;
    }

    @Override
    public Map<String, Object> getUserDashboardStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();

        // 普通用户：以"检索 + 下载"为核心 —— 突出系统资源规模与个人下载情况
        // 系统侧统计（让普通用户感受系统的资源规模）
        stats.put("totalDocs", docInfoMapper.countByAuditStatus(1));        // 已通过的文档总数
        stats.put("totalBasins", downloadRecordMapper.countDistinctRiverBasin()); // 覆盖流域数
        stats.put("totalCategories", categoryMapper.countAll());            // 文档分类数

        // 个人下载相关统计
        stats.put("myDownloadCount", downloadRecordMapper.countByUserId(userId));        // 我的下载总次数
        stats.put("myDownloadDocs", downloadRecordMapper.countDistinctDocByUserId(userId)); // 我下载过的文档数
        stats.put("myRecentDownloads", downloadRecordMapper.findRecentByUser(userId, 10)); // 最近10条下载记录

        // 浏览推荐（系统级）
        stats.put("hotDocs", downloadRecordMapper.findHotDocs(8));          // 热门下载文档TopN
        stats.put("riverBasinStats", docInfoMapper.countByRiverBasin());    // 各流域文档数
        stats.put("categoryStats", categoryMapper.countByCategory());       // 各分类文档数
        stats.put("fileTypeStats", docInfoMapper.countByFileType());        // 文件类型分布

        // 兼容旧字段（管理员角色roleId=4也复用此接口）
        stats.put("myTotal", docInfoMapper.countByUploadBy(userId));
        stats.put("myPending", docInfoMapper.countByUploadByAndAuditStatus(userId, 0));
        stats.put("myApproved", docInfoMapper.countByUploadByAndAuditStatus(userId, 1));
        stats.put("myRejected", docInfoMapper.countByUploadByAndAuditStatus(userId, 2));
        stats.put("recentDocs", docInfoMapper.findRecentByUploadBy(userId, 10));
        stats.put("myAuditStatusStats", docInfoMapper.countByAuditStatusGroupByUser(userId));
        stats.put("myLast7Days", docInfoMapper.countLast7DaysByUploadBy(userId));

        return stats;
    }

    /* ==================== 智能检索（语义检索：BGE-small-zh-v1.5 + 余弦相似度） ==================== */

    /**
     * 综合相关度阈值（[0,1]）：余弦相似度叠加字面命中加权后，低于该值的文档不返回。
     * 之前 0.30 太宽松导致"凡是河流类的都召回"，提高到 0.45 让结果更聚焦。
     */
    private static final double MIN_RELEVANCE = 0.45;

    /**
     * 字面命中加权系数（命中越关键的字段，越能提升排序）
     * 用于解决纯语义对"永定河""黄河"这类特定实体名识别不够精准的问题。
     */
    private static final double BOOST_TITLE   = 0.20;  // 标题命中
    private static final double BOOST_KEYWORD = 0.15;  // 关键词字段命中
    private static final double BOOST_PROJECT = 0.18;  // 工程名命中
    private static final double BOOST_BASIN   = 0.18;  // 流域命中
    private static final double BOOST_CATEGORY= 0.05;  // 分类命中
    private static final double BOOST_DESC    = 0.03;  // 描述命中

    /**
     * 拼接用于生成文档语义向量的文本（标题/关键词/描述/分类/工程/流域）。
     * 标题与关键词重复一次以加大其权重。
     */
    private String buildEmbeddingText(DocInfo d) {
        StringBuilder sb = new StringBuilder();
        if (d.getDocTitle() != null && !d.getDocTitle().isEmpty()) {
            sb.append(d.getDocTitle()).append("。").append(d.getDocTitle()).append("。");
        }
        if (d.getKeywords() != null && !d.getKeywords().isEmpty()) {
            sb.append("关键词：").append(d.getKeywords()).append("。");
        }
        if (d.getCategoryName() != null && !d.getCategoryName().isEmpty()) {
            sb.append("分类：").append(d.getCategoryName()).append("。");
        }
        if (d.getProjectName() != null && !d.getProjectName().isEmpty()) {
            sb.append("所属工程：").append(d.getProjectName()).append("。");
        }
        if (d.getRiverBasin() != null && !d.getRiverBasin().isEmpty()) {
            sb.append("流域：").append(d.getRiverBasin()).append("。");
        }
        if (d.getDescription() != null && !d.getDescription().isEmpty()) {
            sb.append(d.getDescription());
        }
        return sb.toString();
    }

    /**
     * 重新计算并保存指定文档的语义向量
     */
    private void regenerateEmbedding(Long docId) {
        if (docId == null) return;
        try {
            DocInfo d = docInfoMapper.findById(docId);
            if (d == null) return;
            String text = buildEmbeddingText(d);
            if (text.isEmpty()) return;
            float[] vec = embeddingService.embed(text);
            String json = embeddingService.toJson(vec);
            if (json != null) {
                docInfoMapper.updateEmbedding(docId, json);
            }
        } catch (Exception e) {
            log.warn("[语义检索] 文档 {} 生成 embedding 失败：{}", docId, e.getMessage());
        }
    }

    /**
     * 应用启动后异步回填所有缺失 embedding 的历史文档。
     * 使用 ApplicationReadyEvent 确保 Spring 上下文完全就绪；放在新线程避免阻塞启动。
     */
    @EventListener(ApplicationReadyEvent.class)
    public void backfillEmbeddings() {
        new Thread(() -> {
            try {
                List<DocInfo> docs = docInfoMapper.findWithoutEmbedding();
                if (docs == null || docs.isEmpty()) {
                    log.info("[语义检索] 无需回填，所有文档均已具备语义向量。");
                    return;
                }
                log.info("[语义检索] 开始回填 {} 条文档的语义向量 ...", docs.size());
                int ok = 0, fail = 0;
                for (DocInfo d : docs) {
                    try {
                        String text = buildEmbeddingText(d);
                        if (text.isEmpty()) { fail++; continue; }
                        float[] vec = embeddingService.embed(text);
                        String json = embeddingService.toJson(vec);
                        if (json != null) {
                            docInfoMapper.updateEmbedding(d.getId(), json);
                            ok++;
                        } else {
                            fail++;
                        }
                    } catch (Exception e) {
                        fail++;
                        log.warn("[语义检索] 回填文档 {} 失败：{}", d.getId(), e.getMessage());
                    }
                }
                log.info("[语义检索] 向量回填完成：成功 {} 条，失败 {} 条。", ok, fail);
            } catch (Exception e) {
                log.warn("[语义检索] 向量回填任务异常：{}", e.getMessage());
            }
        }, "embedding-backfill").start();
    }

    /**
     * 智能检索（语义检索 + 字面命中加权的混合检索）
     * <p>核心思路：以余弦相似度做主排序，同时把 query 中提取的术语在
     * 标题/关键词/工程/流域等字段做字面匹配，命中关键字段则给予加权，
     * 最终按"综合分"过滤与排序。</p>
     *
     * <p>这样既保留了语义召回能力（"渗水治理" ↔ "防渗加固"），
     * 也避免了"永定河"被泛化为"任何河流"的问题。</p>
     */
    @Override
    public PageResult<DocInfo> searchByRelevance(String keyword, boolean onlyApproved,
                                                 int pageNum, int pageSize) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return PageResult.of(0L, new ArrayList<>());
        }

        // 1. 把 query 编码为向量
        float[] queryVec;
        try {
            queryVec = embeddingService.embed(keyword);
        } catch (Exception e) {
            log.warn("[语义检索] query 编码失败：{}", e.getMessage());
            return PageResult.of(0L, new ArrayList<>());
        }
        if (queryVec == null) {
            return PageResult.of(0L, new ArrayList<>());
        }

        // 2. 抽取 query 中长度 >= 2 的术语（用于字面命中加权）
        List<String> queryTerms = extractQueryTerms(keyword);

        // 3. 取出所有带 embedding 的候选文档
        Integer auditStatus = onlyApproved ? 1 : null;
        List<DocInfo> candidates = docInfoMapper.findAllForSemanticSearch(auditStatus);
        if (candidates.isEmpty()) {
            return PageResult.of(0L, new ArrayList<>());
        }

        // 4. 计算"语义相似度 + 字面命中加权"，按综合分过滤与排序
        List<DocInfo> scored = new ArrayList<>(candidates.size());
        for (DocInfo d : candidates) {
            float[] docVec = embeddingService.fromJson(d.getEmbedding());
            if (docVec == null) continue;

            double sim = EmbeddingService.cosineSimilarity(queryVec, docVec);

            // 字面命中加权：命中关键字段时显著提升综合分
            double boost = 0.0;
            List<String> hitFields = new ArrayList<>();
            if (!queryTerms.isEmpty()) {
                if (containsAny(d.getDocTitle(), queryTerms))    { boost += BOOST_TITLE;    hitFields.add("标题"); }
                if (containsAny(d.getKeywords(), queryTerms))    { boost += BOOST_KEYWORD;  hitFields.add("关键词"); }
                if (containsAny(d.getProjectName(), queryTerms)) { boost += BOOST_PROJECT;  hitFields.add("工程"); }
                if (containsAny(d.getRiverBasin(), queryTerms))  { boost += BOOST_BASIN;    hitFields.add("流域"); }
                if (containsAny(d.getCategoryName(), queryTerms)){ boost += BOOST_CATEGORY; hitFields.add("分类"); }
                if (containsAny(d.getDescription(), queryTerms)) { boost += BOOST_DESC;     hitFields.add("描述"); }
            }

            // 综合分（上限 1.0）
            double relevance = Math.min(1.0, sim + boost);

            // 阈值过滤：综合分太低直接丢弃
            if (relevance < MIN_RELEVANCE) continue;

            // 把 [MIN_RELEVANCE, 1.0] 线性映射到 [50, 100] 分
            double mapped = 50 + (relevance - MIN_RELEVANCE) / (1.0 - MIN_RELEVANCE) * 50.0;
            int score = (int) Math.round(Math.max(1, Math.min(100, mapped)));
            d.setRelevanceScore(score);

            // 描述命中字段，前端展示用
            StringBuilder desc = new StringBuilder();
            desc.append(String.format("语义 %.0f%%", sim * 100));
            if (!hitFields.isEmpty()) {
                desc.append(" · 命中").append(String.join("/", hitFields));
            }
            d.setMatchFields(desc.toString());
            d.setEmbedding(null); // 不把巨大的向量返回给前端
            scored.add(d);
        }

        // 5. 按综合分降序
        scored.sort(Comparator.comparingInt(
                (DocInfo x) -> x.getRelevanceScore() == null ? 0 : x.getRelevanceScore()
        ).reversed());

        // 6. 内存分页
        long total = scored.size();
        int from = Math.max(0, (pageNum - 1) * pageSize);
        if (from >= scored.size()) {
            return PageResult.of(total, new ArrayList<>());
        }
        int to = Math.min(scored.size(), from + pageSize);
        return PageResult.of(total, new ArrayList<>(scored.subList(from, to)));
    }

    /**
     * 从查询串中抽取长度 ≥ 2 的中文/英数术语，用于字面命中加权。
     * 例如："永定河防渗加固方案" → ["永定河", "防渗", "加固", "方案", "永定", "定河", "渗加", ...]
     * 用 2~4 字滑动窗口生成 n-gram，能覆盖绝大多数水利专业术语与地名。
     */
    private List<String> extractQueryTerms(String input) {
        List<String> tokens = new ArrayList<>();
        // 先按空格/标点切分
        String[] parts = input.trim().split("[\\s,，;；、/|]+");
        for (String p : parts) {
            if (p == null || p.isEmpty()) continue;
            // 短串直接作为整体术语
            if (p.length() <= 4) {
                if (p.length() >= 2 && !tokens.contains(p)) tokens.add(p);
            }
            // 长串做 2/3/4 字 n-gram
            for (int n = 2; n <= 4 && n <= p.length(); n++) {
                for (int i = 0; i + n <= p.length(); i++) {
                    String t = p.substring(i, i + n);
                    if (!tokens.contains(t)) tokens.add(t);
                }
            }
        }
        return tokens;
    }

    /**
     * 字段文本是否包含任意一个术语（大小写不敏感）
     */
    private boolean containsAny(String fieldValue, List<String> terms) {
        if (fieldValue == null || fieldValue.isEmpty()) return false;
        String low = fieldValue.toLowerCase(Locale.ROOT);
        for (String t : terms) {
            if (low.contains(t.toLowerCase(Locale.ROOT))) return true;
        }
        return false;
    }
}


