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

    ItemDetailVO detail(Long id);
}
