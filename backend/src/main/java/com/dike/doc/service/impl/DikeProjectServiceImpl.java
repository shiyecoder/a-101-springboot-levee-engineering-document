package com.dike.doc.service.impl;

import com.dike.doc.common.PageResult;
import com.dike.doc.entity.DikeProject;
import com.dike.doc.mapper.DikeProjectMapper;
import com.dike.doc.mapper.DocInfoMapper;
import com.dike.doc.service.DikeProjectService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 堤防工程项目服务实现类
 *
 * <p>实现堤防工程项目管理的所有业务逻辑，包括：</p>
 * <ul>
 *     <li>工程项目的增删改查（CRUD）</li>
 *     <li>获取所有项目列表（用于下拉选择）</li>
 *     <li>工程项目统计（总数统计、按流域统计）</li>
 * </ul>
 *
 * @author dike
 * @version 1.0
 */
@Service
public class DikeProjectServiceImpl implements DikeProjectService {

    /** 堤防工程项目数据访问对象 */
    @Autowired
    private DikeProjectMapper projectMapper;

    /** 文档信息数据访问对象（用于删除前检查工程下是否存在文档） */
    @Autowired
    private DocInfoMapper docInfoMapper;

    /**
     * 根据ID查询工程项目信息
     *
     * @param id 项目ID
     * @return 工程项目实体对象
     */
    @Override
    public DikeProject findById(Long id) {
        return projectMapper.findById(id);
    }

    /**
     * 分页查询工程项目列表
     * <p>使用PageHelper插件实现物理分页，支持多条件筛选</p>
     *
     * @param projectName 项目名称（模糊查询）
     * @param riverBasin  所属流域（精确查询）
     * @param status      工程状态（精确查询）
     * @param pageNum     当前页码
     * @param pageSize    每页条数
     * @return 分页结果
     */
    @Override
    public PageResult<DikeProject> findList(String projectName, String riverBasin, String status,
                                             int pageNum, int pageSize) {
        /* 使用PageHelper开启分页 */
        PageHelper.startPage(pageNum, pageSize);
        /* 执行带条件的查询 */
        List<DikeProject> list = projectMapper.findList(projectName, riverBasin, status);
        /* 包装分页信息并返回 */
        PageInfo<DikeProject> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 查询所有工程项目
     * <p>用于项目下拉选择等场景</p>
     *
     * @return 所有工程项目列表
     */
    @Override
    public List<DikeProject> findAll() {
        return projectMapper.findAll();
    }

    /**
     * 新增工程项目
     *
     * @param project 工程项目实体对象
     */
    @Override
    public void add(DikeProject project) {
        projectMapper.insert(project);
    }

    /**
     * 更新工程项目信息
     *
     * @param project 工程项目实体对象
     */
    @Override
    public void update(DikeProject project) {
        projectMapper.update(project);
    }

    /**
     * 删除工程项目
     *
     * @param id 项目ID
     */
    @Override
    public void delete(Long id) {
        int docCount = docInfoMapper.countByProjectId(id);
        if (docCount > 0) {
            throw new RuntimeException("该工程下存在关联文档，无法删除");
        }
        projectMapper.deleteById(id);
    }

    /**
     * 统计工程项目总数
     *
     * @return 工程项目总数
     */
    @Override
    public int countTotal() {
        return projectMapper.countTotal();
    }

    /**
     * 按流域统计工程项目数量分布
     *
     * @return 各流域的工程项目数量列表
     */
    @Override
    public List<Map<String, Object>> countByRiverBasin() {
        return projectMapper.countByRiverBasin();
    }
}
