package com.dike.doc.mapper;

import com.dike.doc.entity.SysLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统操作日志 Mapper 接口
 * 
 * 该接口定义了系统操作日志相关的数据库操作方法，
 * 包括日志的记录和查询功能。
 * 对应数据库表：sys_log
 * 
 * @author dike
 */
@Mapper
public interface SysLogMapper {

    /**
     * 新增操作日志记录
     *
     * @param log 日志实体对象
     * @return 影响行数
     */
    int insert(SysLog log);

    /**
     * 条件查询操作日志列表
     * 支持按操作用户名、操作类型、时间范围进行筛选
     *
     * @param username  操作用户名（可选，模糊查询）
     * @param operation 操作类型（可选，模糊查询）
     * @param startTime 开始时间（可选，范围查询）
     * @param endTime   结束时间（可选，范围查询）
     * @return 日志列表
     */
    List<SysLog> findList(@Param("username") String username,
                          @Param("operation") String operation,
                          @Param("startTime") String startTime,
                          @Param("endTime") String endTime);

    /**
     * 统计日志总数
     *
     * @return 日志总数
     */
    int countTotal();
}
