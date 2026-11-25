package com.dike.doc.controller;

import com.dike.doc.common.PageResult;
import com.dike.doc.common.Result;
import com.dike.doc.entity.DocDownloadRecord;
import com.dike.doc.service.DocDownloadRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

/**
 * 文档下载记录控制器
 * 提供「我的下载记录」分页接口
 */
@RestController
@RequestMapping("/api/download-record")
public class DocDownloadRecordController {

    @Autowired
    private DocDownloadRecordService service;

    /** 当前登录用户的下载历史（分页） */
    @GetMapping("/my")
    public Result<PageResult<DocDownloadRecord>> myList(
            @RequestParam(required = false) String docTitle,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(service.pageByUser(userId, docTitle, pageNum, pageSize));
    }
}
