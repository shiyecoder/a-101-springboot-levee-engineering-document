package com.dike.doc.mapper;

import com.dike.doc.entity.DocDownloadRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 文档下载记录 Mapper
 */
@Mapper
public interface DocDownloadRecordMapper {

    /** 新增下载记录 */
    int insert(DocDownloadRecord record);

    /** 分页查询某个用户的下载历史（关联查询文档信息） */
    List<DocDownloadRecord> findByUserId(@Param("userId") Long userId,
                                         @Param("docTitle") String docTitle);

    /** 查询某用户最近N条下载记录 */
    List<DocDownloadRecord> findRecentByUser(@Param("userId") Long userId,
                                             @Param("limit") int limit);

    /** 统计某用户下载总次数 */
    int countByUserId(@Param("userId") Long userId);

    /** 统计某用户下载过的不同文档数量 */
    int countDistinctDocByUserId(@Param("userId") Long userId);

    /** 全系统下载总次数（管理员可见） */
    int countTotal();

    /** 系统覆盖的流域数（DISTINCT river_basin） */
    int countDistinctRiverBasin();

    /** 全系统热门下载Top N（用于普通用户首页推荐） */
    List<Map<String, Object>> findHotDocs(@Param("limit") int limit);
}
