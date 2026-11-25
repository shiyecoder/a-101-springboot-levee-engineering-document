package com.dike.doc.controller;

import com.dike.doc.common.PageResult;
import com.dike.doc.common.Result;
import com.dike.doc.entity.DocInfo;
import com.dike.doc.entity.SysUser;
import com.dike.doc.service.DocDownloadRecordService;
import com.dike.doc.service.DocInfoService;
import com.dike.doc.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 文档信息管理控制器
 *
 * <p>系统的核心业务控制器，提供文档的全生命周期管理功能，包括：</p>
 * <ul>
 *     <li>分页查询文档列表（支持多条件组合筛选）</li>
 *     <li>新增文档</li>
 *     <li>修改文档信息</li>
 *     <li>删除文档</li>
 *     <li>根据ID查询文档详情</li>
 *     <li>文档下载（自动统计下载次数）</li>
 * </ul>
 *
 * <p>文档查询支持按标题、分类、项目、审核状态、流域、时间范围、上传人等条件进行筛选。</p>
 *
 * @author dike
 * @version 1.0
 */
@RestController
@RequestMapping("/api/document")
public class DocInfoController {

    @Autowired
    private DocInfoService docInfoService;

    @Autowired
    private SysUserService userService;

    @Autowired
    private DocDownloadRecordService downloadRecordService;

    @Value("${file.upload.path}")
    private String uploadPath;

    private Long getRoleId(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        SysUser user = userService.findById(userId);
        return user.getRoleId();
    }

