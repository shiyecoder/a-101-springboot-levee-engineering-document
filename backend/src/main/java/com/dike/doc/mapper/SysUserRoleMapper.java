package com.dike.doc.mapper;

import com.dike.doc.entity.SysUserRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户角色关联 Mapper 接口
 * 
 * 该接口定义了用户与角色关联关系的数据库操作方法，
 * 用于管理用户和角色之间的多对一映射关系。
 * 对应数据库表：sys_user_role
 * 
 * @author dike
 */
@Mapper
public interface SysUserRoleMapper {

    /**
     * 新增用户角色关联记录
     *
     * @param userRole 用户角色关联实体
     * @return 影响行数
     */
    int insert(SysUserRole userRole);

    /**
     * 根据用户ID删除关联记录
     * 用于用户更换角色前先删除旧的关联
     *
     * @param userId 用户ID
     * @return 影响行数
     */
    int deleteByUserId(Long userId);

    /**
     * 根据用户ID查询关联记录
     *
     * @param userId 用户ID
     * @return 用户角色关联实体
     */
    SysUserRole findByUserId(Long userId);
}
