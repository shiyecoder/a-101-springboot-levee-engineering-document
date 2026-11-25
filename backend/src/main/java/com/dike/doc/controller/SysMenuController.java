package com.dike.doc.controller;

import com.dike.doc.common.Result;
import com.dike.doc.entity.SysMenu;
import com.dike.doc.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统菜单管理控制器
 *
 * <p>提供系统菜单的增删改查及树形结构获取功能，包括：</p>
 * <ul>
 *     <li>获取所有菜单列表（平铺结构）</li>
 *     <li>获取菜单树形结构（用于前端侧边栏渲染和权限分配）</li>
 *     <li>新增菜单</li>
 *     <li>修改菜单信息</li>
 *     <li>删除菜单（级联删除子菜单）</li>
 *     <li>根据ID查询菜单详情</li>
 * </ul>
 *
 * <p>菜单支持三种类型：M（目录）、C（菜单）、F（按钮），通过parentId构建多级树形结构。</p>
 *
 * @author dike
 * @version 1.0
 */
@RestController
@RequestMapping("/api/system/menu")
public class SysMenuController {

    /** 系统菜单服务，处理菜单相关的业务逻辑 */
    @Autowired
    private SysMenuService menuService;

    /**
     * 获取所有菜单列表（平铺结构）
     *
     * <p>返回系统中所有菜单的平铺列表，不做层级嵌套处理。</p>
     * <p>用于菜单管理页面的表格展示。</p>
     *
     * @return 所有菜单平铺列表
     */
    @GetMapping("/list")
    public Result<List<SysMenu>> list() {
        List<SysMenu> menus = menuService.findAll();
        return Result.success(menus);
    }

    /**
     * 获取菜单树形结构
     *
     * <p>将所有启用状态（status=1）的菜单构建为树形结构返回。</p>
     * <p>用于以下场景：</p>
     * <ul>
     *     <li>前端侧边栏导航菜单渲染</li>
     *     <li>角色权限分配时的菜单选择树</li>
     *     <li>新增/编辑菜单时的父菜单选择</li>
     * </ul>
     *
     * @return 菜单树形结构列表
     */
    @GetMapping("/tree")
    public Result<List<SysMenu>> tree() {
        List<SysMenu> tree = menuService.findTree();
        return Result.success(tree);
    }

    /**
     * 新增菜单
     *
     * @param menu 菜单信息
     * @return 操作结果
     */
    @PostMapping
    public Result<Void> add(@RequestBody SysMenu menu) {
        menuService.add(menu);
        return Result.success();
    }

    /**
     * 修改菜单信息
     *
     * @param menu 菜单信息（需包含id字段）
     * @return 操作结果
     */
    @PutMapping
    public Result<Void> update(@RequestBody SysMenu menu) {
        menuService.update(menu);
        return Result.success();
    }

    /**
     * 删除菜单
     *
     * <p>根据菜单ID删除菜单，同时级联删除其所有子菜单。</p>
     *
     * @param id 要删除的菜单ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        menuService.delete(id);
        return Result.success();
    }

    /**
     * 根据ID查询菜单详情
     *
     * @param id 菜单ID
     * @return 菜单详细信息
     */
    @GetMapping("/{id}")
    public Result<SysMenu> getById(@PathVariable Long id) {
        SysMenu menu = menuService.findById(id);
        return Result.success(menu);
    }
}
