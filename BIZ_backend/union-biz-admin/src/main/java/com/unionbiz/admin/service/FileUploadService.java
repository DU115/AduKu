package com.unionbiz.admin.service;

import com.unionbiz.common.enums.ResultCodeEnum;
import com.unionbiz.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * 文件上传服务
 * <p>支持单图上传（含裁剪）、多图批量上传、视频上传</p>
 * <p>文件按日期目录存储，使用UUID防重名</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
public class FileUploadService {

    /** 允许的图片类型 */
    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of(
            "image/jpeg", "image/jpg", "image/png", "image/gif", "image/webp"
    );

    /** 允许的视频类型 */
    private static final Set<String> ALLOWED_VIDEO_TYPES = Set.of(
            "video/mp4", "video/quicktime", "video/x-msvideo", "video/webm"
    );

    /** 图片最大大小：5MB */
    private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024;

    /** 视频最大大小：100MB */
    private static final long MAX_VIDEO_SIZE = 100 * 1024 * 1024;

    /** 多图上传最大数量 */
    private static final int MAX_MULTI_IMAGE_COUNT = 10;

    @Value("${file.upload-path:./uploads}")
    private String uploadPath;

    @Value("${file.base-url:http://localhost:8080/uploads}")
    private String baseUrl;

    /**
     * 单图上传（支持裁剪）
     *
     * @param file   图片文件
     * @param x      裁剪起始X坐标
     * @param y      裁剪起始Y坐标
     * @param width  裁剪宽度
     * @param height 裁剪高度
     * @return 上传后的访问URL
     */
    public String uploadImage(MultipartFile file, Integer x, Integer y, Integer width, Integer height) {
        validateImage(file);
        String url = saveFile(file, "image");

        // 如果提供了裁剪参数，执行裁剪
        if (x != null && y != null && width != null && height != null && width > 0 && height > 0) {
            try {
                url = cropImage(file, x, y, width, height);
            } catch (Exception e) {
                log.warn("图片裁剪失败，返回原图URL: {}", e.getMessage());
            }
        }

        log.info("图片上传成功: {}", url);
        return url;
    }

    /**
     * 多图批量上传
     *
     * @param files 图片文件列表
     * @return 上传后的访问URL列表
     */
    public List<String> uploadImages(List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            throw new BusinessException(ResultCodeEnum.BAD_REQUEST.getCode(), "上传文件不能为空");
        }
        if (files.size() > MAX_MULTI_IMAGE_COUNT) {
            throw new BusinessException(ResultCodeEnum.BAD_REQUEST.getCode(),
                    "单次最多上传" + MAX_MULTI_IMAGE_COUNT + "张图片");
        }

