package com.dike.doc.controller;

import com.dike.doc.common.Result;
import com.dike.doc.entity.SysUser;
import com.dike.doc.service.DocInfoService;
import com.dike.doc.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 仪表盘控制器
 * 提供管理员全局统计、审核员审核统计、普通用户个人统计三种首页数据
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DocInfoService docInfoService;

    @Autowired
    private SysUserService userService;

    /** 管理员首页 - 全局统计 */
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        return Result.success(docInfoService.getDashboardStats());
    }

    /** 审核员/普通用户首页 - 按角色返回不同维度的统计数据
     *  roleId=2(审核员)        -> 审核维度
     *  roleId=3(普通用户)/4(管理员) -> 用户维度（普通用户突出"检索+下载"）
     */
    @GetMapping("/my-stats")
    public Result<Map<String, Object>> myStats(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        SysUser user = userService.findById(userId);
        Long roleId = user.getRoleId();

        if (roleId != null && roleId == 2L) {
            return Result.success(docInfoService.getAuditorDashboardStats(userId));
        } else {
            return Result.success(docInfoService.getUserDashboardStats(userId));
        }
    }
}
