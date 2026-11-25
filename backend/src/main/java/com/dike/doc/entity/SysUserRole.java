package com.dike.doc.entity;

import lombok.Data;

/**
 * 用户角色关联实体类
 * 用于维护用户与角色之间的多对多关系
 * 一个用户可以拥有多个角色，一个角色也可以分配给多个用户
 */
@Data
public class SysUserRole {

    /** 主键ID，自增 */
    private Long id;

    /** 用户ID，关联sys_user表 */
    private Long userId;

    /** 角色ID，关联sys_role表 */
    private Long roleId;
}
