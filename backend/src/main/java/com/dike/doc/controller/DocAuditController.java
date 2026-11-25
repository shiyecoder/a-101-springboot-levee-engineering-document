package com.dike.doc.controller;

import com.dike.doc.common.PageResult;
import com.dike.doc.common.Result;
import com.dike.doc.dto.AuditDto;
import com.dike.doc.entity.DocAuditRecord;
import com.dike.doc.entity.DocInfo;
import com.dike.doc.service.DocAuditRecordService;
import com.dike.doc.service.DocInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 文档审核控制器
 *
 * <p>提供文档审核相关的功能，包括：</p>
 * <ul>
 *     <li>查询待审核文档列表</li>
 *     <li>执行文档审核操作（通过/驳回）</li>
 *     <li>查询审核记录列表</li>
 * </ul>
 *
 * <p>审核流程说明：</p>
 * <ol>
 *     <li>用户上传文档后，文档默认进入"待审核"状态（auditStatus=0）</li>
 *     <li>审核员在"待审核列表"中查看待审核文档</li>
 *     <li>审核员对文档进行审核操作（通过auditStatus=1 或 驳回auditStatus=2）</li>
 *     <li>每次审核操作会生成一条审核记录，形成完整的审核轨迹</li>
 * </ol>
 *
 * @author dike
 * @version 1.0
 */
@RestController
@RequestMapping("/api/audit")
public class DocAuditController {

    /** 文档信息服务，用于查询待审核文档和执行审核操作 */
    @Autowired
    private DocInfoService docInfoService;

    /** 文档审核记录服务，用于查询审核历史记录 */
    @Autowired
    private DocAuditRecordService auditRecordService;

    /**
     * 查询待审核文档列表
     *
     * <p>查询审核状态为"待审核"（auditStatus=0）的文档，支持按标题模糊搜索和分页。</p>
     *
     * @param docTitle 文档标题（模糊匹配，可选）
     * @param pageNum  当前页码，默认为1
     * @param pageSize 每页条数，默认为10
     * @return 分页结果，包含待审核文档总数和当前页文档列表
     */
    @GetMapping("/pending")
    public Result<PageResult<DocInfo>> pending(
            @RequestParam(required = false) String docTitle,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {

        // 固定auditStatus=0（待审核），其他筛选条件传null
        PageResult<DocInfo> pageResult = docInfoService.findList(
                docTitle, null, null, 0,
                null, null, null, null,
                pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 执行文档审核操作
     *
     * <p>审核人员对文档进行审核（通过或驳回），系统会：</p>
     * <ol>
     *     <li>更新文档的审核状态、审核备注、审核人和审核时间</li>
     *     <li>自动创建一条审核记录，记录审核详情</li>
     * </ol>
     *
     * <p>审核人ID从JWT令牌中自动获取，无需前端传递。</p>
     *
     * @param auditDto 审核请求参数，包含文档ID、审核状态和审核意见
     * @param request  HTTP请求对象，用于获取当前登录用户ID
     * @return 操作结果
     */
    @PostMapping("/audit")
    public Result<Void> audit(@RequestBody AuditDto auditDto, HttpServletRequest request) {
        // 从request属性中获取当前登录审核人的用户ID
        Long auditBy = (Long) request.getAttribute("userId");

        // 调用服务层执行审核操作
        docInfoService.audit(auditDto.getDocId(), auditDto.getAuditStatus(),
                auditDto.getAuditRemark(), auditBy);

        return Result.success();
    }

    /**
     * 查询审核记录列表
     *
     * <p>分页查询文档审核记录，支持按文档标题和审核状态筛选。</p>
     * <p>审核记录包含每次审核操作的详细信息：文档标题、审核结果、审核意见、审核人、审核时间等。</p>
     *
     * @param docTitle    文档标题（模糊匹配，可选）
     * @param auditStatus 审核状态：1-通过 2-驳回（可选）
     * @param pageNum     当前页码，默认为1
     * @param pageSize    每页条数，默认为10
     * @return 分页结果，包含审核记录总数和当前页记录列表
     */
    @GetMapping("/record")
    public Result<PageResult<DocAuditRecord>> record(
            @RequestParam(required = false) String docTitle,
            @RequestParam(required = false) Integer auditStatus,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {

        // auditBy传null，查询所有审核人的记录
        PageResult<DocAuditRecord> pageResult = auditRecordService.findList(
                docTitle, auditStatus, null, pageNum, pageSize);
        return Result.success(pageResult);
    }
}
