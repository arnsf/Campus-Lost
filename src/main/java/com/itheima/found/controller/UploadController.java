package com.itheima.found.controller;

import com.itheima.found.common.Result;
import com.itheima.found.service.FileService;
import com.itheima.found.vo.UploadVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 图片上传接口：物品图片统一走这里上传到本地存储，
 * 返回完整访问地址（前端预览用）与相对路径（发布信息时落库用）。
 */
@Tag(name = "图片上传", description = "物品图片上传（本地存储）")
@RestController
@RequiredArgsConstructor
public class UploadController {

    private final FileService fileService;

    @Operation(summary = "上传图片",
            description = """
                    仅支持 jpg/jpeg/png/gif/webp/bmp，单张不超过 5MB。
                    返回 url（可直接放进 <img src> 的完整地址）与 path（落库用的相对路径）。
                    提交发布信息时，把 path 放进 imageUrls 数组即可。""")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/api/upload")
    public Result<UploadVO> upload(@Parameter(description = "图片文件") @RequestParam("file") MultipartFile file) {
        return Result.success(fileService.upload(file));
    }
}