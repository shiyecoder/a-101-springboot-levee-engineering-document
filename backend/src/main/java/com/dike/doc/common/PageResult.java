package com.dike.doc.common;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 分页查询结果封装类
 *
 * <p>该类用于统一封装分页查询接口返回的数据格式。</p>
 * <p>包含两个核心字段：</p>
 * <ul>
 *     <li>total - 符合查询条件的总记录数，用于前端计算总页数</li>
 *     <li>list - 当前页的数据列表</li>
 * </ul>
 * <p>标准分页响应格式如下：</p>
 * <pre>
 * {
 *     "total": 100,    // 总记录数
 *     "list": [...]    // 当前页数据列表
 * }
 * </pre>
 *
 * @param <T> 列表中元素的泛型类型
 * @author dike
 * @version 1.0
 */
@Data
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 符合查询条件的总记录数 */
    private long total;

    /** 当前页的数据列表 */
    private List<T> list;

    /**
     * 无参构造方法
     */
    public PageResult() {
    }

    /**
     * 全参构造方法
     *
     * @param total 总记录数
     * @param list  当前页数据列表
     */
    public PageResult(long total, List<T> list) {
        this.total = total;
        this.list = list;
    }

    /**
     * 静态工厂方法：创建分页结果对象
     *
     * <p>提供简洁的方式来构建分页结果，避免直接调用构造方法。</p>
     * <p>使用示例：</p>
     * <pre>
     *     PageResult&lt;User&gt; pageResult = PageResult.of(100L, userList);
     * </pre>
     *
     * @param total 总记录数
     * @param list  当前页数据列表
     * @param <T>   列表中元素的泛型类型
     * @return 封装好的分页结果对象
     */
    public static <T> PageResult<T> of(long total, List<T> list) {
        return new PageResult<>(total, list);
    }
}
