package com.itheima.found.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 发布 / 修改失物招领信息入参
 */
@Data
public class ItemDTO {

    /** 类型：1 失物（寻物启事）/ 2 招领（失物招领） */
    @NotNull(message = "类型不能为空")
    @Min(value = 1, message = "类型不正确")
    @Max(value = 2, message = "类型不正确")
    private Integer type;

    @NotBlank(message = "标题不能为空")
    @Size(max = 100, message = "标题长度不能超过100个字符")
    private String title;

    @Size(max = 5000, message = "描述长度过长")
    private String description;

    @NotNull(message = "分类不能为空")
    private Long categoryId;

    @NotBlank(message = "地点不能为空")
    @Size(max = 100, message = "地点长度不能超过100个字符")
    private String location;

    /** 丢失 / 拾获时间，ISO 格式：yyyy-MM-dd'T'HH:mm:ss */
    private LocalDateTime eventTime;

    @Size(max = 100, message = "联系方式长度不能超过100个字符")
    private String contact;
}
