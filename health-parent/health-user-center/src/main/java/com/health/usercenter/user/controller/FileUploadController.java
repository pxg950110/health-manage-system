package com.health.usercenter.user.controller;

import com.health.common.dto.Result;
import com.health.usercenter.user.service.FileUploadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 文件上传控制器
 */
@Slf4j
@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
@Tag(name = "文件上传接口", description = "支持图片等文件上传")
public class FileUploadController {

    private final FileUploadService fileUploadService;

    /**
     * 上传用户头像
     */
    @PostMapping("/upload-avatar")
    @Operation(summary = "上传用户头像", description = "上传并更新当前用户的头像")
    public Result<Map<String, String>> uploadAvatar(@RequestParam("file") MultipartFile file) {
        Map<String, String> result = fileUploadService.uploadAvatar(file);
        return Result.success("头像上传成功", result);
    }

    /**
     * 通用文件上传接口
     */
    @PostMapping("/upload")
    @Operation(summary = "通用文件上传", description = "上传文件并返回访问URL")
    public Result<Map<String, String>> uploadFile(@RequestParam("file") MultipartFile file) {
        Map<String, String> result = fileUploadService.uploadFile(file);
        return Result.success("文件上传成功", result);
    }
}

