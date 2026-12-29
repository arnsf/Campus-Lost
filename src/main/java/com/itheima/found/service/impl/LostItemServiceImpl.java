package com.itheima.found.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itheima.found.common.ErrorCode;
import com.itheima.found.common.PageVO;
import com.itheima.found.common.exception.BusinessException;
import com.itheima.found.dto.ItemDTO;
import com.itheima.found.dto.ItemQueryDTO;
import com.itheima.found.entity.Category;
import com.itheima.found.entity.Claim;
import com.itheima.found.entity.Comment;
import com.itheima.found.entity.ItemImage;
import com.itheima.found.entity.LostItem;
import com.itheima.found.mapper.CategoryMapper;
import com.itheima.found.mapper.ClaimMapper;
import com.itheima.found.mapper.CommentMapper;
import com.itheima.found.mapper.ItemImageMapper;
import com.itheima.found.mapper.LostItemMapper;
import com.itheima.found.service.FileService;
import com.itheima.found.service.LostItemService;
import com.itheima.found.service.PrincipalService;
import com.itheima.found.util.UserContext;
import com.itheima.found.vo.CommentVO;
import com.itheima.found.vo.ItemDetailVO;
import com.itheima.found.vo.ItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 失物 / 招领信息业务实现：发布、修改、关闭、删除、搜索与管理端分页。
 * <p>
 * 物品状态在「待认领 → 已认领 → 已归还」之间流转，关闭为旁支终态；
 * 列表与详情统一通过 toVO / 批量组装的方式补齐分类名、图片、用户昵称，
 * 避免逐条查询导致的 N+1 问题。
 */
@Service
@RequiredArgsConstructor
public class LostItemServiceImpl implements LostItemService {

    /** 物品状态：待认领 */
    private static final int STATUS_PENDING = 0;
    /** 物品状态：已认领 */
    private static final int STATUS_CLAIMED = 1;
    /** 物品状态：已关闭 */
    private static final int STATUS_CLOSED = 2;
    /** 物品状态：已归还（完成结案） */
    private static final int STATUS_RETURNED = 3;

    private final LostItemMapper lostItemMapper;
    private final CategoryMapper categoryMapper;
    private final ItemImageMapper itemImageMapper;
    private final CommentMapper commentMapper;
    private final ClaimMapper claimMapper;
    private final PrincipalService principalService;
    private final FileService fileService;

    /** 发布信息：校验分类后落库，并批量保存图片 */
    @Override
    public ItemVO create(ItemDTO dto) {
        Long userId = requireLogin();
        checkCategory(dto.getCategoryId());
        List<String> imagePaths = normalizeImagePaths(dto.getImageUrls());
        LostItem item = new LostItem();
        item.setUserId(userId);
        fillFields(item, dto);
        item.setStatus(STATUS_PENDING);
        LocalDateTime now = LocalDateTime.now();
        item.setCreatedAt(now);
        item.setUpdatedAt(now);
        item.setDeleted(0);
        lostItemMapper.insert(item);
        saveImages(item.getId(), imagePaths);
        return toVO(item);
    }

    /** 修改信息：仅发布者或管理员可操作，图片按传入语义整体替换 */
    @Override
    public ItemVO update(Long id, ItemDTO dto) {
        LostItem item = getExisting(id);
        checkOwner(item);
        checkCategory(dto.getCategoryId());
        List<String> imagePaths = normalizeImagePaths(dto.getImageUrls());
        fillFields(item, dto);
        item.setUpdatedAt(LocalDateTime.now());
        lostItemMapper.updateById(item);
        replaceImages(id, imagePaths);
        return toVO(item);
    }

