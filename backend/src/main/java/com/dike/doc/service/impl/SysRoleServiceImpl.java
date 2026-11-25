package com.dike.doc.service.impl;

import com.dike.doc.common.PageResult;
import com.dike.doc.entity.SysRole;
import com.dike.doc.entity.SysRoleMenu;
import com.dike.doc.mapper.SysRoleMapper;
import com.dike.doc.mapper.SysRoleMenuMapper;
import com.dike.doc.service.SysRoleService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 系统角色服务实现类
 *
 * <p>实现角色管理的所有业务逻辑，包括：</p>
 * <ul>
 *     <li>角色的增删改查（CRUD）</li>
 *     <li>角色与菜单权限的关联管理</li>
 * </ul>
 *
 * @author dike
 * @version 1.0
 */
@Service
public class SysRoleServiceImpl implements SysRoleService {

    /** 角色数据访问对象 */
    @Autowired
    private SysRoleMapper roleMapper;

    /** 角色菜单关联数据访问对象 */
    @Autowired
    private SysRoleMenuMapper roleMenuMapper;

    /**
     * 根据ID查询角色信息
     *
     * @param id 角色ID
     * @return 角色实体对象
     */
    @Override
    public SysRole findById(Long id) {
        return roleMapper.findById(id);
    }

    /**
     * 分页查询角色列表
     * <p>使用PageHelper插件实现物理分页</p>
     *
     * @param roleName 角色名称（模糊查询）
     * @param pageNum  当前页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    @Override
    public PageResult<SysRole> findList(String roleName, int pageNum, int pageSize) {
        /* 使用PageHelper开启分页 */
        PageHelper.startPage(pageNum, pageSize);
        /* 执行查询 */
        List<SysRole> list = roleMapper.findList(roleName);
        /* 包装分页信息 */
        PageInfo<SysRole> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 查询所有角色
     * <p>用于角色下拉选择等场景</p>
     *
     * @return 所有角色列表
     */
    @Override
    public List<SysRole> findAll() {
        return roleMapper.findAll();
    }

    /**
     * 新增角色
     *
     * @param role 角色实体对象
     */
    @Override
    public void add(SysRole role) {
        roleMapper.insert(role);
    }

    /**
     * 更新角色信息
     *
     * @param role 角色实体对象
     */
    @Override
    public void update(SysRole role) {
        roleMapper.update(role);
    }

    /**
     * 删除角色
     *
     * @param id 角色ID
     */
    @Override
    public void delete(Long id) {
        roleMapper.deleteById(id);
    }

    /**
     * 为角色分配菜单权限
     * <p>处理流程：</p>
     * <ol>
     *     <li>先删除该角色原有的所有菜单关联关系</li>
     *     <li>批量插入新的角色菜单关联记录</li>
     * </ol>
     *
     * @param roleId  角色ID
     * @param menuIds 新分配的菜单ID列表
     */
    @Override
    public void assignMenus(Long roleId, List<Long> menuIds) {
        /* 先删除角色原有的所有菜单权限关联 */
        roleMenuMapper.deleteByRoleId(roleId);
        /* 批量插入新的角色菜单关联关系 */
        if (menuIds != null && !menuIds.isEmpty()) {
            for (Long menuId : menuIds) {
                SysRoleMenu roleMenu = new SysRoleMenu();
                roleMenu.setRoleId(roleId);
                roleMenu.setMenuId(menuId);
                roleMenuMapper.insert(roleMenu);
            }
        }
    }

    /**
     * 查询角色关联的菜单ID列表
     *
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    @Override
    public List<Long> getMenuIdsByRoleId(Long roleId) {
        return roleMenuMapper.findMenuIdsByRoleId(roleId);
    }
}
