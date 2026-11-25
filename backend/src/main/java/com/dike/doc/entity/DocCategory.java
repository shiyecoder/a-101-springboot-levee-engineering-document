package com.dike.doc.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 文档分类实体类
 * 用于定义文档的分类体系，支持多级分类（树形结构）
 * 例如：设计文档 > 初步设计、施工图设计；施工文档 > 施工日志、验收报告等
 * 通过parentId实现父子层级关系
 */
@Data
public class DocCategory {

    /** 分类ID，主键，自增 */
    private Long id;

    /** 分类名称，如：设计文档、施工文档、验收文档、监理文档 */
    private String categoryName;

    /** 父分类ID，顶级分类为0 */
    private Long parentId;

    /** 显示排序号，值越小越靠前 */
    private Integer orderNum;

    /** 分类描述信息 */
    private String description;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date updateTime;

    // ========== 以下为非数据库字段，用于构建树形结构 ==========

    /** 子分类列表（非数据库字段，用于构建分类树返回给前端） */
    private List<DocCategory> children;
}
