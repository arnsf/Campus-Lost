package com.itheima.found.service;

import com.itheima.found.common.PageVO;
import com.itheima.found.dto.ReturnDTO;
import com.itheima.found.vo.ItemReturnVO;

public interface ReturnService {

    /** 发布者/管理员确认归还（物品状态流转为「已归还」） */
    ItemReturnVO confirmReturn(Long itemId, ReturnDTO dto);

    /** 查询某物品的归还记录（物品详情页展示用） */
    ItemReturnVO getByItem(Long itemId);

    /** 管理员：归还记录分页流水 */
    PageVO<ItemReturnVO> page(long page, long size, String keyword);
}
