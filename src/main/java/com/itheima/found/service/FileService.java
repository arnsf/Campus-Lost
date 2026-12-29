package com.itheima.found.service;

import com.itheima.found.vo.UploadVO;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件业务：图片上传与按访问路径删除。
 */
public interface FileService {

    /**
     * 上传图片。
     *
     * @return 包含可直接访问的绝对地址与落库用的相对路径
     */
    UploadVO upload(MultipartFile file);

    /**
     * 按访问路径删除本地文件（不存在或非法路径时静默忽略）
     */
    void deleteByUrl(String url);
}