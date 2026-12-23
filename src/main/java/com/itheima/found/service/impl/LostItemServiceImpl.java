package com.itheima.found.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itheima.found.common.PageVO;
import com.itheima.found.common.exception.BusinessException;
import com.itheima.found.dto.ItemDTO;
import com.itheima.found.dto.ItemQueryDTO;
import com.itheima.found.entity.Category;
import com.itheima.found.entity.Comment;
import com.itheima.found.entity.ItemImage;
import com.itheima.found.entity.LostItem;
import com.itheima.found.entity.SysUser;
import com.itheima.found.mapper.CategoryMapper;
import com.itheima.found.mapper.CommentMapper;
import com.itheima.found.mapper.ItemImageMapper;
import com.itheima.found.mapper.LostItemMapper;
import com.itheima.found.mapper.SysUserMapper;
import com.itheima.found.service.FileService;
import com.itheima.found.service.LostItemService;
import com.itheima.found.util.UserContext;
import com.itheima.found.vo.CommentVO;
import com.itheima.found.vo.ItemDetailVO;
import com.itheima.found.vo.ItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LostItemServiceImpl implements LostItemService {

    private final LostItemMapper lostItemMapper;
    private final CategoryMapper categoryMapper;
    private final ItemImageMapper itemImageMapper;
    private final CommentMapper commentMapper;
    private final SysUserMapper sysUserMapper;
    private final FileService fileService;

    @Override
    public ItemVO create(ItemDTO dto) {
        Long userId = requireLogin();
        checkCategory(dto.getCategoryId());
        validateImageUrls(dto.getImageUrls());
        LostItem item = new LostItem();
        item.setUserId(userId);
        fillFields(item, dto);
        item.setStatus(0);
        LocalDateTime now = LocalDateTime.now();
        item.setCreatedAt(now);
        item.setUpdatedAt(now);
        item.setDeleted(0);
        lostItemMapper.insert(item);
        saveImages(item.getId(), dto.getImageUrls());
        return toVO(item);
    }

    @Override
    public ItemVO update(Long id, ItemDTO dto) {
        LostItem item = getExisting(id);
        checkOwner(item);
        checkCategory(dto.getCategoryId());
        validateImageUrls(dto.getImageUrls());
        fillFields(item, dto);
        item.setUpdatedAt(LocalDateTime.now());
        lostItemMapper.updateById(item);
        replaceImages(id, dto.getImageUrls());
        return toVO(item);
    }

    @Override
    public void delete(Long id) {
        LostItem item = getExisting(id);
        checkOwner(item);
        // 关联图片记录一并处理：逻辑删除物品，删除图片记录与物理文件
        List<ItemImage> images = itemImageMapper.selectList(
                new LambdaQueryWrapper<ItemImage>().eq(ItemImage::getItemId, id));
        // @TableLogic 逻辑删除：deleted = 1
        lostItemMapper.deleteById(id);
        itemImageMapper.delete(new LambdaQueryWrapper<ItemImage>().eq(ItemImage::getItemId, id));
        images.forEach(img -> fileService.deleteByUrl(img.getUrl()));
    }

    @Override
    public PageVO<ItemVO> page(ItemQueryDTO query) {
        long pageNo = (query.getPage() == null || query.getPage() < 1) ? 1L : query.getPage();
        long pageSize = (query.getSize() == null || query.getSize() < 1)
                ? 10L : Math.min(query.getSize(), 100L);

        LambdaQueryWrapper<LostItem> wrapper = new LambdaQueryWrapper<>();
        if (query.getType() != null) {
            wrapper.eq(LostItem::getType, query.getType());
        }
        if (query.getCategoryId() != null) {
            wrapper.eq(LostItem::getCategoryId, query.getCategoryId());
        }
        if (query.getStatus() != null) {
            wrapper.eq(LostItem::getStatus, query.getStatus());
        }
        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            wrapper.and(w -> w.like(LostItem::getTitle, keyword)
                    .or().like(LostItem::getLocation, keyword)
                    .or().like(LostItem::getDescription, keyword));
        }
        wrapper.orderByDesc(LostItem::getCreatedAt).orderByDesc(LostItem::getId);

        Page<LostItem> page = lostItemMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
        List<LostItem> items = page.getRecords();

        Set<Long> categoryIds = items.stream().map(LostItem::getCategoryId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> userIds = items.stream().map(LostItem::getUserId)
                .filter(Objects::nonNull).collect(Collectors.toSet());

        Map<Long, String> categoryNames = categoryIds.isEmpty() ? Collections.emptyMap()
                : categoryMapper.selectBatchIds(categoryIds).stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));
        Map<Long, String> publisherNames = userIds.isEmpty() ? Collections.emptyMap()
                : sysUserMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(SysUser::getId, this::displayName));

        List<ItemVO> records = items.stream()
                .map(item -> toVO(item, categoryNames.get(item.getCategoryId()), publisherNames.get(item.getUserId())))
                .collect(Collectors.toList());
        return new PageVO<>(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public ItemDetailVO detail(Long id) {
        LostItem item = getExisting(id);
        ItemDetailVO vo = new ItemDetailVO();
        BeanUtils.copyProperties(toVO(item), vo);

        List<String> images = itemImageMapper.selectList(new LambdaQueryWrapper<ItemImage>()
                        .eq(ItemImage::getItemId, id)
                        .orderByAsc(ItemImage::getSort)
                        .orderByAsc(ItemImage::getId))
                .stream().map(ItemImage::getUrl).collect(Collectors.toList());
        vo.setImages(images);

        List<Comment> comments = commentMapper.selectList(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getItemId, id)
                .orderByAsc(Comment::getCreatedAt)
                .orderByAsc(Comment::getId));
        Set<Long> commentUserIds = comments.stream().map(Comment::getUserId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> nicknames = commentUserIds.isEmpty() ? Collections.emptyMap()
                : sysUserMapper.selectBatchIds(commentUserIds).stream()
                .collect(Collectors.toMap(SysUser::getId, this::displayName));

        vo.setComments(comments.stream().map(c -> {
            CommentVO cv = new CommentVO();
            cv.setId(c.getId());
            cv.setItemId(c.getItemId());
            cv.setUserId(c.getUserId());
            cv.setNickname(nicknames.get(c.getUserId()));
            cv.setContent(c.getContent());
            cv.setParentId(c.getParentId());
            cv.setCreatedAt(c.getCreatedAt());
            cv.setIsPublisher(item.getUserId() != null && item.getUserId().equals(c.getUserId()));
            return cv;
        }).collect(Collectors.toList()));
        return vo;
    }

    // ---------------- 内部辅助 ----------------

    private void validateImageUrls(List<String> imageUrls) {
        if (imageUrls == null) {
            return;
        }
        for (String url : imageUrls) {
            if (url == null || !url.startsWith("/upload/")) {
                throw new BusinessException(400, "图片路径不合法");
            }
        }
    }

    private void saveImages(Long itemId, List<String> imageUrls) {
        if (imageUrls == null || imageUrls.isEmpty()) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        for (int i = 0; i < imageUrls.size(); i++) {
            ItemImage image = new ItemImage();
            image.setItemId(itemId);
            image.setUrl(imageUrls.get(i));
            image.setSort(i);
            image.setCreatedAt(now);
            itemImageMapper.insert(image);
        }
    }

    /**
     * 修改物品图片：null 表示不改；空列表表示清空；非空表示整体替换
     */
    private void replaceImages(Long itemId, List<String> imageUrls) {
        if (imageUrls == null) {
            return;
        }
        List<ItemImage> oldImages = itemImageMapper.selectList(
                new LambdaQueryWrapper<ItemImage>().eq(ItemImage::getItemId, itemId));
        itemImageMapper.delete(new LambdaQueryWrapper<ItemImage>().eq(ItemImage::getItemId, itemId));
        Set<String> kept = new HashSet<>(imageUrls);
        oldImages.stream().filter(img -> !kept.contains(img.getUrl()))
                .forEach(img -> fileService.deleteByUrl(img.getUrl()));
        saveImages(itemId, imageUrls);
    }

    private void fillFields(LostItem item, ItemDTO dto) {
        item.setType(dto.getType());
        item.setTitle(dto.getTitle().trim());
        item.setDescription(dto.getDescription());
        item.setCategoryId(dto.getCategoryId());
        item.setLocation(dto.getLocation().trim());
        item.setEventTime(dto.getEventTime());
        item.setContact(dto.getContact());
    }

    private Long requireLogin() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "未登录或令牌已失效");
        }
        return userId;
    }

    private LostItem getExisting(Long id) {
        LostItem item = lostItemMapper.selectById(id);
        if (item == null) {
            throw new BusinessException(404, "信息不存在");
        }
        return item;
    }

    private void checkOwner(LostItem item) {
        Long userId = requireLogin();
        if (!userId.equals(item.getUserId()) && !UserContext.isAdmin()) {
            throw new BusinessException(403, "无权限操作该信息");
        }
    }

    private void checkCategory(Long categoryId) {
        Category category = categoryMapper.selectById(categoryId);
        if (category == null) {
            throw new BusinessException(400, "分类不存在");
        }
    }

    private ItemVO toVO(LostItem item) {
        Category category = item.getCategoryId() == null ? null : categoryMapper.selectById(item.getCategoryId());
        SysUser user = item.getUserId() == null ? null : sysUserMapper.selectById(item.getUserId());
        return toVO(item, category == null ? null : category.getName(), user == null ? null : displayName(user));
    }

    private ItemVO toVO(LostItem item, String categoryName, String publisherName) {
        ItemVO vo = new ItemVO();
        vo.setId(item.getId());
        vo.setType(item.getType());
        vo.setTitle(item.getTitle());
        vo.setDescription(item.getDescription());
        vo.setCategoryId(item.getCategoryId());
        vo.setCategoryName(categoryName);
        vo.setLocation(item.getLocation());
        vo.setEventTime(item.getEventTime());
        vo.setStatus(item.getStatus());
        vo.setContact(item.getContact());
        vo.setUserId(item.getUserId());
        vo.setPublisherName(publisherName);
        vo.setCreatedAt(item.getCreatedAt());
        vo.setUpdatedAt(item.getUpdatedAt());
        return vo;
    }

    private String displayName(SysUser user) {
        return user.getNickname() != null ? user.getNickname() : user.getUsername();
    }
}
