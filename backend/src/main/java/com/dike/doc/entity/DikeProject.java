package com.dike.doc.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 堤防工程项目实体类
 * 用于存储堤防工程项目的基本信息，包括工程名称、所属流域、工程等级等
 * 是文档管理的核心关联对象，每个文档都归属于某个堤防工程项目
 */
@Data
public class DikeProject {

    /** 项目ID，主键，自增 */
    private Long id;

    /** 工程项目名称 */
    private String projectName;

    /** 所属流域，如：长江流域、黄河流域、淮河流域 */
    private String riverBasin;

    /** 工程等级，如：一等、二等、三等、四等、五等 */
    private String projectGrade;

    /** 工程长度（单位：公里），使用BigDecimal保证精度 */
    private BigDecimal projectLength;

    /** 建设单位名称 */
    private String buildUnit;

    /** 工程开始日期 */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "Asia/Shanghai")
    private Date startDate;

    /** 工程结束日期 */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "Asia/Shanghai")
    private Date endDate;

    /** 工程状态，如：规划中、在建、已竣工、维护中 */
    private String status;

    /** 工程描述信息 */
    private String description;

    /** 工程封面图片路径 */
    private String image;

    /** 流域图路径 */
    private String basinMap;

    /** 工程图路径 */
    private String engineeringMap;

    /** 创建人用户ID */
    private Long createBy;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date updateTime;
}
