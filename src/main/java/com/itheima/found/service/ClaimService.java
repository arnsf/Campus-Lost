package com.itheima.found.service;

import com.itheima.found.dto.AuditDTO;
import com.itheima.found.dto.ClaimDTO;
import com.itheima.found.vo.ClaimVO;

import java.util.List;

public interface ClaimService {

    ClaimVO submit(Long itemId, ClaimDTO dto);

    ClaimVO audit(Long claimId, AuditDTO dto);

    List<ClaimVO> listByItem(Long itemId);

    List<ClaimVO> listMine();
}
