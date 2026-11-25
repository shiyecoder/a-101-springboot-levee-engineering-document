package com.dike.doc.controller;

import com.dike.doc.common.PageResult;
import com.dike.doc.common.Result;
import com.dike.doc.entity.SysLog;
import com.dike.doc.service.SysLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 系统操作日志控制器
 *
 * <p>提供系统操作日志的查询功能，用于安全审计和操作追踪。</p>
 * <p>系统自动记录用户的关键操作行为，包括：</p>
 * <ul>
 *     <li>用户登录/登出</li>
 *     <li>文档上传、编辑、删除</li>
 *     <li>文档审核操作</li>
 *     <li>用户管理操作</li>
 *     <li>角色权限变更</li>
 *     <li>其他重要系统操作</li>
 * </ul>
 *
 * <p>该模块通常由系统管理员使用，用于监控系统操作行为和排查问题。</p>
 *
 * @author dike
 * @version 1.0
 */
@RestController
@RequestMapping("/api/system/log")
public class SysLogController {

    /** 系统操作日志服务，处理日志查询相关的业务逻辑 */
    @Autowired
    private SysLogService logService;

    /**
     * 分页查询操作日志列表
     *
     * <p>支持按操作用户名、操作描述、操作时间范围进行筛选查询。</p>
     *
     * @param username  操作用户名（模糊匹配，可选）
     * @param operation 操作描述（模糊匹配，可选），如：用户登录、上传文档
     * @param startTime 操作时间起始，格式：yyyy-MM-dd（可选）
     * @param endTime   操作时间截止，格式：yyyy-MM-dd（可选）
     * @param pageNum   当前页码，默认为1
     * @param pageSize  每页条数，默认为10
     * @return 分页结果，包含日志总数和当前页日志列表
     */
    @GetMapping("/list")
    public Result<PageResult<SysLog>> list(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String operation,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {

        PageResult<SysLog> pageResult = logService.findList(
                username, operation, startTime, endTime, pageNum, pageSize);
        return Result.success(pageResult);
    }
}