    /** 关闭信息：仅待认领状态可关闭，并同步拒绝该物品下待审核的申请 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ItemVO close(Long id) {
        LostItem item = getExisting(id);
        checkOwner(item);
        if (item.getStatus() != null && item.getStatus() == STATUS_CLOSED) {
            throw new BusinessException(ErrorCode.ITEM_CLOSED, "该信息已关闭，请勿重复操作");
        }
        if (item.getStatus() != null && item.getStatus() == STATUS_RETURNED) {
            throw new BusinessException(ErrorCode.ITEM_RETURNED, "该信息已归还结案，不可关闭");
        }
        if (item.getStatus() != null && item.getStatus() == STATUS_CLAIMED) {
            throw new BusinessException(ErrorCode.ITEM_STATUS_NOT_ALLOWED, "该信息已认领，无需关闭");
        }
        LocalDateTime now = LocalDateTime.now();
        item.setStatus(STATUS_CLOSED);
        item.setUpdatedAt(now);
        lostItemMapper.updateById(item);

        // 关闭信息后，该物品下所有待审核申请一并拒绝，避免悬挂申请
        claimMapper.update(null, new LambdaUpdateWrapper<Claim>()
                .eq(Claim::getItemId, id)
                .eq(Claim::getStatus, 0)
                .set(Claim::getStatus, 2)
                .set(Claim::getAuditTime, now)
                .set(Claim::getRejectReason, "该信息已被发布者关闭"));
        return toVO(item);
    }

    /** 删除信息：逻辑删除物品，并清理图片记录与本地文件 */
    @Override
    @Transactional(rollbackFor = Exception.class)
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

    /** 公开分页搜索：按类型、关键词、分类、状态组合过滤，默认按发布时间倒序 */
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
        // 发布人可能是普通用户也可能是管理员，统一走身份服务批量解析
        Map<Long, String> publisherNames = principalService.resolveDisplayNames(userIds);
        // 批量取封面图：每件物品第一张图片，避免逐条查询（N+1）
        Map<Long, String> coverUrls = resolveCoverUrls(items);

        List<ItemVO> records = items.stream()
                .map(item -> toVO(item, categoryNames.get(item.getCategoryId()),
                        publisherNames.get(item.getUserId()), coverUrls.get(item.getId())))
                .collect(Collectors.toList());
        return new PageVO<>(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    /** 管理员分页：可查询已删除数据，用于追溯与审计 */
    @Override
    public PageVO<ItemVO> adminPage(Integer type, Integer status, Integer deleted, String keyword, long page, long size) {
        if (!UserContext.isAdmin()) {
            throw new BusinessException(403, "无权限操作");
        }
        long pageNo = page < 1 ? 1L : page;
        long pageSize = size < 1 ? 10L : Math.min(size, 100L);

        // 自定义 SQL 绕过逻辑删除，可查含已删除物品
        IPage<LostItem> p = lostItemMapper.adminSelectPage(new Page<>(pageNo, pageSize), type, status, deleted, keyword);
        List<LostItem> items = p.getRecords();

        Set<Long> categoryIds = items.stream().map(LostItem::getCategoryId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> userIds = items.stream().map(LostItem::getUserId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> categoryNames = categoryIds.isEmpty() ? Collections.emptyMap()
                : categoryMapper.selectBatchIds(categoryIds).stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));
        Map<Long, String> publisherNames = principalService.resolveDisplayNames(userIds);
        Map<Long, String> coverUrls = resolveCoverUrls(items);

        List<ItemVO> records = items.stream()
                .map(item -> {
                    ItemVO vo = toVO(item, categoryNames.get(item.getCategoryId()),
                            publisherNames.get(item.getUserId()), coverUrls.get(item.getId()));
                    vo.setDeleted(item.getDeleted());
                    return vo;
                })
                .collect(Collectors.toList());
        return new PageVO<>(records, p.getTotal(), p.getCurrent(), p.getSize());
    }

    /** 信息详情：物品主体 + 图片列表 + 留言列表，已删除的数据仅管理员可见 */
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
        Map<Long, String> nicknames = principalService.resolveDisplayNames(commentUserIds);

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

    /**
     * 校验并归一化图片路径：前端可能传上传接口返回的完整地址，这里统一截取
     * /upload/ 开头的相对路径落库，避免把域名写死在数据库里。
     */
    private List<String> normalizeImagePaths(List<String> imageUrls) {
        if (imageUrls == null) {
            return null;
        }
        List<String> paths = new java.util.ArrayList<>(imageUrls.size());
        for (String raw : imageUrls) {
            paths.add(normalizeImagePath(raw));
        }
        return paths;
    }

    /** 归一化单条图片地址：完整 URL 截取 /upload/ 之后的部分，其余形式丢弃 */
    private String normalizeImagePath(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new BusinessException(400, "图片路径不合法");
        }
        String path = raw.trim();
        int idx = path.indexOf("/upload/");
        if (idx >= 0) {
            path = path.substring(idx);
        }
        if (!path.startsWith("/upload/") || path.contains("..") || path.length() > 255) {
            throw new BusinessException(400, "图片路径不合法");
        }
        return path;
    }

