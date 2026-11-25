package com.dike.doc.controller;

import com.dike.doc.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

/**
 * 文件上传控制器
 *
 * <p>提供文件上传功能，包括：</p>
 * <ul>
 *     <li>通用文件上传 - 上传堤防工程相关文档（PDF、Word、Excel、CAD图纸等）</li>
 *     <li>头像上传 - 上传用户头像图片</li>
 * </ul>
 *
 * <p>文件存储策略：</p>
 * <ul>
 *     <li>文件存储在服务器本地磁盘，路径从配置文件中读取</li>
 *     <li>按年/月创建子目录（如：2026/03/），避免单目录文件过多</li>
 *     <li>使用UUID重命名文件，防止文件名冲突和中文文件名问题</li>
 *     <li>返回相对路径给前端，便于后续文档记录的文件路径存储</li>
 * </ul>
 *
 * @author dike
 * @version 1.0
 */
@RestController
@RequestMapping("/api/file")
public class FileController {

    /**
     * 文件上传根路径，从配置文件application.yml中读取
     * 例如：D:/基于springboot面向堤防工程文档管理系统的开发/
     */
    @Value("${file.upload.path}")
    private String uploadPath;

    /**
     * 通用文件上传接口
     *
     * <p>上传流程：</p>
     * <ol>
     *     <li>校验上传文件是否为空</li>
     *     <li>生成基于日期的子目录路径（yyyy/MM/）</li>
     *     <li>创建目录（如不存在）</li>
     *     <li>使用UUID生成唯一文件名，保留原始文件扩展名</li>
     *     <li>将文件写入目标路径</li>
     *     <li>返回文件的相对路径（如：/upload/2026/03/uuid.pdf）</li>
     * </ol>
     *
     * @param file 上传的文件（通过multipart/form-data提交）
     * @return 上传成功返回文件相对路径，失败返回错误信息
     */
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        // 校验文件是否为空
        if (file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }

        try {
            // 生成按年月划分的子目录路径，如：2026/03/
            String datePath = new SimpleDateFormat("yyyy/MM/").format(new Date());

            // 拼接完整的文件存储目录
            String dirPath = uploadPath + "/upload/" + datePath;
            File dir = new File(dirPath);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 获取原始文件的扩展名（如：.pdf、.docx）
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            // 使用UUID生成唯一文件名，避免文件名冲突
            String newFileName = UUID.randomUUID().toString().replaceAll("-", "") + extension;

            // 将上传的文件写入目标路径
            File destFile = new File(dirPath + newFileName);
            file.transferTo(destFile);

            // 返回相对路径，供前端存储到文档记录中
            String relativePath = "/upload/" + datePath + newFileName;
            return Result.success("上传成功", relativePath);

        } catch (IOException e) {
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 用户头像上传接口
     *
     * <p>与通用文件上传逻辑类似，但文件存储在专用的avatars/子目录下。</p>
     * <p>上传成功后返回头像的相对路径，前端可将其保存到用户信息中。</p>
     *
     * @param file 上传的头像图片文件
     * @return 上传成功返回头像相对路径，失败返回错误信息
     */
    @PostMapping("/uploadAvatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        // 校验文件是否为空
        if (file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }

        try {
            // 头像文件统一存储在avatars/子目录下，按年月进一步划分
            String datePath = new SimpleDateFormat("yyyy/MM/").format(new Date());

            // 拼接完整的头像存储目录
            String dirPath = uploadPath + "/avatars/" + datePath;
            File dir = new File(dirPath);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 获取原始文件扩展名
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            // 使用UUID生成唯一文件名
            String newFileName = UUID.randomUUID().toString().replaceAll("-", "") + extension;

            // 将头像文件写入目标路径
            File destFile = new File(dirPath + newFileName);
            file.transferTo(destFile);

            // 返回头像的相对路径
            String relativePath = "/avatars/" + datePath + newFileName;
            return Result.success("头像上传成功", relativePath);

        } catch (IOException e) {
            return Result.error("头像上传失败：" + e.getMessage());
        }
    }
}
