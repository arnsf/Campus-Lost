package com.itheima.found.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 失物/招领信息详情视图：信息 + 图片 + 留言
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ItemDetailVO extends ItemVO {

    /** 图片访问路径列表 */
    private List<String> images;

    /** 留言列表 */
    private List<CommentVO> comments;
}
