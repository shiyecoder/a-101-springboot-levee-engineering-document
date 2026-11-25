package com.dike.doc.controller;

import com.dike.doc.common.PageResult;
import com.dike.doc.common.Result;
import com.dike.doc.entity.SysRole;
import com.dike.doc.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 系统角色管理控制器
 *
 * <p>提供系统角色的增删改查及权限分配功能，包括：</p>
 * <ul>
 *     <li>分页查询角色列表</li>
 *     <li>查询所有角色（用于下拉选择框）</li>
 *     <li>新增角色</li>
 *     <li>修改角色信息</li>
 *     <li>删除角色</li>
 *     <li>为角色分配菜单权限</li>
 *     <li>查询角色已分配的菜单ID列表</li>
 * </ul>
 *
 * <p>系统基于RBAC（基于角色的访问控制）模型，通过角色管理实现权限分配。</p>
 *
 * @author dike
 * @version 1.0
 */
@RestController
@RequestMapping("/api/system/role")
public class SysRoleController {

    /** 系统角色服务，处理角色相关的业务逻辑 */
    @Autowired
    private SysRoleService roleService;

    /**
     * 分页查询角色列表
     *
     * @param roleName 角色名称（模糊匹配，可选）
     * @param pageNum  当前页码，默认为1
     * @param pageSize 每页条数，默认为10
     * @return 分页结果，包含角色总数和当前页角色列表
     */
    @GetMapping("/list")
    public Result<PageResult<SysRole>> list(
            @RequestParam(required = false) String roleName,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {

        PageResult<SysRole> pageResult = roleService.findList(roleName, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 查询所有角色列表
     *
     * <p>返回系统中全部角色数据（不分页），用于下拉选择框等场景。</p>
     * <p>例如：新增/编辑用户时，选择用户所属角色。</p>
     *
     * @return 所有角色列表
     */
    @GetMapping("/all")
    public Result<List<SysRole>> all() {
        List<SysRole> roles = roleService.findAll();
        return Result.success(roles);
    }

    /**
     * 新增角色
     *
     * @param role 角色信息
     * @return 操作结果
     */
    @PostMapping
    public Result<Void> add(@RequestBody SysRole role) {
        roleService.add(role);
        return Result.success();
    }

    /**
     * 修改角色信息
     *
     * @param role 角色信息（需包含id字段）
     * @return 操作结果
     */
    @PutMapping
    public Result<Void> update(@RequestBody SysRole role) {
        roleService.update(role);
        return Result.success();
    }

    /**
     * 删除角色
     *
     * @param id 要删除的角色ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        return Result.success();
    }

    /**
     * 为角色分配菜单权限
     *
     * <p>接收角色ID和菜单ID列表，重新分配该角色的菜单访问权限。</p>
     * <p>请求体JSON格式示例：</p>
     * <pre>
     * {
     *     "roleId": 1,
     *     "menuIds": [1, 2, 3, 4, 5]
     * }
     * </pre>
     * <p>处理逻辑：先删除角色原有的所有菜单关联，再批量插入新的菜单关联。</p>
     *
     * @param params 包含roleId和menuIds的Map对象
     * @return 操作结果
     */
    @SuppressWarnings("unchecked")
    @PostMapping("/assignMenus")
    public Result<Void> assignMenus(@RequestBody Map<String, Object> params) {
        // 从请求体中提取角色ID
        Long roleId = Long.valueOf(params.get("roleId").toString());

        // 从请求体中提取菜单ID列表并转换类型
        List<Long> menuIds = ((List<Integer>) params.get("menuIds"))
                .stream()
                .map(Integer::longValue)
                .collect(java.util.stream.Collectors.toList());

        // 调用服务层执行菜单权限分配
        roleService.assignMenus(roleId, menuIds);
        return Result.success();
    }

    /**
     * 查询角色已分配的菜单ID列表
     *
     * <p>用于编辑角色权限时，回显该角色已经拥有的菜单权限。</p>
     *
     * @param roleId 角色ID
     * @return 该角色已分配的菜单ID列表
     */
    @GetMapping("/menuIds/{roleId}")
    public Result<List<Long>> getMenuIds(@PathVariable Long roleId) {
        List<Long> menuIds = roleService.getMenuIdsByRoleId(roleId);
        return Result.success(menuIds);
    }
}
