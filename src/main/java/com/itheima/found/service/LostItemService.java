package com.itheima.found.service;

import com.itheima.found.common.PageVO;
import com.itheima.found.dto.ItemDTO;
import com.itheima.found.dto.ItemQueryDTO;
import com.itheima.found.vo.ItemDetailVO;
import com.itheima.found.vo.ItemVO;

public interface LostItemService {

    ItemVO create(ItemDTO dto);

    ItemVO update(Long id, ItemDTO dto);

    void delete(Long id);

    PageVO<ItemVO> page(ItemQueryDTO query);

    ItemDetailVO detail(Long id);
}
