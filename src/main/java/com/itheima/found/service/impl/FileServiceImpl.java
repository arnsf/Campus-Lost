package com.itheima.found.service.impl;

import com.itheima.found.common.exception.BusinessException;
import com.itheima.found.service.FileService;
import com.itheima.found.vo.UploadVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 文件上传业务实现：把图片按「年/月」目录保存到本地磁盘。
 * <p>
 * 上传过程做三重校验：大小、扩展名白名单、文件头特征；
 * 文件名使用 UUID 重新生成，避免重名与路径穿越。
 */
@Slf4j
@Service
public class FileServiceImpl implements FileService {

    /** 允许上传的图片扩展名白名单 */
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp", "bmp");

    /** 上传目录的按年/月分层格式，避免单目录文件过多 */
    private static final DateTimeFormatter DATE_DIR = DateTimeFormatter.ofPattern("yyyy/MM");

    /**
     * 常见图片格式的文件头（magic number）特征，用于校验真实类型，
     * 防止把 .jpg 后缀的脚本或文本文件当作图片存进来。
     */
    private static final Map<String, byte[]> MAGIC_NUMBERS = Map.of(
            "jpg", new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF},
            "png", new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A},
            "gif", new byte[]{'G', 'I', 'F', '8'}
    );

    /** 上传目录：默认项目根目录下的 upload */
    @Value("${file.upload-dir:./upload}")
    private String uploadDir;

    /** 单文件大小上限：默认 5MB */
    @Value("${file.max-size-bytes:5242880}")
    private long maxSizeBytes;

    /** 上传单张图片：校验通过后落盘并返回可直接访问的 URL */
    @Override
    public UploadVO upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(400, "请选择要上传的图片");
        }
        if (file.getSize() > maxSizeBytes) {
            throw new BusinessException(400, "图片大小不能超过 " + (maxSizeBytes / 1024 / 1024) + "MB");
        }
        String ext = extractExtension(file.getOriginalFilename());
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new BusinessException(400, "仅支持 jpg/jpeg/png/gif/webp/bmp 格式的图片");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
            throw new BusinessException(400, "仅支持常见图片格式");
        }
        verifyRealImageType(file, ext);

        String datePath = LocalDate.now().format(DATE_DIR);
        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        Path dir = Paths.get(uploadDir, datePath.split("/")).toAbsolutePath().normalize();
        try {
            Files.createDirectories(dir);
            file.transferTo(dir.resolve(fileName).toFile());
        } catch (IOException e) {
            log.error("图片保存失败", e);
            throw new BusinessException(500, "图片上传失败，请稍后重试");
        }
        // 落库只存相对路径，域名不写进数据库；绝对地址由请求实时推导
        String path = "/upload/" + datePath + "/" + fileName;
        return new UploadVO(buildAbsoluteUrl(path), path);
    }

    /** 按访问路径删除本地图片文件：仅处理 /upload/ 前缀且限定在上传根目录内 */
    @Override
    public void deleteByUrl(String url) {
        if (url == null || !url.startsWith("/upload/")) {
            return;
        }
        Path base = Paths.get(uploadDir).toAbsolutePath().normalize();
        Path target = base.resolve(url.substring("/upload/".length())).normalize();
        if (!target.startsWith(base)) {
            return;
        }
        try {
            Files.deleteIfExists(target);
        } catch (IOException e) {
            log.warn("删除图片文件失败: {}", url, e);
        }
    }

    /**
     * 依据当前请求推导绝对地址（自动识别协议、域名与上下文路径，
     * 配合 server.forward-headers-strategy=framework 可正确穿透 Nginx 反向代理）。
     * 推导失败时退回相对路径，不影响主流程。
     */
    private String buildAbsoluteUrl(String path) {
        try {
            String base = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
            return base + path;
        } catch (IllegalStateException e) {
            log.debug("当前线程无请求上下文，绝对地址推导失败，返回相对路径");
            return path;
        }
    }

    /** 从原始文件名中取出小写扩展名，无法解析时返回空串 */
    private String extractExtension(String originalName) {
        if (originalName == null || !originalName.contains(".")) {
            return "";
        }
        return originalName.substring(originalName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }

    /**
     * 校验文件真实类型：读取文件头字节与已知图片特征比对。
     * webp / bmp 的特征较弱，只在能识别出图片容器时才放行。
     */
    private void verifyRealImageType(MultipartFile file, String ext) {
        byte[] header = new byte[12];
        int read;
        try (InputStream in = file.getInputStream()) {
            read = in.read(header);
        } catch (IOException e) {
            log.warn("读取上传文件头失败", e);
            throw new BusinessException(400, "文件读取失败，请重新上传");
        }
        if (read < 4) {
            throw new BusinessException(400, "文件内容为空或不是有效图片");
        }
        boolean valid = switch (ext) {
            case "jpg", "jpeg" -> startsWith(header, MAGIC_NUMBERS.get("jpg"));
            case "png" -> startsWith(header, MAGIC_NUMBERS.get("png"));
            case "gif" -> startsWith(header, MAGIC_NUMBERS.get("gif"));
            case "webp" -> header[0] == 'R' && header[1] == 'I' && header[2] == 'F' && header[3] == 'F'
                    && header[8] == 'W' && header[9] == 'E' && header[10] == 'B' && header[11] == 'P';
            case "bmp" -> header[0] == 'B' && header[1] == 'M';
            default -> false;
        };
        if (!valid) {
            throw new BusinessException(400, "文件内容与图片格式不符，请重新上传");
        }
    }

    /** 判断文件头字节是否以指定的图片特征码开头 */
    private boolean startsWith(byte[] header, byte[] magic) {
        if (header.length < magic.length) {
            return false;
        }
        for (int i = 0; i < magic.length; i++) {
            if (header[i] != magic[i]) {
                return false;
            }
        }
        return true;
    }
}