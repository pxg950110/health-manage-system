package com.health.health.common.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/**
 * 文件工具类
 */
@Slf4j
public class FileUtils {

    private static final List<String> IMAGE_EXTENSIONS = Arrays.asList(
        "jpg", "jpeg", "png", "gif", "bmp", "webp"
    );
    private static final List<String> DOCUMENT_EXTENSIONS = Arrays.asList(
        "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt"
    );

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;
    private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024;

    /**
     * 获取文件扩展名
     */
    public static String getExtension(String filename) {
        if (StringUtils.isEmpty(filename)) {
            return "";
        }
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return "";
        }
        return filename.substring(lastDotIndex + 1).toLowerCase();
    }

    /**
     * 判断是否为图片文件
     */
    public static boolean isImage(String filename) {
        String extension = getExtension(filename);
        return IMAGE_EXTENSIONS.contains(extension);
    }

    /**
     * 判断是否为文档文件
     */
    public static boolean isDocument(String filename) {
        String extension = getExtension(filename);
        return DOCUMENT_EXTENSIONS.contains(extension);
    }

    /**
     * 格式化文件大小
     */
    public static String formatSize(long size) {
        if (size <= 0) {
            return "0 B";
        }
        if (size < 1024) {
            return size + " B";
        }
        if (size < 1024 * 1024) {
            return String.format("%.2f KB", size / 1024.0);
        }
        if (size < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", size / (1024.0 * 1024));
        }
        return String.format("%.2f GB", size / (1024.0 * 1024 * 1024));
    }

    /**
     * 生成新的文件名（UUID + 扩展名）
     */
    public static String generateFileName(String originalFilename) {
        String extension = getExtension(originalFilename);
        String uuid = StringUtils.uuid();
        return StringUtils.isEmpty(extension) ? uuid : uuid + "." + extension;
    }

    /**
     * 判断MultipartFile是否为图片
     */
    public static boolean isImage(MultipartFile file) {
        return file != null && file.getOriginalFilename() != null
            && isImage(file.getOriginalFilename());
    }

    /**
     * 判断文件大小是否合法
     */
    public static boolean isValidSize(MultipartFile file) {
        return file != null && file.getSize() > 0 && file.getSize() <= MAX_FILE_SIZE;
    }

    /**
     * 获取文件的MIME类型
     */
    public static String getMimeType(String filename) {
        String extension = getExtension(filename);
        return switch (extension) {
            case "jpg", "jpeg" -> "image/jpeg";
            case "png" -> "image/png";
            case "gif" -> "image/gif";
            case "bmp" -> "image/bmp";
            case "webp" -> "image/webp";
            case "pdf" -> "application/pdf";
            case "txt" -> "text/plain";
            default -> "application/octet-stream";
        };
    }

    /**
     * 确保目录存在
     */
    public static void ensureDirectoryExists(String dirPath) throws IOException {
        if (StringUtils.isEmpty(dirPath)) {
            return;
        }
        Path path = Paths.get(dirPath);
        if (!Files.exists(path)) {
            Files.createDirectories(path);
            log.info("Directory created: {}", dirPath);
        }
    }

    /**
     * 判断文件是否存在
     */
    public static boolean exists(String filePath) {
        if (StringUtils.isEmpty(filePath)) {
            return false;
        }
        return Files.exists(Paths.get(filePath));
    }

    private FileUtils() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
