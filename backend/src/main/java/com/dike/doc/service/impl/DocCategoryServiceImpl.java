package com.dike.doc.service.impl;

import com.dike.doc.entity.DocCategory;
import com.dike.doc.mapper.DocCategoryMapper;
import com.dike.doc.mapper.DocInfoMapper;
import com.dike.doc.service.DocCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 文档分类服务实现类
 *
 * <p>实现文档分类管理的所有业务逻辑，包括：</p>
 * <ul>
 *     <li>分类的增删改查（CRUD）</li>
 *     <li>分类树形结构的构建</li>
 *     <li>删除分类前的文档存在性检查</li>
 *     <li>按分类统计文档数量</li>
 * </ul>
 *
 * @author dike
 * @version 1.0
 */
@Service
public class DocCategoryServiceImpl implements DocCategoryService {

    /** 文档分类数据访问对象 */
    @Autowired
    private DocCategoryMapper categoryMapper;

    /** 文档信息数据访问对象（用于删除前检查分类下是否存在文档） */
    @Autowired
    private DocInfoMapper docInfoMapper;

    /**
     * 查询所有分类列表（平铺结构）
     *
     * @return 所有分类的平铺列表
     */
    @Override
    public List<DocCategory> findAll() {
        return categoryMapper.findAll();
    }

    /**
     * 获取分类树形结构
     * <p>将所有分类构建为树形结构，便于前端展示分类层级</p>
     *
     * @return 分类树形结构列表
     */
    @Override
    public List<DocCategory> findTree() {
        /* 获取所有分类 */
        List<DocCategory> allCategories = categoryMapper.findAll();
        /* 构建树形结构 */
        return buildTree(allCategories);
    }

    /**
     * 根据ID查询分类信息
     *
     * @param id 分类ID
     * @return 分类实体对象
     */
    @Override
    public DocCategory findById(Long id) {
        return categoryMapper.findById(id);
    }

    /**
     * 新增分类
     *
     * @param category 分类实体对象
     */
    @Override
    public void add(DocCategory category) {
        categoryMapper.insert(category);
    }

    /**
     * 更新分类信息
     *
     * @param category 分类实体对象
     */
    @Override
    public void update(DocCategory category) {
        categoryMapper.update(category);
    }

    /**
     * 删除分类
     * <p>删除前会检查该分类下是否存在文档，如果存在则禁止删除并抛出异常</p>
     *
     * @param id 分类ID
     * @throws RuntimeException 当分类下存在文档时抛出
     */
    @Override
    public void delete(Long id) {
        /* 检查该分类下是否存在子分类 */
        List<DocCategory> allCategories = categoryMapper.findAll();
        boolean hasChildren = allCategories.stream()
                .anyMatch(cat -> cat.getParentId() != null && cat.getParentId().equals(id));
        if (hasChildren) {
            throw new RuntimeException("该分类下存在子分类，请先删除子分类");
        }
        /* 检查该分类下是否存在关联文档 */
        int docCount = categoryMapper.countDocsByCategoryId(id);
        if (docCount > 0) {
            throw new RuntimeException("该分类下存在文档，无法删除");
        }
        /* 无子分类和关联文档，执行删除 */
        categoryMapper.deleteById(id);
    }

    /**
     * 按分类统计文档数量
     *
     * @return 各分类的文档数量列表
     */
    @Override
    public List<Map<String, Object>> countByCategory() {
        return categoryMapper.countByCategory();
    }

    /**
     * 将平铺的分类列表构建为树形结构
     *
     * <p>构建算法：</p>
     * <ol>
     *     <li>筛选parentId为0的分类作为根节点（顶级分类）</li>
     *     <li>对根节点按orderNum升序排序</li>
     *     <li>递归为每个根节点查找并设置子分类</li>
     * </ol>
     *
     * @param allCategories 所有分类的平铺列表
     * @return 树形结构的分类列表
     */
    private List<DocCategory> buildTree(List<DocCategory> allCategories) {
        /* 筛选出所有顶级分类（parentId为0） */
        List<DocCategory> roots = allCategories.stream()
                .filter(cat -> cat.getParentId() != null && cat.getParentId() == 0)
                .sorted(Comparator.comparingInt(cat -> cat.getOrderNum() == null ? 0 : cat.getOrderNum()))
                .collect(Collectors.toList());
        /* 递归为每个根节点设置子分类 */
        for (DocCategory root : roots) {
            root.setChildren(getChildren(root.getId(), allCategories));
        }
        return roots;
    }

    /**
     * 递归获取指定父分类下的所有子分类
     *
     * @param parentId      父分类ID
     * @param allCategories 所有分类的平铺列表
     * @return 子分类列表
     */
    private List<DocCategory> getChildren(Long parentId, List<DocCategory> allCategories) {
        List<DocCategory> children = allCategories.stream()
                .filter(cat -> cat.getParentId() != null && cat.getParentId().equals(parentId))
                .sorted(Comparator.comparingInt(cat -> cat.getOrderNum() == null ? 0 : cat.getOrderNum()))
                .collect(Collectors.toList());
        /* 递归为每个子节点继续查找下级子节点 */
        for (DocCategory child : children) {
            child.setChildren(getChildren(child.getId(), allCategories));
        }
        return children;
    }
}
