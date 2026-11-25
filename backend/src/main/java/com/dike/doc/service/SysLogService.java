package com.dike.doc.service;

import com.dike.doc.common.PageResult;
import com.dike.doc.entity.SysLog;

/**
 * 系统操作日志服务接口
 *
 * <p>定义系统操作日志管理相关的业务方法，包括：</p>
 * <ul>
 *     <li>记录用户操作日志</li>
 *     <li>分页查询操作日志（支持条件筛选）</li>
 * </ul>
 *
 * @author dike
 * @version 1.0
 */
public interface SysLogService {

    /**
     * 新增操作日志
     *
     * @param log 日志实体对象
     */
    void add(SysLog log);

    /**
     * 分页查询操作日志列表
     * <p>支持根据用户名、操作描述、时间范围进行条件筛选</p>
     *
     * @param username  操作用户名（模糊查询，可为null）
     * @param operation 操作描述（模糊查询，可为null）
     * @param startTime 操作时间起始（格式：yyyy-MM-dd，可为null）
     * @param endTime   操作时间截止（格式：yyyy-MM-dd，可为null）
     * @param pageNum   当前页码（从1开始）
     * @param pageSize  每页显示条数
     * @return 分页结果，包含总记录数和当前页数据列表
     */
    PageResult<SysLog> findList(String username, String operation,
                                 String startTime, String endTime,
                                 int pageNum, int pageSize);
}
