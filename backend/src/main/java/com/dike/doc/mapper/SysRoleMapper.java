package com.dike.doc.mapper;

import com.dike.doc.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统角色 Mapper 接口
 * 
 * 该接口定义了角色管理相关的数据库操作方法，
 * 包括角色的增删改查功能。
 * 对应数据库表：sys_role
 * 
 * @author dike
 */
@Mapper
public interface SysRoleMapper {

    /**
     * 根据角色ID查询角色信息
     *
     * @param id 角色ID
     * @return 角色实体对象
     */
    SysRole findById(Long id);

    /**
     * 条件查询角色列表
     * 支持按角色名称进行模糊查询
     *
     * @param roleName 角色名称（可选，模糊查询）
     * @return 角色列表
     */
    List<SysRole> findList(@Param("roleName") String roleName);

    /**
     * 查询所有角色
     * 用于下拉选择等场景
     *
     * @return 全部角色列表
     */
    List<SysRole> findAll();

    /**
     * 新增角色
     *
     * @param role 角色实体对象
     * @return 影响行数
     */
    int insert(SysRole role);

    /**
     * 更新角色信息
     *
     * @param role 角色实体对象
     * @return 影响行数
     */
    int update(SysRole role);

    /**
     * 根据ID删除角色
     *
     * @param id 角色ID
     * @return 影响行数
     */
    int deleteById(Long id);
}
