package com.dike.doc.mapper;

import com.dike.doc.entity.DikeProject;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 堤防工程项目 Mapper 接口
 * 
 * 该接口定义了堤防工程项目相关的数据库操作方法，
 * 包括项目的增删改查以及按流域统计功能。
 * 对应数据库表：dike_project
 * 
 * @author dike
 */
@Mapper
public interface DikeProjectMapper {

    /**
     * 根据项目ID查询项目信息
     *
     * @param id 项目ID
     * @return 项目实体对象
     */
    DikeProject findById(Long id);

    /**
     * 条件查询项目列表
     * 支持按项目名称（模糊）、所属流域、项目状态进行筛选
     *
     * @param projectName 项目名称（可选，模糊查询）
     * @param riverBasin  所属流域（可选，精确查询）
     * @param status      项目状态（可选，精确查询）
     * @return 项目列表
     */
    List<DikeProject> findList(@Param("projectName") String projectName,
                               @Param("riverBasin") String riverBasin,
                               @Param("status") String status);

    /**
     * 查询所有项目
     * 用于下拉选择框等场景
     *
     * @return 全部项目列表
     */
    List<DikeProject> findAll();

    /**
     * 新增项目
     *
     * @param project 项目实体对象
     * @return 影响行数
     */
    int insert(DikeProject project);

    /**
     * 更新项目信息
     *
     * @param project 项目实体对象
     * @return 影响行数
     */
    int update(DikeProject project);

    /**
     * 根据ID删除项目
     *
     * @param id 项目ID
     * @return 影响行数
     */
    int deleteById(Long id);

    /**
     * 统计项目总数
     *
     * @return 项目总数
     */
    int countTotal();

    /**
     * 按所属流域分组统计项目数量
     * 用于首页仪表盘图表展示
     *
     * @return 流域名称及对应项目数量列表
     */
    List<Map<String, Object>> countByRiverBasin();
}
