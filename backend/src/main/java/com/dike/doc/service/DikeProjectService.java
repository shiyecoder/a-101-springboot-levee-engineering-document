package com.dike.doc.service;

import com.dike.doc.common.PageResult;
import com.dike.doc.entity.DikeProject;

import java.util.List;
import java.util.Map;

/**
 * 堤防工程项目服务接口
 *
 * <p>定义堤防工程项目管理相关的业务方法，包括：</p>
 * <ul>
 *     <li>工程项目的增删改查操作</li>
 *     <li>获取所有项目列表（用于下拉选择）</li>
 *     <li>工程项目统计信息查询</li>
 * </ul>
 *
 * @author dike
 * @version 1.0
 */
public interface DikeProjectService {

    /**
     * 根据ID查询工程项目信息
     *
     * @param id 项目ID
     * @return 工程项目实体对象，不存在时返回null
     */
    DikeProject findById(Long id);

    /**
     * 分页查询工程项目列表
     * <p>支持根据项目名称、所属流域、工程状态进行条件筛选</p>
     *
     * @param projectName 项目名称（模糊查询，可为null）
     * @param riverBasin  所属流域（精确查询，可为null）
     * @param status      工程状态（精确查询，可为null）
     * @param pageNum     当前页码（从1开始）
     * @param pageSize    每页显示条数
     * @return 分页结果，包含总记录数和当前页数据列表
     */
    PageResult<DikeProject> findList(String projectName, String riverBasin, String status, int pageNum, int pageSize);

    /**
     * 查询所有工程项目列表
     * <p>用于下拉选择框等需要获取全部工程项目的场景</p>
     *
     * @return 所有工程项目列表
     */
    List<DikeProject> findAll();

    /**
     * 新增工程项目
     *
     * @param project 工程项目实体对象
     */
    void add(DikeProject project);

    /**
     * 更新工程项目信息
     *
     * @param project 工程项目实体对象
     */
    void update(DikeProject project);

    /**
     * 删除工程项目
     *
     * @param id 项目ID
     */
    void delete(Long id);

    /**
     * 统计工程项目总数
     *
     * @return 系统中的工程项目总数
     */
    int countTotal();

    /**
     * 按流域统计工程项目数量
     * <p>返回每个流域对应的工程项目数量，用于数据统计展示</p>
     *
     * @return 流域工程数量列表，每个Map包含riverBasin和count字段
     */
    List<Map<String, Object>> countByRiverBasin();
}
