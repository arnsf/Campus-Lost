package com.itheima.found.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 图片上传结果：同时返回完整访问地址与相对路径。
 * <p>
 * url 供前端直接展示，path 用于落库，避免把域名写死进数据库。
 */
@Schema(description = "图片上传结果")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UploadVO {

    @Schema(description = "可直接访问的完整地址，前端 <img src> 与 el-image 直接使用",
            example = "http://localhost:8080/upload/2026/12/6f1c2d9e0a4b4c8f9d3e2a1b0c9d8e7f.png")
    private String url;

    @Schema(description = "相对访问路径，落库使用，避免把域名写死在数据库里",
            example = "/upload/2026/12/6f1c2d9e0a4b4c8f9d3e2a1b0c9d8e7f.png")
    private String path;
}