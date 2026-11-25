package com.dike.doc.service;

import com.dike.doc.entity.DocCategory;

import java.util.List;
import java.util.Map;

/**
 * 文档分类服务接口
 *
 * <p>定义文档分类管理相关的业务方法，包括：</p>
 * <ul>
 *     <li>分类的增删改查操作</li>
 *     <li>获取分类的树形结构</li>
 *     <li>分类下的文档数量统计</li>
 * </ul>
 *
 * @author dike
 * @version 1.0
 */
public interface DocCategoryService {

    /**
     * 查询所有分类列表（平铺结构）
     *
     * @return 所有分类的平铺列表
     */
    List<DocCategory> findAll();

    /**
     * 获取分类树形结构
     * <p>将所有分类构建为树形结构，用于前端分类树展示</p>
     *
     * @return 分类树形结构列表
     */
    List<DocCategory> findTree();

    /**
     * 根据ID查询分类信息
     *
     * @param id 分类ID
     * @return 分类实体对象，不存在时返回null
     */
    DocCategory findById(Long id);

    /**
     * 新增分类
     *
     * @param category 分类实体对象
     */
    void add(DocCategory category);

    /**
     * 更新分类信息
     *
     * @param category 分类实体对象
     */
    void update(DocCategory category);

    /**
     * 删除分类
     * <p>删除前会检查该分类下是否存在文档，如果存在则抛出异常，禁止删除</p>
     *
     * @param id 分类ID
     * @throws RuntimeException 当分类下存在文档时抛出异常
     */
    void delete(Long id);

    /**
     * 按分类统计文档数量
     * <p>返回每个分类对应的文档数量，用于数据统计展示</p>
     *
     * @return 分类文档数量列表，每个Map包含categoryName和count字段
     */
    List<Map<String, Object>> countByCategory();
}
