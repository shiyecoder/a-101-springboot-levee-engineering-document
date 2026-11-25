package com.dike.doc.service;

import com.dike.doc.common.PageResult;
import com.dike.doc.entity.DocDownloadRecord;

import java.util.List;
import java.util.Map;

/**
 * 文档下载记录服务
 */
public interface DocDownloadRecordService {

    /** 记录一次下载 */
    void record(Long docId, Long userId, String username, String ip);

    /** 分页查询某个用户的下载历史 */
    PageResult<DocDownloadRecord> pageByUser(Long userId, String docTitle, int pageNum, int pageSize);

    /** 用户最近N条下载记录 */
    List<DocDownloadRecord> recentByUser(Long userId, int limit);

    /** 用户下载次数 */
    int countByUser(Long userId);

    /** 用户下载过的不同文档数 */
    int countDistinctDocByUser(Long userId);

    /** 全系统下载总次数 */
    int countTotal();

    /** 全系统覆盖流域数 */
    int countDistinctRiverBasin();

    /** 全系统热门下载Top N */
    List<Map<String, Object>> hotDocs(int limit);
}
