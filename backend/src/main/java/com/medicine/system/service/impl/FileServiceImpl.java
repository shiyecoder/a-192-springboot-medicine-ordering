package com.medicine.system.service.impl;

import com.medicine.system.service.FileService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * 文件上传服务实现类
 */
@Service
public class FileServiceImpl implements FileService {

    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 上传文件：生成唯一文件名，保存到指定目录，返回相对路径
     */
    @Override
    public String upload(MultipartFile file) {
        if (file.isEmpty()) {
            throw new RuntimeException("上传文件不能为空");
        }

        // 获取原始文件名和后缀
        String originalFilename = file.getOriginalFilename();
        String suffix = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        // 使用UUID生成唯一文件名
        String newFilename = UUID.randomUUID().toString().replace("-", "") + suffix;

        // 创建上传目录（如果不存在）
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        // 保存文件
        try {
            File dest = new File(uploadPath + File.separator + newFilename);
            file.transferTo(dest);
        } catch (IOException e) {
            throw new RuntimeException("文件上传失败：" + e.getMessage());
        }

        // 返回相对访问路径
        return "/uploads/" + newFilename;
    }
}
