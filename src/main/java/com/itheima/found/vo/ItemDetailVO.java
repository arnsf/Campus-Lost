package com.itheima.found.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Schema(description = "失物/招领信息详情：信息 + 图片 + 留言")
@Data
@EqualsAndHashCode(callSuper = true)
public class ItemDetailVO extends ItemVO {

    @Schema(description = "图片访问路径列表（按 sort 升序）")
    private List<String> images;

    @Schema(description = "留言列表（按时间升序，含发布者标识 isPublisher）")
    private List<CommentVO> comments;
}
