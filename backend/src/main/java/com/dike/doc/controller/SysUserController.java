package com.dike.doc.controller;

import com.dike.doc.common.PageResult;
import com.dike.doc.common.Result;
import com.dike.doc.entity.SysUser;
import com.dike.doc.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 系统用户管理控制器
 *
 * <p>提供系统用户的增删改查等管理功能，包括：</p>
 * <ul>
 *     <li>分页查询用户列表（支持按用户名、姓名、角色筛选）</li>
 *     <li>新增用户</li>
 *     <li>修改用户信息</li>
 *     <li>删除用户</li>
 *     <li>重置用户密码</li>
 *     <li>根据ID查询单个用户详情</li>
 * </ul>
 *
 * <p>该接口通常由系统管理员使用，用于管理系统中的所有用户账号。</p>
 *
 * @author dike
 * @version 1.0
 */
@RestController
@RequestMapping("/api/system/user")
public class SysUserController {

    /** 系统用户服务，处理用户相关的业务逻辑 */
    @Autowired
    private SysUserService userService;

    /**
     * 分页查询用户列表
     *
     * <p>支持多条件组合查询，所有条件参数均为可选。</p>
     *
     * @param username 用户名（模糊匹配，可选）
     * @param realName 真实姓名（模糊匹配，可选）
     * @param roleId   角色ID（精确匹配，可选）
     * @param pageNum  当前页码，默认为1
     * @param pageSize 每页条数，默认为10
     * @return 分页结果，包含用户总数和当前页用户列表
     */
    @GetMapping("/list")
    public Result<PageResult<SysUser>> list(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) Long roleId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {

        PageResult<SysUser> pageResult = userService.findList(username, realName, roleId, pageNum, pageSize);
        // 清除密码字段，保护敏感信息
        if (pageResult.getList() != null) {
            pageResult.getList().forEach(u -> u.setPassword(null));
        }
        return Result.success(pageResult);
    }

    /**
     * 新增用户
     *
     * <p>创建新的系统用户账号，密码在服务层进行BCrypt加密处理。</p>
     * <p>请求体中需包含roleId字段，用于建立用户与角色的关联关系。</p>
     *
     * @param user 用户信息（包含用户名、密码、角色ID等）
     * @return 操作结果
     */
    @PostMapping
    public Result<Void> add(@RequestBody SysUser user) {
        userService.add(user);
        return Result.success();
    }

    /**
     * 修改用户信息
     *
     * <p>更新用户的基本信息，同时更新用户与角色的关联关系。</p>
     *
     * @param user 用户信息（需包含id字段）
     * @return 操作结果
     */
    @PutMapping
    public Result<Void> update(@RequestBody SysUser user) {
        userService.update(user);
        return Result.success();
    }

    /**
     * 删除用户
     *
     * <p>根据用户ID删除用户，同时清除用户与角色的关联关系。</p>
     *
     * @param id 要删除的用户ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return Result.success();
    }

    /**
     * 重置用户密码
     *
     * <p>将指定用户的密码重置为系统默认密码（123456）。</p>
     * <p>该操作通常由管理员执行，用于在用户忘记密码时进行密码重置。</p>
     *
     * @param id 要重置密码的用户ID
     * @return 操作结果
     */
    @PutMapping("/resetPassword/{id}")
    public Result<Void> resetPassword(@PathVariable Long id) {
        userService.resetPassword(id);
        return Result.success("密码重置成功，新密码为123456", null);
    }

    /**
     * 根据ID查询用户详情
     *
     * @param id 用户ID
     * @return 用户详细信息
     */
    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable Long id) {
        SysUser user = userService.findById(id);
        if (user != null) {
            // 清除密码字段，保护敏感信息
            user.setPassword(null);
        }
        return Result.success(user);
    }
}
