package com.dike.doc.service;

import com.dike.doc.common.PageResult;
import com.dike.doc.entity.SysRole;

import java.util.List;

/**
 * 系统角色服务接口
 *
 * <p>定义系统角色管理相关的业务方法，包括：</p>
 * <ul>
 *     <li>角色的增删改查操作</li>
 *     <li>角色的菜单权限分配</li>
 *     <li>查询角色关联的菜单ID列表</li>
 * </ul>
 *
 * @author dike
 * @version 1.0
 */
public interface SysRoleService {

    /**
     * 根据ID查询角色信息
     *
     * @param id 角色ID
     * @return 角色实体对象，不存在时返回null
     */
    SysRole findById(Long id);

    /**
     * 分页查询角色列表
     * <p>支持根据角色名称进行模糊查询</p>
     *
     * @param roleName 角色名称（模糊查询，可为null）
     * @param pageNum  当前页码（从1开始）
     * @param pageSize 每页显示条数
     * @return 分页结果，包含总记录数和当前页数据列表
     */
    PageResult<SysRole> findList(String roleName, int pageNum, int pageSize);

    /**
     * 查询所有角色列表
     * <p>用于下拉选择框等需要获取全部角色的场景</p>
     *
     * @return 所有角色列表
     */
    List<SysRole> findAll();

    /**
     * 新增角色
     *
     * @param role 角色实体对象
     */
    void add(SysRole role);

    /**
     * 更新角色信息
     *
     * @param role 角色实体对象
     */
    void update(SysRole role);

    /**
     * 删除角色
     *
     * @param id 角色ID
     */
    void delete(Long id);

    /**
     * 为角色分配菜单权限
     * <p>先删除角色原有的所有菜单关联，再批量插入新的菜单关联关系</p>
     *
     * @param roleId  角色ID
     * @param menuIds 需要分配的菜单ID列表
     */
    void assignMenus(Long roleId, List<Long> menuIds);

    /**
     * 查询角色关联的菜单ID列表
     *
     * @param roleId 角色ID
     * @return 该角色关联的所有菜单ID列表
     */
    List<Long> getMenuIdsByRoleId(Long roleId);
}
