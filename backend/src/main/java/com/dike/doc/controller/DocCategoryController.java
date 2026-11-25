package com.dike.doc.controller;

import com.dike.doc.common.Result;
import com.dike.doc.entity.DocCategory;
import com.dike.doc.entity.SysUser;
import com.dike.doc.service.DocCategoryService;
import com.dike.doc.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 文档分类管理控制器
 * 查询操作所有角色可用，增删改仅管理员可操作
 */
@RestController
@RequestMapping("/api/category")
public class DocCategoryController {

    @Autowired
    private DocCategoryService categoryService;

    @Autowired
    private SysUserService userService;

    private boolean isAdmin(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        SysUser user = userService.findById(userId);
        return user.getRoleId() != null && user.getRoleId() == 1L;
    }

    @GetMapping("/list")
    public Result<List<DocCategory>> list() {
        return Result.success(categoryService.findAll());
    }

    @GetMapping("/tree")
    public Result<List<DocCategory>> tree() {
        return Result.success(categoryService.findTree());
    }

    @PostMapping
    public Result<Void> add(@RequestBody DocCategory category, HttpServletRequest request) {
        if (!isAdmin(request)) {
            return Result.error("权限不足");
        }
        categoryService.add(category);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody DocCategory category, HttpServletRequest request) {
        if (!isAdmin(request)) {
            return Result.error("权限不足");
        }
        categoryService.update(category);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        if (!isAdmin(request)) {
            return Result.error("权限不足");
        }
        try {
            categoryService.delete(id);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Result<DocCategory> getById(@PathVariable Long id) {
        return Result.success(categoryService.findById(id));
    }
}
