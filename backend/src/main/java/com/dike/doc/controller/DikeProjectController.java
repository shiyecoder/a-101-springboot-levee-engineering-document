package com.dike.doc.controller;

import com.dike.doc.common.PageResult;
import com.dike.doc.common.Result;
import com.dike.doc.entity.DikeProject;
import com.dike.doc.entity.SysUser;
import com.dike.doc.service.DikeProjectService;
import com.dike.doc.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 堤防工程项目管理控制器
 * 查询操作所有角色可用，增删改仅管理员可操作
 */
@RestController
@RequestMapping("/api/project")
public class DikeProjectController {

    @Autowired
    private DikeProjectService projectService;

    @Autowired
    private SysUserService userService;

    private boolean isAdmin(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        SysUser user = userService.findById(userId);
        Long roleId = user.getRoleId();
        return roleId != null && (roleId == 1L || roleId == 4L);
    }

    @GetMapping("/list")
    public Result<PageResult<DikeProject>> list(
            @RequestParam(required = false) String projectName,
            @RequestParam(required = false) String riverBasin,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(projectService.findList(projectName, riverBasin, status, pageNum, pageSize));
    }

    @GetMapping("/all")
    public Result<List<DikeProject>> all() {
        return Result.success(projectService.findAll());
    }

    @PostMapping
    public Result<Void> add(@RequestBody DikeProject project, HttpServletRequest request) {
        if (!isAdmin(request)) {
            return Result.error("权限不足");
        }
        projectService.add(project);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody DikeProject project, HttpServletRequest request) {
        if (!isAdmin(request)) {
            return Result.error("权限不足");
        }
        projectService.update(project);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        if (!isAdmin(request)) {
            return Result.error("权限不足");
        }
        projectService.delete(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<DikeProject> getById(@PathVariable Long id) {
        return Result.success(projectService.findById(id));
    }
}
