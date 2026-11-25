package com.dike.doc.service.impl;

import com.dike.doc.common.PageResult;
import com.dike.doc.entity.DocDownloadRecord;
import com.dike.doc.mapper.DocDownloadRecordMapper;
import com.dike.doc.service.DocDownloadRecordService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class DocDownloadRecordServiceImpl implements DocDownloadRecordService {

    @Autowired
    private DocDownloadRecordMapper mapper;

    @Override
    public void record(Long docId, Long userId, String username, String ip) {
        if (docId == null || userId == null) return;
        DocDownloadRecord r = new DocDownloadRecord();
        r.setDocId(docId);
        r.setUserId(userId);
        r.setUsername(username);
        r.setIp(ip);
        mapper.insert(r);
    }

    @Override
    public PageResult<DocDownloadRecord> pageByUser(Long userId, String docTitle, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<DocDownloadRecord> list = mapper.findByUserId(userId, docTitle);
        PageInfo<DocDownloadRecord> info = new PageInfo<>(list);
        return PageResult.of(info.getTotal(), info.getList());
    }

    @Override
    public List<DocDownloadRecord> recentByUser(Long userId, int limit) {
        return mapper.findRecentByUser(userId, limit);
    }

    @Override
    public int countByUser(Long userId) {
        return mapper.countByUserId(userId);
    }

    @Override
    public int countDistinctDocByUser(Long userId) {
        return mapper.countDistinctDocByUserId(userId);
    }

    @Override
    public int countTotal() {
        return mapper.countTotal();
    }

    @Override
    public int countDistinctRiverBasin() {
        return mapper.countDistinctRiverBasin();
    }

    @Override
    public List<Map<String, Object>> hotDocs(int limit) {
        return mapper.findHotDocs(limit);
    }
}
