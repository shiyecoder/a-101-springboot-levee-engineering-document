package com.dike.doc.controller;

import com.dike.doc.common.Result;
import com.dike.doc.dto.LoginDto;
import com.dike.doc.entity.SysMenu;
import com.dike.doc.entity.SysUser;
import com.dike.doc.service.SysMenuService;
import com.dike.doc.service.SysRoleService;
import com.dike.doc.service.SysUserService;
import com.dike.doc.util.JwtUtil;
import com.dike.doc.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 认证控制器
 *
 * <p>处理用户身份认证相关的请求，包括：</p>
 * <ul>
 *     <li>用户登录 - 验证用户名密码，颁发JWT令牌</li>
 *     <li>用户注册 - 注册新用户账号，默认分配普通用户角色</li>
 *     <li>获取当前用户信息 - 根据JWT令牌获取已登录用户的详细信息及菜单权限</li>
 * </ul>
 *
 * @author dike
 * @version 1.0
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    /** 系统用户服务，用于用户查询和注册操作 */
    @Autowired
    private SysUserService userService;

    /** 系统角色服务，用于查询用户角色相关的菜单权限 */
    @Autowired
    private SysRoleService roleService;

    /** 系统菜单服务，用于根据角色ID获取菜单树 */
    @Autowired
    private SysMenuService menuService;

    /** JWT工具类，用于生成JWT令牌 */
    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 用户登录接口
     *
     * <p>验证流程：</p>
     * <ol>
     *     <li>根据用户名查询用户信息</li>
     *     <li>校验用户是否存在</li>
     *     <li>使用BCrypt算法比对密码</li>
     *     <li>检查账号状态是否正常</li>
     *     <li>生成JWT令牌</li>
     *     <li>查询用户角色对应的菜单权限树</li>
     *     <li>返回令牌和用户信息（包含菜单权限）</li>
     * </ol>
     *
     * @param loginDto 登录请求参数，包含用户名和密码
     * @return 登录成功返回JWT令牌和用户信息，失败返回错误提示
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginDto loginDto, HttpServletRequest request) {
        SysUser user = userService.findByUsername(loginDto.getUsername());
        if (user == null) {
            return Result.error("用户名不存在");
        }

        if (!PasswordUtil.matches(loginDto.getPassword(), user.getPassword())) {
            return Result.error("密码错误");
        }

        if (user.getStatus() != null && user.getStatus() == 0) {
            return Result.error("账号已被禁用，请联系管理员");
        }

        // 登录成功，将用户信息写入request属性供日志切面使用
        request.setAttribute("userId", user.getId());
        request.setAttribute("username", user.getUsername());

        String token = jwtUtil.generateToken(user.getId(), user.getUsername());

        List<SysMenu> menus = menuService.findTreeByRoleId(user.getRoleId());
        user.setMenus(menus);
        user.setPassword(null);

        Map<String, Object> data = new HashMap<>(4);
        data.put("token", token);
        data.put("user", user);

        return Result.success("登录成功", data);
    }

    /**
     * 用户注册接口
     *
     * <p>注册流程：</p>
     * <ol>
     *     <li>检查用户名是否已存在</li>
     *     <li>设置默认角色为普通用户（roleId=3）</li>
     *     <li>调用服务层完成用户创建（密码加密在服务层处理）</li>
     * </ol>
     *
     * @param user 注册用户信息
     * @return 注册成功返回操作成功提示，用户名重复返回错误提示
     */
    @PostMapping("/register")
    public Result<Void> register(@RequestBody SysUser user, HttpServletRequest request) {
        SysUser existUser = userService.findByUsername(user.getUsername());
        if (existUser != null) {
            return Result.error("用户名已存在");
        }

        user.setRoleId(3L);
        userService.add(user);

        // 注册成功，将用户信息写入request属性供日志切面使用
        request.setAttribute("userId", user.getId());
        request.setAttribute("username", user.getUsername());

        return Result.success("注册成功", null);
    }

    /**
     * 获取当前登录用户信息接口
     *
     * <p>通过JWT令牌中解析出的userId查询用户完整信息，并附带菜单权限数据。</p>
     * <p>该接口通常在前端页面刷新时调用，用于恢复用户登录状态和权限信息。</p>
     *
     * @param request HTTP请求对象，从中获取拦截器设置的userId属性
     * @return 当前登录用户的详细信息（包含菜单权限树）
     */
    @GetMapping("/info")
    public Result<Map<String, Object>> info(HttpServletRequest request) {
        // 从request属性中获取当前登录用户的ID（由LoginInterceptor设置）
        Long userId = (Long) request.getAttribute("userId");

        // 根据用户ID查询用户详细信息
        SysUser user = userService.findById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        // 根据角色ID查询菜单权限树
        List<SysMenu> menus = menuService.findTreeByRoleId(user.getRoleId());

        // 清除密码字段，保护敏感信息
        user.setPassword(null);

        // 返回user和menus分开的结构，与前端store的loadUserInfo匹配
        Map<String, Object> data = new HashMap<>(4);
        data.put("user", user);
        data.put("menus", menus);

        return Result.success(data);
    }
}
