package com.itheima.found.service;

import com.itheima.found.common.PageVO;
import com.itheima.found.dto.ItemDTO;
import com.itheima.found.dto.ItemQueryDTO;
import com.itheima.found.vo.ItemDetailVO;
import com.itheima.found.vo.ItemVO;

public interface LostItemService {

    ItemVO create(ItemDTO dto);

    ItemVO update(Long id, ItemDTO dto);

    /**
     * 关闭/下架信息：物品状态转为「已关闭」，待审核的认领申请一并拒绝。
     */
    ItemVO close(Long id);

    void delete(Long id);

    PageVO<ItemVO> page(ItemQueryDTO query);

    /**
     * 管理员物品分页（含已删除），便于追溯被发布者删除的帖子。
     * deleted：null 全部 / 0 未删 / 1 已删。
     */
    PageVO<ItemVO> adminPage(Integer type, Integer status, Integer deleted, String keyword, long page, long size);

    ItemDetailVO detail(Long id);
}
