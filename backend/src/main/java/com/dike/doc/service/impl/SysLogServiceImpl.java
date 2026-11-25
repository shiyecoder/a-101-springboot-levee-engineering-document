package com.dike.doc.service.impl;

import com.dike.doc.common.PageResult;
import com.dike.doc.entity.SysLog;
import com.dike.doc.mapper.SysLogMapper;
import com.dike.doc.service.SysLogService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 系统操作日志服务实现类
 *
 * <p>实现系统操作日志管理的所有业务逻辑，包括：</p>
 * <ul>
 *     <li>记录用户操作日志</li>
 *     <li>分页查询操作日志（支持条件筛选和时间范围查询）</li>
 * </ul>
 *
 * @author dike
 * @version 1.0
 */
@Service
public class SysLogServiceImpl implements SysLogService {

    /** 系统日志数据访问对象 */
    @Autowired
    private SysLogMapper logMapper;

    /**
     * 新增操作日志
     * <p>记录用户在系统中的关键操作，便于安全审计和问题追踪</p>
     *
     * @param log 日志实体对象
     */
    @Override
    public void add(SysLog log) {
        logMapper.insert(log);
    }

    /**
     * 分页查询操作日志列表
     * <p>使用PageHelper插件实现物理分页，支持多条件筛选</p>
     *
     * @param username  操作用户名（模糊查询）
     * @param operation 操作描述（模糊查询）
     * @param startTime 起始时间
     * @param endTime   截止时间
     * @param pageNum   当前页码
     * @param pageSize  每页条数
     * @return 分页结果
     */
    @Override
    public PageResult<SysLog> findList(String username, String operation,
                                        String startTime, String endTime,
                                        int pageNum, int pageSize) {
        /* 使用PageHelper开启分页 */
        PageHelper.startPage(pageNum, pageSize);
        /* 执行带条件的查询 */
        List<SysLog> list = logMapper.findList(username, operation, startTime, endTime);
        /* 包装分页信息并返回 */
        PageInfo<SysLog> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo.getTotal(), pageInfo.getList());
    }
}
