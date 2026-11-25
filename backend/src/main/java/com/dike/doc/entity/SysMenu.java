package com.dike.doc.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 系统菜单实体类
 * 用于定义系统的菜单结构，支持多级嵌套（树形结构）
 * 菜单类型包括：目录（M）、菜单（C）、按钮（F）
 * 通过parentId实现父子级关系，children字段用于构建树形结构返回前端
 */
@Data
public class SysMenu {

    /** 菜单ID，主键，自增 */
    private Long id;

    /** 菜单名称，如：系统管理、用户管理、文档查询 */
    private String menuName;

    /** 父菜单ID，顶级菜单为0 */
    private Long parentId;

    /** 显示排序号，值越小越靠前 */
    private Integer orderNum;

    /** 路由地址，对应前端路由path */
    private String path;

    /** 前端组件路径，如：system/user/index */
    private String component;

    /** 菜单类型（M-目录 C-菜单 F-按钮） */
    private String menuType;

    /** 菜单图标名称，用于前端侧边栏显示 */
    private String icon;

    /** 菜单状态（0-隐藏 1-显示） */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date updateTime;

    // ========== 以下为非数据库字段，用于构建树形结构 ==========

    /** 子菜单列表（非数据库字段，用于构建菜单树返回给前端） */
    private List<SysMenu> children;
}
