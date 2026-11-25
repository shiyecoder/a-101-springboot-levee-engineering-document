package com.dike.doc.entity;

import lombok.Data;

/**
 * 角色菜单关联实体类
 * 用于维护角色与菜单之间的多对多关系
 * 通过该表实现RBAC权限模型中角色到菜单（权限）的映射
 */
@Data
public class SysRoleMenu {

    /** 主键ID，自增 */
    private Long id;

    /** 角色ID，关联sys_role表 */
    private Long roleId;

    /** 菜单ID，关联sys_menu表 */
    private Long menuId;
}
