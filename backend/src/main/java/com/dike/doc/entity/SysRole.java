package com.dike.doc.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 系统角色实体类
 * 用于定义系统中的角色信息，如管理员、普通用户、审核员等
 * 通过角色可以关联菜单权限，实现基于RBAC的权限控制
 */
@Data
public class SysRole {

    /** 角色ID，主键，自增 */
    private Long id;

    /** 角色名称，如：管理员、普通用户、审核员 */
    private String roleName;

    /** 角色标识键，如：admin、user、auditor，用于程序中权限判断 */
    private String roleKey;

    /** 角色描述信息 */
    private String description;

    /** 角色状态（0-禁用 1-正常） */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date updateTime;

    // ========== 以下为非数据库字段，用于业务传输 ==========

    /** 角色关联的菜单ID列表（非数据库字段，用于给角色分配菜单权限时传递数据） */
    private List<Long> menuIds;
}
