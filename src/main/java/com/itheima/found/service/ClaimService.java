package com.itheima.found.service;

import com.itheima.found.common.PageVO;
import com.itheima.found.dto.AuditDTO;
import com.itheima.found.dto.ClaimDTO;
import com.itheima.found.vo.ClaimVO;

import java.util.List;

public interface ClaimService {

    ClaimVO submit(Long itemId, ClaimDTO dto);

    ClaimVO audit(Long claimId, AuditDTO dto);

    List<ClaimVO> listByItem(Long itemId);

    List<ClaimVO> listMine();

    /** 管理员：全局认领申请分页流水（status 可选，keyword 按物品标题或申请理由模糊） */
    PageVO<ClaimVO> adminPage(long page, long size, Integer status, String keyword);
}
