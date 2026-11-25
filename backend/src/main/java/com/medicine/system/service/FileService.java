package com.medicine.system.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传服务接口
 */
public interface FileService {

    /**
     * 上传文件
     * @param file 上传的文件
     * @return 文件的相对访问路径
     */
    String upload(MultipartFile file);
}