    /**
     * 分页查询文档列表
     *
     * <p>支持多条件组合查询，所有条件参数均为可选。</p>
     * <p>普通用户可通过uploadBy参数过滤只查看自己上传的文档。</p>
     *
     * @param docTitle    文档标题（模糊匹配，可选）
     * @param categoryId  文档分类ID（精确匹配，可选）
     * @param projectId   所属工程项目ID（精确匹配，可选）
     * @param auditStatus 审核状态：0-待审核 1-通过 2-驳回（可选）
     * @param riverBasin  所属流域（精确匹配，可选）
     * @param startTime   创建时间起始，格式：yyyy-MM-dd（可选）
     * @param endTime     创建时间截止，格式：yyyy-MM-dd（可选）
     * @param uploadBy    上传人用户ID（可选，普通用户过滤自己的文档）
     * @param pageNum     当前页码，默认为1
     * @param pageSize    每页条数，默认为10
     * @return 分页结果，包含文档总数和当前页文档列表
     */
    @GetMapping("/list")
    public Result<PageResult<DocInfo>> list(
            @RequestParam(required = false) String docTitle,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Integer auditStatus,
            @RequestParam(required = false) String riverBasin,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(required = false) Long uploadBy,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            HttpServletRequest request) {

        // 普通用户(roleId=3)只能查看审核通过的文档，强制 auditStatus=1
        Long roleId = getRoleId(request);
        if (roleId != null && roleId == 3L) {
            auditStatus = 1;
        }

        PageResult<DocInfo> pageResult = docInfoService.findList(
                docTitle, categoryId, projectId, auditStatus,
                riverBasin, startTime, endTime, uploadBy,
                pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 智能检索文档（按相关度排序）
     *
     * <p>对一个关键词在标题、关键词、描述、分类、工程、流域、文件名等字段进行模糊匹配，
     * 并按计算出的相关度评分（0-100）从高到低排序返回。普通用户(roleId=3)
     * 仅能检索到审核通过文档。</p>
     *
     * @param keyword  关键词（必填）
     * @param pageNum  页码
     * @param pageSize 每页数量
     */
    @GetMapping("/search")
    public Result<PageResult<DocInfo>> search(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            HttpServletRequest request) {

        Long roleId = getRoleId(request);
        boolean onlyApproved = roleId != null && roleId == 3L;
        PageResult<DocInfo> pageResult = docInfoService.searchByRelevance(
                keyword, onlyApproved, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 新增文档
     *
     * <p>创建新的文档记录，文档的物理文件应先通过FileController上传获取文件路径。</p>
     *
     * @param docInfo 文档信息
     * @return 操作结果
     */
    @PostMapping
    public Result<Void> add(@RequestBody DocInfo docInfo, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Long roleId = getRoleId(request);
        // 普通用户(3)和审核人(2)不允许上传，仅超级管理员(1)和管理员(4)可以
        if (roleId != null && (roleId == 3L || roleId == 2L)) {
            return Result.error("权限不足，当前角色不允许上传文档");
        }
        docInfo.setUploadBy(userId);
        docInfoService.add(docInfo);
        return Result.success();
    }

    /**
     * 修改文档信息
     *
     * @param docInfo 文档信息（需包含id字段）
     * @return 操作结果
     */
    @PutMapping
    public Result<Void> update(@RequestBody DocInfo docInfo, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Long roleId = getRoleId(request);
        // 普通用户和审核人不允许修改文档
        if (roleId != null && (roleId == 3L || roleId == 2L)) {
            return Result.error("权限不足，当前角色不允许修改文档");
        }
        // 管理员(4)只能修改自己上传的文档，超级管理员(1)不限
        if (roleId != null && roleId == 4L) {
            DocInfo existing = docInfoService.findById(docInfo.getId());
            if (existing == null || !userId.equals(existing.getUploadBy())) {
                return Result.error("权限不足，只能修改自己上传的文档");
            }
        }
        docInfoService.update(docInfo);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Long roleId = getRoleId(request);
        // 普通用户和审核人不允许删除文档
        if (roleId != null && (roleId == 3L || roleId == 2L)) {
            return Result.error("权限不足，当前角色不允许删除文档");
        }
        // 管理员(4)只能删除自己上传的文档，超级管理员(1)不限
        if (roleId != null && roleId == 4L) {
            DocInfo existing = docInfoService.findById(id);
            if (existing == null || !userId.equals(existing.getUploadBy())) {
                return Result.error("权限不足，只能删除自己上传的文档");
            }
        }
        docInfoService.delete(id);
        return Result.success();
    }

    /**
     * 根据ID查询文档详情
     *
     * @param id 文档ID
     * @return 文档详细信息
     */
    @GetMapping("/{id}")
    public Result<DocInfo> getById(@PathVariable Long id) {
        DocInfo docInfo = docInfoService.findById(id);
        return Result.success(docInfo);
    }

    /**
     * 在线预览文档文件（Content-Disposition: inline）
     * <p>与下载不同，预览使用 inline 方式，浏览器能直接渲染 PDF/图片等格式。</p>
     */
    @GetMapping("/preview/{id}")
    public ResponseEntity<Resource> preview(@PathVariable Long id) {
        DocInfo docInfo = docInfoService.findById(id);
        if (docInfo == null) {
            return ResponseEntity.notFound().build();
        }
        File file = new File(uploadPath + docInfo.getFilePath());
        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }
        Resource resource = new FileSystemResource(file);
        String encodedFileName = URLEncoder.encode(docInfo.getFileName(), StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");
        MediaType contentType = resolveMediaType(docInfo.getFileType());
        return ResponseEntity.ok()
                .contentType(contentType)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + encodedFileName + "\"")
                .body(resource);
    }

    private MediaType resolveMediaType(String fileType) {
        if (fileType == null) return MediaType.APPLICATION_OCTET_STREAM;
        String ext = fileType.toLowerCase().replace(".", "");
        switch (ext) {
            case "pdf":  return MediaType.APPLICATION_PDF;
            case "jpg": case "jpeg": return MediaType.IMAGE_JPEG;
            case "png":  return MediaType.IMAGE_PNG;
            case "gif":  return MediaType.IMAGE_GIF;
            case "svg":  return MediaType.valueOf("image/svg+xml");
            case "bmp":  return MediaType.valueOf("image/bmp");
            case "webp": return MediaType.valueOf("image/webp");
            case "txt": case "csv": case "log": case "md": case "sql":
                return MediaType.TEXT_PLAIN;
            case "xml":  return MediaType.APPLICATION_XML;
            case "json": return MediaType.APPLICATION_JSON;
            case "html": return MediaType.TEXT_HTML;
            default:     return MediaType.APPLICATION_OCTET_STREAM;
        }
    }

    /**
     * 下载文档文件
     *
     * @param id      文档ID
     * @param request HTTP请求对象
     * @return 文件资源的ResponseEntity，失败时返回404
     */
    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> download(@PathVariable Long id, HttpServletRequest request) {
        // 根据ID查询文档信息
        DocInfo docInfo = docInfoService.findById(id);
        if (docInfo == null) {
            return ResponseEntity.notFound().build();
        }

        // 拼接文件的完整物理路径
        File file = new File(uploadPath + docInfo.getFilePath());
        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }

        // 增加文档下载次数
        docInfoService.incrementDownloadCount(id);

        // 记录下载历史，便于"我的下载记录"展示
        try {
            Long userId = (Long) request.getAttribute("userId");
            String username = (String) request.getAttribute("username");
            if (userId != null) {
                if (username == null) {
                    SysUser u = userService.findById(userId);
                    if (u != null) username = u.getUsername();
                }
                String ip = request.getHeader("X-Forwarded-For");
                if (ip == null || ip.isEmpty()) ip = request.getRemoteAddr();
                downloadRecordService.record(id, userId, username, ip);
            }
        } catch (Exception ignore) {
            // 下载记录失败不影响下载本身
        }

        // 使用FileSystemResource包装文件，支持流式下载
        Resource resource = new FileSystemResource(file);

        // 对文件名进行URL编码，解决中文文件名乱码问题
        String encodedFileName = URLEncoder.encode(docInfo.getFileName(), StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");

        // 构建响应，设置下载相关的HTTP头
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + encodedFileName + "\"")
                .body(resource);
    }
}
