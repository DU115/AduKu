package com.unionbiz.admin.controller;

import com.unionbiz.admin.service.FileUploadService;
import com.unionbiz.admin.security.RequiresPermission;
import com.unionbiz.common.dto.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 文件上传控制器
 * <p>支持单图上传（含裁剪）、多图批量上传、视频上传</p>
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/upload")
@RequiredArgsConstructor
@Tag(name = "文件上传", description = "文件上传接口，支持图片（含裁剪）、多图、视频上传")
public class FileUploadController {

    private final FileUploadService fileUploadService;

    /**
     * 单图上传（支持裁剪）
     */
    @PostMapping("/image")
    @RequiresPermission(value = "system:upload:image", description = "图片上传")
    @Operation(summary = "单图上传", description = "上传单张图片，支持通过x/y/width/height参数进行裁剪")
    public R<String> uploadImage(
            @Parameter(description = "图片文件", required = true)
            @RequestParam("file") MultipartFile file,
            @Parameter(description = "裁剪起始X坐标")
            @RequestParam(required = false) Integer x,
            @Parameter(description = "裁剪起始Y坐标")
            @RequestParam(required = false) Integer y,
            @Parameter(description = "裁剪宽度")
            @RequestParam(required = false) Integer width,
            @Parameter(description = "裁剪高度")
            @RequestParam(required = false) Integer height) {
        return R.ok(fileUploadService.uploadImage(file, x, y, width, height));
    }

    /**
     * 多图批量上传
     */
    @PostMapping("/images")
    @RequiresPermission(value = "system:upload:image", description = "图片上传")
    @Operation(summary = "多图批量上传", description = "批量上传图片，单次最多10张")
    public R<List<String>> uploadImages(
            @Parameter(description = "图片文件列表（最多10张）", required = true)
            @RequestParam("files") List<MultipartFile> files) {
        return R.ok(fileUploadService.uploadImages(files));
    }

    /**
     * 视频上传
     */
    @PostMapping("/video")
    @RequiresPermission(value = "system:upload:video", description = "视频上传")
    @Operation(summary = "视频上传", description = "上传视频文件，支持MP4/MOV/AVI/WebM格式，最大100MB")
    public R<String> uploadVideo(
            @Parameter(description = "视频文件", required = true)
            @RequestParam("file") MultipartFile file) {
        return R.ok(fileUploadService.uploadVideo(file));
    }

    /**
     * 删除上传的文件
     */
    @DeleteMapping("/delete")
    @RequiresPermission(value = "system:upload:delete", description = "删除上传文件")
    @Operation(summary = "删除文件", description = "根据文件URL删除已上传的文件")
    public R<Void> deleteFile(
            @Parameter(description = "文件访问URL", required = true)
            @RequestParam String fileUrl) {
        fileUploadService.deleteFile(fileUrl);
        return R.ok();
    }
}