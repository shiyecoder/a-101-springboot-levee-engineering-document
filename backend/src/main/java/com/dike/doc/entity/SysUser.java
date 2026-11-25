package com.dike.doc.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 系统用户实体类
 * 用于存储系统中所有用户的基本信息，包括账号密码、联系方式等
 * 同时包含角色和菜单等非持久化的关联信息，方便前端权限控制
 */
@Data
public class SysUser {

    /** 用户ID，主键，自增 */
    private Long id;

    /** 用户名，用于登录，唯一 */
    private String username;

    /** 密码，存储加密后的密文 */
    private String password;

    /** 真实姓名 */
    private String realName;

    /** 手机号码 */
    private String phone;

    /** 电子邮箱 */
    private String email;

    /** 用户头像地址 */
    private String avatar;

    /** 账号状态（0-禁用 1-正常） */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date updateTime;

    // ========== 以下为非数据库字段，用于业务传输 ==========

    /** 角色名称（非数据库字段，用于前端展示） */
    private String roleName;

    /** 角色ID（非数据库字段，用于用户分配角色） */
    private Long roleId;

    /** 用户拥有的菜单权限列表（非数据库字段，登录时返回给前端用于动态路由生成） */
    private List<SysMenu> menus;
}
