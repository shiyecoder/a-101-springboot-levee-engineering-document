package com.dike.doc.service.impl;

import com.dike.doc.entity.SysMenu;
import com.dike.doc.mapper.SysMenuMapper;
import com.dike.doc.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统菜单服务实现类
 *
 * <p>实现菜单管理的所有业务逻辑，包括：</p>
 * <ul>
 *     <li>菜单的增删改查（CRUD）</li>
 *     <li>菜单树形结构的构建（支持多级嵌套）</li>
 *     <li>基于角色的菜单权限树获取</li>
 * </ul>
 *
 * <p>树形结构构建逻辑说明：</p>
 * <ol>
 *     <li>从数据库获取所有菜单的平铺列表</li>
 *     <li>筛选出parentId为0的菜单作为根节点</li>
 *     <li>递归为每个节点查找并设置子节点</li>
 *     <li>各层级按照orderNum升序排列</li>
 * </ol>
 *
 * @author dike
 * @version 1.0
 */
@Service
public class SysMenuServiceImpl implements SysMenuService {

    /** 菜单数据访问对象 */
    @Autowired
    private SysMenuMapper menuMapper;

    /**
     * 查询所有菜单列表（平铺结构）
     *
     * @return 所有菜单的平铺列表
     */
    @Override
    public List<SysMenu> findAll() {
        return menuMapper.findAll();
    }

    /**
     * 获取菜单树形结构
     * <p>只包含状态为启用（status=1）的菜单</p>
     *
     * @return 菜单树形结构列表
     */
    @Override
    public List<SysMenu> findTree() {
        /* 获取所有菜单 */
        List<SysMenu> allMenus = menuMapper.findAll();
        /* 过滤出状态为启用的菜单，然后构建树形结构 */
        List<SysMenu> enabledMenus = allMenus.stream()
                .filter(menu -> menu.getStatus() != null && menu.getStatus() == 1)
                .collect(Collectors.toList());
        return buildTree(enabledMenus);
    }

    /**
     * 根据角色ID获取对应的菜单树
     * <p>只返回该角色拥有权限且状态为启用的菜单</p>
     *
     * @param roleId 角色ID
     * @return 角色对应的菜单树
     */
    @Override
    public List<SysMenu> findTreeByRoleId(Long roleId) {
        /* 查询该角色关联的所有菜单 */
        List<SysMenu> menus = menuMapper.findByRoleId(roleId);
        /* 过滤出状态为启用的菜单，然后构建树形结构 */
        List<SysMenu> enabledMenus = menus.stream()
                .filter(menu -> menu.getStatus() != null && menu.getStatus() == 1)
                .collect(Collectors.toList());
        return buildTree(enabledMenus);
    }

    /**
     * 根据ID查询菜单信息
     *
     * @param id 菜单ID
     * @return 菜单实体对象
     */
    @Override
    public SysMenu findById(Long id) {
        return menuMapper.findById(id);
    }

    /**
     * 新增菜单
     *
     * @param menu 菜单实体对象
     */
    @Override
    public void add(SysMenu menu) {
        menuMapper.insert(menu);
    }

    /**
     * 更新菜单信息
     *
     * @param menu 菜单实体对象
     */
    @Override
    public void update(SysMenu menu) {
        menuMapper.update(menu);
    }

    /**
     * 删除菜单及其所有子菜单
     * <p>先删除所有以该菜单为父级的子菜单，再删除该菜单本身</p>
     *
     * @param id 菜单ID
     */
    @Override
    public void delete(Long id) {
        /* 删除该菜单下的所有子菜单 */
        menuMapper.deleteByParentId(id);
        /* 删除菜单本身 */
        menuMapper.deleteById(id);
    }

    /**
     * 将平铺的菜单列表构建为树形结构
     *
     * <p>构建算法：</p>
     * <ol>
     *     <li>筛选parentId为0的菜单作为根节点（顶级菜单）</li>
     *     <li>对根节点按orderNum升序排序</li>
     *     <li>递归为每个根节点查找并设置子节点</li>
     * </ol>
     *
     * @param allMenus 所有菜单的平铺列表
     * @return 树形结构的菜单列表
     */
    private List<SysMenu> buildTree(List<SysMenu> allMenus) {
        /* 筛选出所有顶级菜单（parentId为0） */
        List<SysMenu> roots = allMenus.stream()
                .filter(menu -> menu.getParentId() != null && menu.getParentId() == 0)
                .sorted(Comparator.comparingInt(menu -> menu.getOrderNum() == null ? 0 : menu.getOrderNum()))
                .collect(Collectors.toList());
        /* 递归为每个根节点设置子节点 */
        for (SysMenu root : roots) {
            root.setChildren(getChildren(root.getId(), allMenus));
        }
        return roots;
    }

    /**
     * 递归获取指定父菜单下的所有子菜单
     * <p>按orderNum升序排列，并继续递归查找下级子菜单</p>
     *
     * @param parentId 父菜单ID
     * @param allMenus 所有菜单的平铺列表
     * @return 子菜单列表（已递归设置下级children）
     */
    private List<SysMenu> getChildren(Long parentId, List<SysMenu> allMenus) {
        List<SysMenu> children = allMenus.stream()
                .filter(menu -> menu.getParentId() != null && menu.getParentId().equals(parentId))
                .sorted(Comparator.comparingInt(menu -> menu.getOrderNum() == null ? 0 : menu.getOrderNum()))
                .collect(Collectors.toList());
        /* 递归为每个子节点继续查找下级子节点 */
        for (SysMenu child : children) {
            child.setChildren(getChildren(child.getId(), allMenus));
        }
        return children;
    }
}
