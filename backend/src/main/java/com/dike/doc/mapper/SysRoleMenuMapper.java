package com.dike.doc.mapper;

import com.dike.doc.entity.SysRoleMenu;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 角色菜单关联 Mapper 接口
 * 
 * 该接口定义了角色与菜单权限关联关系的数据库操作方法，
 * 用于管理角色拥有哪些菜单权限。
 * 对应数据库表：sys_role_menu
 * 
 * @author dike
 */
@Mapper
public interface SysRoleMenuMapper {

    /**
     * 新增角色菜单关联记录
     *
     * @param roleMenu 角色菜单关联实体
     * @return 影响行数
     */
    int insert(SysRoleMenu roleMenu);

    /**
     * 根据角色ID删除所有关联的菜单记录
     * 用于重新分配角色权限前先清除旧权限
     *
     * @param roleId 角色ID
     * @return 影响行数
     */
    int deleteByRoleId(Long roleId);

    /**
     * 根据角色ID查询所有关联的菜单ID列表
     * 用于回显角色已分配的菜单权限
     *
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    List<Long> findMenuIdsByRoleId(Long roleId);
}
