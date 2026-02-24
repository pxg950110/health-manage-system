package com.health.user.service;

import com.health.user.config.FileUploadConfig;
import com.health.user.entity.User;
import com.health.user.repository.UserRepository;
import com.health.health.common.context.UserContext;
import com.health.health.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 文件上传服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileUploadService {

    private final FileUploadConfig fileUploadConfig;
    private final UserRepository userRepository;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    /**
     * 上传用户头像
     */
    @Transactional
    public Map<String, String> uploadAvatar(MultipartFile file) {
        // 验证文件
        validateImageFile(file);

        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        try {
            // 生成文件路径: avatars/yyyyMMdd/userId_uuid.jpg
            String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            String originalFilename = file.getOriginalFilename();
            String extension = getFileExtension(originalFilename);
            String newFileName = userId + "_" + UUID.randomUUID().toString().replace("-", "") + extension;
            String relativePath = "avatars/" + dateStr + "/" + newFileName;

            // 确保目录存在
            Path uploadPath = Paths.get(fileUploadConfig.getUploadDir(), "avatars", dateStr);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // 保存文件
            Path filePath = uploadPath.resolve(newFileName);
            Files.write(filePath, file.getBytes());

            // 生成访问URL
            String fileUrl = baseUrl + fileUploadConfig.getUploadPathPrefix() + "/" + relativePath.replace("\\", "/");

            // 更新用户头像URL
            User user = userRepository.findById(userId).orElseThrow(() -> new BusinessException("用户不存在"));
            if (user != null) {
                // 删除旧头像文件（可选）
                deleteOldAvatar(user.getAvatarUrl());

                user.setAvatarUrl(fileUrl);
                userRepository.save(user);
                log.info("用户头像更新成功: userId={}, avatarUrl={}", userId, fileUrl);
            }

            // 返回结果
            Map<String, String> result = new HashMap<>();
            result.put("url", fileUrl);
            result.put("filename", newFileName);
            result.put("relativePath", relativePath);

            return result;

        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new BusinessException("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 通用文件上传
     */
    public Map<String, String> uploadFile(MultipartFile file) {
        // 验证文件
        if (file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }

        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        try {
            // 生成文件路径: files/yyyyMMdd/uuid_originalName
            String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            String originalFilename = file.getOriginalFilename();
            String extension = getFileExtension(originalFilename);
            String newFileName = UUID.randomUUID().toString().replace("-", "") + extension;
            String relativePath = "files/" + dateStr + "/" + newFileName;

            // 确保目录存在
            Path uploadPath = Paths.get(fileUploadConfig.getUploadDir(), "files", dateStr);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // 保存文件
            Path filePath = uploadPath.resolve(newFileName);
            Files.write(filePath, file.getBytes());

            // 生成访问URL
            String fileUrl = baseUrl + fileUploadConfig.getUploadPathPrefix() + "/" + relativePath.replace("\\", "/");

            // 返回结果
            Map<String, String> result = new HashMap<>();
            result.put("url", fileUrl);
            result.put("filename", newFileName);
            result.put("relativePath", relativePath);
            result.put("originalName", originalFilename);
            result.put("size", String.valueOf(file.getSize()));

            return result;

        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new BusinessException("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 删除旧头像文件
     */
    private void deleteOldAvatar(String oldAvatarUrl) {
        if (oldAvatarUrl == null || oldAvatarUrl.isEmpty()) {
            return;
        }

        try {
            // 从URL中提取相对路径
            String prefix = fileUploadConfig.getUploadPathPrefix();
            if (oldAvatarUrl.contains(prefix)) {
                String relativePath = oldAvatarUrl.substring(oldAvatarUrl.indexOf(prefix) + prefix.length() + 1);
                Path oldFile = Paths.get(fileUploadConfig.getUploadDir(), relativePath);
                if (Files.exists(oldFile)) {
                    Files.delete(oldFile);
                    log.info("旧头像文件已删除: {}", oldFile);
                }
            }
        } catch (Exception e) {
            log.warn("删除旧头像文件失败: {}", e.getMessage());
        }
    }

    /**
     * 验证图片文件
     */
    private void validateImageFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BusinessException("只支持上传图片文件");
        }

        // 限制文件大小为5MB
        long maxSize = 5 * 1024 * 1024;
        if (file.getSize() > maxSize) {
            throw new BusinessException("文件大小不能超过5MB");
        }

        // 检查文件扩展名
        String originalFilename = file.getOriginalFilename();
        String extension = getFileExtension(originalFilename).toLowerCase();
        if (!extension.equals(".jpg") && !extension.equals(".jpeg")
                && !extension.equals(".png") && !extension.equals(".gif")
                && !extension.equals(".webp")) {
            throw new BusinessException("只支持 jpg、jpeg、png、gif、webp 格式的图片");
        }
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String filename) {
        if (filename == null || filename.isEmpty()) {
            return ".jpg";
        }
        int lastDotIndex = filename.lastIndexOf(".");
        if (lastDotIndex == -1) {
            return ".jpg";
        }
        return filename.substring(lastDotIndex);
    }
}