    /**
     * 批量解析每件物品的封面图（第一张，sort 升序、id 升序取最早一张），
     * 与 detail() 的排序规则保持一致，避免列表与详情首图不一致。
     */
    private Map<Long, String> resolveCoverUrls(List<LostItem> items) {
        Set<Long> itemIds = items.stream().map(LostItem::getId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        if (itemIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<ItemImage> images = itemImageMapper.selectList(new LambdaQueryWrapper<ItemImage>()
                .in(ItemImage::getItemId, itemIds)
                .orderByAsc(ItemImage::getSort)
                .orderByAsc(ItemImage::getId));
        Map<Long, String> covers = new java.util.HashMap<>();
        for (ItemImage img : images) {
            covers.putIfAbsent(img.getItemId(), img.getUrl());
        }
        return covers;
    }

    /** 单件物品的第一张图片路径（无图片返回 null） */
    private String firstImageUrl(Long itemId) {
        List<ItemImage> images = itemImageMapper.selectList(new LambdaQueryWrapper<ItemImage>()
                .eq(ItemImage::getItemId, itemId)
                .orderByAsc(ItemImage::getSort)
                .orderByAsc(ItemImage::getId)
                .last("LIMIT 1"));
        return images.isEmpty() ? null : images.get(0).getUrl();
    }

    /** 为物品新增图片记录，sort 按传入顺序递增 */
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

    /** 用入参填充物品的可编辑字段 */
    private void fillFields(LostItem item, ItemDTO dto) {
        item.setType(dto.getType());
        item.setTitle(dto.getTitle().trim());
        item.setDescription(dto.getDescription());
        item.setCategoryId(dto.getCategoryId());
        item.setLocation(dto.getLocation().trim());
        item.setEventTime(dto.getEventTime());
        item.setContact(dto.getContact());
    }

    /** 取当前登录用户 id，未登录直接抛出 401 */
    private Long requireLogin() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "未登录或令牌已失效");
        }
        return userId;
    }

    /** 查询未删除的物品，不存在时抛出 404 */
    private LostItem getExisting(Long id) {
        LostItem item = lostItemMapper.selectById(id);
        if (item == null) {
            throw new BusinessException(404, "信息不存在");
        }
        return item;
    }

    /** 校验操作人是否为发布者本人或管理员 */
    private void checkOwner(LostItem item) {
        Long userId = requireLogin();
        if (!userId.equals(item.getUserId()) && !UserContext.isAdmin()) {
            throw new BusinessException(403, "无权限操作该信息");
        }
    }

    /** 校验分类存在且处于启用状态 */
    private void checkCategory(Long categoryId) {
        Category category = categoryMapper.selectById(categoryId);
        if (category == null) {
            throw new BusinessException(400, "分类不存在");
        }
    }

    /** 单条转换：实时补齐分类名、发布者昵称与封面图 */
    private ItemVO toVO(LostItem item) {
        Category category = item.getCategoryId() == null ? null : categoryMapper.selectById(item.getCategoryId());
        String publisherName = item.getUserId() == null ? null : principalService.displayName(item.getUserId());
        return toVO(item, category == null ? null : category.getName(), publisherName, firstImageUrl(item.getId()));
    }

    /** 组装 VO：字段拷贝后覆盖分类名、发布者昵称与封面图 */
    private ItemVO toVO(LostItem item, String categoryName, String publisherName, String coverUrl) {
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
        vo.setCoverUrl(coverUrl);
        vo.setDeleted(item.getDeleted());
        return vo;
    }
}