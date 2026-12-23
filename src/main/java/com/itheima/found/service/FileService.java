package com.itheima.found.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileService {

    /**
     * 上传图片，返回访问路径（/upload/yyyy/MM/xxx.ext）
     */
    String upload(MultipartFile file);

    /**
     * 按访问路径删除本地文件（不存在或非法路径时静默忽略）
     */
    void deleteByUrl(String url);
}
