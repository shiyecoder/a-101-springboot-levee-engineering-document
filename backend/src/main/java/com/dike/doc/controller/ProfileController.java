package com.dike.doc.controller;

import com.dike.doc.common.Result;
import com.dike.doc.dto.PasswordDto;
import com.dike.doc.entity.SysMenu;
import com.dike.doc.entity.SysUser;
import com.dike.doc.service.SysMenuService;
import com.dike.doc.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 个人中心控制器
 *
 * <p>提供当前登录用户的个人信息管理功能，包括：</p>
 * <ul>
 *     <li>查看个人信息 - 获取当前登录用户的详细信息</li>
 *     <li>更新个人信息 - 修改个人基本资料（姓名、手机、邮箱等）</li>
 *     <li>修改密码 - 验证旧密码后更新为新密码</li>
 *     <li>更新头像 - 修改个人头像</li>
 * </ul>
 *
 * <p>所有接口都通过JWT令牌自动识别当前登录用户，无需手动传递用户ID。</p>
 *
 * @author dike
 * @version 1.0
 */
@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    /** 系统用户服务，处理用户信息查询和更新操作 */
    @Autowired
    private SysUserService userService;

    /** 系统菜单服务，用于查询用户对应角色的菜单权限 */
    @Autowired
    private SysMenuService menuService;

    /**
     * 获取当前登录用户的个人信息
     *
     * <p>根据JWT令牌中解析的userId查询用户完整信息，包含角色对应的菜单权限。</p>
     * <p>该接口用于个人中心页面加载时获取用户资料。</p>
     *
     * @param request HTTP请求对象，从中获取拦截器设置的userId
     * @return 当前登录用户的详细信息
     */
    @GetMapping("/info")
    public Result<SysUser> info(HttpServletRequest request) {
        // 从request属性中获取当前登录用户ID
        Long userId = (Long) request.getAttribute("userId");

        // 查询用户详细信息
        SysUser user = userService.findById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        // 查询用户角色对应的菜单权限
        List<SysMenu> menus = menuService.findTreeByRoleId(user.getRoleId());
        user.setMenus(menus);

        // 清除密码字段，保护敏感信息
        user.setPassword(null);

        return Result.success(user);
    }

    /**
     * 更新当前登录用户的个人信息
     *
     * <p>用户可修改的信息包括：真实姓名、手机号、邮箱等基本资料。</p>
     * <p>用户ID从JWT令牌中自动获取，确保只能修改自己的信息。</p>
     *
     * @param user    更新后的用户信息
     * @param request HTTP请求对象，用于获取当前登录用户ID
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result<Void> update(@RequestBody SysUser user, HttpServletRequest request) {
        // 从token中获取用户ID，确保只能修改自己的信息
        Long userId = (Long) request.getAttribute("userId");
        user.setId(userId);

        // 调用服务层更新用户信息
        userService.update(user);
        return Result.success("个人信息更新成功", null);
    }

    /**
     * 修改当前登录用户的密码
     *
     * <p>修改密码流程：</p>
     * <ol>
     *     <li>验证旧密码是否正确</li>
     *     <li>对新密码进行BCrypt加密</li>
     *     <li>更新数据库中的密码</li>
     * </ol>
     *
     * <p>如果旧密码验证失败，服务层会抛出RuntimeException。</p>
     *
     * @param passwordDto 密码修改请求参数，包含旧密码和新密码
     * @param request     HTTP请求对象，用于获取当前登录用户ID
     * @return 操作结果；旧密码错误时返回错误信息
     */
    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestBody PasswordDto passwordDto, HttpServletRequest request) {
        // 从token中获取当前登录用户ID
        Long userId = (Long) request.getAttribute("userId");

        try {
            // 调用服务层修改密码（内部会验证旧密码）
            userService.updatePassword(userId, passwordDto.getOldPassword(), passwordDto.getNewPassword());
            return Result.success("密码修改成功", null);
        } catch (RuntimeException e) {
            // 旧密码验证失败等异常情况
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新当前登录用户的头像
     *
     * <p>接收前端传递的头像文件路径（通常是先通过FileController上传获取的路径），</p>
     * <p>然后更新当前用户的头像字段。</p>
     *
     * @param params  请求体，包含avatar字段（头像文件路径）
     * @param request HTTP请求对象，用于获取当前登录用户ID
     * @return 操作结果
     */
    @PutMapping("/avatar")
    public Result<Void> updateAvatar(@RequestBody Map<String, String> params, HttpServletRequest request) {
        // 从token中获取当前登录用户ID
        Long userId = (Long) request.getAttribute("userId");

        // 从请求体中获取头像路径
        String avatar = params.get("avatar");

        // 调用服务层更新用户头像
        userService.updateAvatar(userId, avatar);
        return Result.success("头像更新成功", null);
    }
}
