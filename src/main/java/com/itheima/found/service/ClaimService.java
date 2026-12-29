package com.itheima.found.service;

import com.itheima.found.common.PageVO;
import com.itheima.found.dto.AuditDTO;
import com.itheima.found.dto.ClaimDTO;
import com.itheima.found.vo.ClaimVO;

import java.util.List;

/**
 * 认领业务：提交申请、审核、查询本人申请、查询物品申请与管理端分页流水。
 */
public interface ClaimService {

    /**
     * 提交认领申请：不能认领自己发布的信息；物品须处于待认领状态；
     * 同一用户对同一物品不可重复申请（被拒绝后可补充理由重新提交）。
     */
    ClaimVO submit(Long itemId, ClaimDTO dto);

    /**
     * 审核认领申请：通过时物品转为已认领、其余待审核申请自动拒绝；
     * 拒绝时物品保持待认领。仅发布者或管理员可审核。
     */
    ClaimVO audit(Long claimId, AuditDTO dto);

    /** 某物品的认领申请列表（仅发布者或管理员可见） */
    List<ClaimVO> listByItem(Long itemId);

    /** 当前登录用户提交的全部认领申请 */
    List<ClaimVO> listMine();

    /** 管理员：全局认领申请分页流水（status 可选，keyword 按物品标题或申请理由模糊） */
    PageVO<ClaimVO> adminPage(long page, long size, Integer status, String keyword);
}