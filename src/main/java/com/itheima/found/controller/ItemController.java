package com.itheima.found.controller;

import com.itheima.found.common.PageVO;
import com.itheima.found.common.Result;
import com.itheima.found.dto.ItemDTO;
import com.itheima.found.dto.ItemQueryDTO;
import com.itheima.found.service.LostItemService;
import com.itheima.found.vo.ItemDetailVO;
import com.itheima.found.vo.ItemVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
public class ItemController {

    private final LostItemService lostItemService;

    /** 发布失物 / 招领信息 */
    @PostMapping
    public Result<ItemVO> create(@RequestBody @Valid ItemDTO dto) {
        return Result.success(lostItemService.create(dto));
    }

    /** 分页组合搜索（公开） */
    @GetMapping
    public Result<PageVO<ItemVO>> page(ItemQueryDTO query) {
        return Result.success(lostItemService.page(query));
    }

    /** 信息详情，含图片与留言（公开） */
    @GetMapping("/{id}")
    public Result<ItemDetailVO> detail(@PathVariable Long id) {
        return Result.success(lostItemService.detail(id));
    }

    /** 修改自己发布的信息（发布者 / 管理员） */
    @PutMapping("/{id}")
    public Result<ItemVO> update(@PathVariable Long id, @RequestBody @Valid ItemDTO dto) {
        return Result.success(lostItemService.update(id, dto));
    }

    /** 删除（逻辑删除，发布者 / 管理员） */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        lostItemService.delete(id);
        return Result.success();
    }
}
