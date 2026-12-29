package com.itheima.found.service;

import com.itheima.found.common.PageVO;
import com.itheima.found.dto.ItemDTO;
import com.itheima.found.dto.ItemQueryDTO;
import com.itheima.found.vo.ItemDetailVO;
import com.itheima.found.vo.ItemVO;

/**
 * 失物 / 招领信息业务：发布、修改、关闭、删除、分页搜索、管理端分页与详情。
 */
public interface LostItemService {

    /** 发布信息：登录用户发布，状态默认待认领，并保存图片 */
    ItemVO create(ItemDTO dto);

    /** 修改信息：仅发布者本人或管理员可操作，图片按 null / 空 / 非空语义处理 */
    ItemVO update(Long id, ItemDTO dto);

    /**
     * 关闭/下架信息：物品状态转为「已关闭」，待审核的认领申请一并拒绝。
     */
    ItemVO close(Long id);

    /** 删除信息（逻辑删除）：同时清理图片记录与本地文件 */
    void delete(Long id);

    /** 公开的分页组合搜索：按类型、关键词、分类、状态过滤 */
    PageVO<ItemVO> page(ItemQueryDTO query);

    /**
     * 管理员物品分页（含已删除），便于追溯被发布者删除的帖子。
     * deleted：null 全部 / 0 未删 / 1 已删。
     */
    PageVO<ItemVO> adminPage(Integer type, Integer status, Integer deleted, String keyword, long page, long size);

    /** 信息详情：信息主体 + 图片列表 + 留言列表 */
    ItemDetailVO detail(Long id);
}