        List<String> urls = new ArrayList<>();
        for (MultipartFile file : files) {
            validateImage(file);
            String url = saveFile(file, "image");
            urls.add(url);
        }
        log.info("多图上传成功，数量: {}", urls.size());
        return urls;
    }

    /**
     * 视频上传
     *
     * @param file 视频文件
     * @return 上传后的访问URL
     */
    public String uploadVideo(MultipartFile file) {
        validateVideo(file);
        String url = saveFile(file, "video");
        log.info("视频上传成功: {}", url);
        return url;
    }

    /**
     * 删除上传的文件
     *
     * @param fileUrl 文件访问URL
     */
    public void deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isBlank()) {
            throw new BusinessException(ResultCodeEnum.BAD_REQUEST.getCode(), "文件URL不能为空");
        }

        try {
            // 从URL中提取相对路径
            String relativePath = fileUrl.replace(baseUrl, "").replaceFirst("^/", "");
            Path filePath = Paths.get(uploadPath, relativePath);
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                log.info("文件删除成功: {}", fileUrl);
            } else {
                log.warn("文件不存在，无法删除: {}", fileUrl);
            }
        } catch (IOException e) {
            log.error("文件删除失败: {}", fileUrl, e);
            throw new BusinessException(ResultCodeEnum.OPERATION_FAILED.getCode(), "文件删除失败");
        }
    }

    /**
     * 校验图片文件
     */
    private void validateImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCodeEnum.BAD_REQUEST.getCode(), "上传文件不能为空");
        }
        String contentType = file.getContentType();
        if (!ALLOWED_IMAGE_TYPES.contains(contentType)) {
            throw new BusinessException(ResultCodeEnum.FILE_TYPE_ERROR.getCode(),
                    "不支持的图片类型: " + contentType + "，仅支持 JPG/PNG/GIF/WebP");
        }
        if (file.getSize() > MAX_IMAGE_SIZE) {
            throw new BusinessException(ResultCodeEnum.FILE_SIZE_EXCEED.getCode(),
                    "图片大小不能超过5MB");
        }
    }

    /**
     * 校验视频文件
     */
    private void validateVideo(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCodeEnum.BAD_REQUEST.getCode(), "上传文件不能为空");
        }
        String contentType = file.getContentType();
        if (!ALLOWED_VIDEO_TYPES.contains(contentType)) {
            throw new BusinessException(ResultCodeEnum.FILE_TYPE_ERROR.getCode(),
                    "不支持的视频类型: " + contentType + "，仅支持 MP4/MOV/AVI/WebM");
        }
        if (file.getSize() > MAX_VIDEO_SIZE) {
            throw new BusinessException(ResultCodeEnum.FILE_SIZE_EXCEED.getCode(),
                    "视频大小不能超过100MB");
        }
    }

    /**
     * 保存文件到本地存储
     *
     * @param file      文件
     * @param directory 子目录（image/video）
     * @return 访问URL
     */
    private String saveFile(MultipartFile file, String directory) {
        try {
            // 生成日期目录：image/2026/06/14/
            String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String relativePath = directory + "/" + dateDir;

            // 创建目录
            Path targetDir = Paths.get(uploadPath, relativePath);
            Files.createDirectories(targetDir);

            // 生成UUID文件名
            String originalFilename = file.getOriginalFilename();
            String extension = getExtension(originalFilename);
            String newFilename = UUID.randomUUID().toString().replace("-", "") + extension;

            // 保存文件（使用 Files.copy 代替 transferTo，避免相对路径解析到 Tomcat 临时目录）
            Path targetPath = targetDir.resolve(newFilename);
            try (InputStream is = file.getInputStream()) {
                Files.copy(is, targetPath, StandardCopyOption.REPLACE_EXISTING);
            }

            // 返回访问URL
            return baseUrl + "/" + relativePath + "/" + newFilename;
        } catch (IOException e) {
            log.error("文件保存失败", e);
            throw new BusinessException(ResultCodeEnum.FILE_UPLOAD_FAILED.getCode(), "文件保存失败: " + e.getMessage());
        }
    }

    /**
     * 图片裁剪
     */
    private String cropImage(MultipartFile file, int x, int y, int width, int height) throws IOException {
        try (InputStream is = file.getInputStream()) {
            BufferedImage originalImage = ImageIO.read(is);
            if (originalImage == null) {
                throw new IOException("无法读取图片");
            }

            // 边界校验
            int cropX = Math.max(0, x);
            int cropY = Math.max(0, y);
            int cropWidth = Math.min(width, originalImage.getWidth() - cropX);
            int cropHeight = Math.min(height, originalImage.getHeight() - cropY);

            if (cropWidth <= 0 || cropHeight <= 0) {
                log.warn("裁剪参数无效，返回原图");
                return saveFile(file, "image");
            }

            // 执行裁剪
            BufferedImage croppedImage = originalImage.getSubimage(cropX, cropY, cropWidth, cropHeight);

            // 保存裁剪后的图片
            String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String relativePath = "image/" + dateDir;
            Path targetDir = Paths.get(uploadPath, relativePath);
            Files.createDirectories(targetDir);

            String newFilename = UUID.randomUUID().toString().replace("-", "") + ".png";
            Path targetPath = targetDir.resolve(newFilename);
            ImageIO.write(croppedImage, "png", targetPath.toFile());

            String url = baseUrl + "/" + relativePath + "/" + newFilename;
            log.info("图片裁剪成功: x={}, y={}, w={}, h={} -> {}", x, y, width, height, url);
            return url;
        }
    }

    /**
     * 获取文件扩展名
     */
    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return ".bin";
        }
        return filename.substring(filename.lastIndexOf("."));
    }
}