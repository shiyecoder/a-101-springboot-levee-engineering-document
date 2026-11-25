package com.dike.doc.service;

import com.dike.doc.entity.SysMenu;

import java.util.List;

/**
 * 系统菜单服务接口
 *
 * <p>定义系统菜单管理相关的业务方法，包括：</p>
 * <ul>
 *     <li>菜单的增删改查操作</li>
 *     <li>获取菜单的树形结构（用于前端侧边栏渲染）</li>
 *     <li>根据角色获取对应的菜单树（用于权限控制）</li>
 * </ul>
 *
 * @author dike
 * @version 1.0
 */
public interface SysMenuService {

    /**
     * 查询所有菜单列表（平铺结构）
     *
     * @return 所有菜单的平铺列表
     */
    List<SysMenu> findAll();

    /**
     * 获取菜单树形结构
     * <p>将所有状态为启用（status=1）的菜单构建为树形结构</p>
     * <p>树形结构的构建逻辑：</p>
     * <ul>
     *     <li>筛选parentId为0的菜单作为根节点</li>
     *     <li>递归设置每个节点的子节点列表</li>
     *     <li>按orderNum排序</li>
     * </ul>
     *
     * @return 菜单树形结构列表
     */
    List<SysMenu> findTree();

    /**
     * 根据角色ID获取对应的菜单树
     * <p>只返回该角色有权限访问且状态为启用（status=1）的菜单，并构建为树形结构</p>
     *
     * @param roleId 角色ID
     * @return 该角色对应的菜单树形结构列表
     */
    List<SysMenu> findTreeByRoleId(Long roleId);

    /**
     * 根据ID查询菜单信息
     *
     * @param id 菜单ID
     * @return 菜单实体对象，不存在时返回null
     */
    SysMenu findById(Long id);

    /**
     * 新增菜单
     *
     * @param menu 菜单实体对象
     */
    void add(SysMenu menu);

    /**
     * 更新菜单信息
     *
     * @param menu 菜单实体对象
     */
    void update(SysMenu menu);

    /**
     * 删除菜单
     * <p>同时删除该菜单下的所有子菜单</p>
     *
     * @param id 菜单ID
     */
    void delete(Long id);
}
