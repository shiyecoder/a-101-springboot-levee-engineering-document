package com.dike.doc.mapper;

import com.dike.doc.entity.DocCategory;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

/**
 * 文档分类 Mapper 接口
 * 
 * 该接口定义了文档分类相关的数据库操作方法，
 * 包括分类的增删改查以及按分类统计文档数量。
 * 对应数据库表：doc_category
 * 
 * @author dike
 */
@Mapper
public interface DocCategoryMapper {

    /**
     * 查询所有文档分类
     * 按排序号(order_num)升序排列，用于构建分类树
     *
     * @return 全部分类列表
     */
    List<DocCategory> findAll();

    /**
     * 根据分类ID查询分类信息
     *
     * @param id 分类ID
     * @return 分类实体对象
     */
    DocCategory findById(Long id);

    /**
     * 新增文档分类
     *
     * @param category 分类实体对象
     * @return 影响行数
     */
    int insert(DocCategory category);

    /**
     * 更新文档分类信息
     *
     * @param category 分类实体对象
     * @return 影响行数
     */
    int update(DocCategory category);

    /**
     * 根据ID删除文档分类
     *
     * @param id 分类ID
     * @return 影响行数
     */
    int deleteById(Long id);

    /**
     * 根据分类ID统计该分类下的文档数量
     * 用于判断分类是否可以安全删除
     *
     * @param categoryId 分类ID
     * @return 该分类下的文档数量
     */
    int countDocsByCategoryId(Long categoryId);

    /**
     * 按分类统计每个分类下的文档数量
     * 用于首页仪表盘图表展示
     *
     * @return 分类名称及对应文档数量列表
     */
    List<Map<String, Object>> countByCategory();

    /**
     * 统计分类总数（用于普通用户首页展示"分类数"）
     */
    int countAll();
}
