package com.dike.doc.mapper;

import com.dike.doc.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 系统菜单 Mapper 接口
 * 
 * 该接口定义了系统菜单相关的数据库操作方法，
 * 包括菜单的增删改查以及按角色查询菜单权限。
 * 对应数据库表：sys_menu
 * 
 * @author dike
 */
@Mapper
public interface SysMenuMapper {

    /**
     * 查询所有菜单
     * 按排序号(order_num)升序排列，用于构建菜单树
     *
     * @return 全部菜单列表
     */
    List<SysMenu> findAll();

    /**
     * 根据菜单ID查询菜单信息
     *
     * @param id 菜单ID
     * @return 菜单实体对象
     */
    SysMenu findById(Long id);

    /**
     * 根据角色ID查询对应的菜单列表
     * 通过sys_role_menu关联表进行连接查询
     *
     * @param roleId 角色ID
     * @return 该角色拥有权限的菜单列表
     */
    List<SysMenu> findByRoleId(Long roleId);

    /**
     * 新增菜单
     *
     * @param menu 菜单实体对象
     * @return 影响行数
     */
    int insert(SysMenu menu);

    /**
     * 更新菜单信息
     *
     * @param menu 菜单实体对象
     * @return 影响行数
     */
    int update(SysMenu menu);

    /**
     * 根据ID删除菜单
     *
     * @param id 菜单ID
     * @return 影响行数
     */
    int deleteById(Long id);

    /**
     * 根据父菜单ID删除所有子菜单
     * 删除父菜单时需要同步删除其子菜单
     *
     * @param parentId 父菜单ID
     * @return 影响行数
     */
    int deleteByParentId(Long parentId);
}
