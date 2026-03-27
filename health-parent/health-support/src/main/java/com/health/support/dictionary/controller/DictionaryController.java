package com.health.support.dictionary.controller;

import com.health.support.dictionary.dto.DictionaryDTO;
import com.health.support.dictionary.dto.DictionaryQueryRequest;
import com.health.support.dictionary.dto.DictionaryVersionDTO;
import com.health.support.dictionary.service.DictionaryImportService;
import com.health.support.dictionary.service.DictionaryService;
import com.health.support.metadata.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 数据字典管理 Controller
 * <p>
 * 提供数据字典的 REST API 接口，包括字典的增删改查、发布、版本管理等操作。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/config-center/dictionaries")
@RequiredArgsConstructor
@Tag(name = "数据字典管理", description = "数据字典的增删改查和版本管理")
public class DictionaryController {

    private final DictionaryService dictionaryService;
    private final DictionaryImportService dictionaryImportService;

    // ==================== CRUD 操作 ====================

    /**
     * 获取字典列表
     * <p>
     * 支持分页查询和多条件筛选，包括编码、名称、类型、状态等。
     * </p>
     *
     * @param request 查询请求参数
     * @return 分页的字典列表
     */
    @Operation(summary = "获取字典列表", description = "分页查询数据字典列表，支持多条件筛选")
    @GetMapping
    public Result<Page<DictionaryDTO>> list(@Valid DictionaryQueryRequest request) {
        log.debug("查询字典列表: {}", request);
        Page<DictionaryDTO> page = dictionaryService.list(request);
        return Result.success(page);
    }

    /**
     * 创建字典
     * <p>
     * 创建一个新的数据字典，字典编码必须唯一。
     * </p>
     *
     * @param dto 字典数据传输对象
     * @return 创建后的字典信息
     */
    @Operation(summary = "创建字典", description = "创建新的数据字典")
    @PostMapping
    public Result<DictionaryDTO> create(
            @Parameter(description = "字典信息") @RequestBody @Valid DictionaryDTO dto) {
        log.info("创建字典: code={}, name={}", dto.getCode(), dto.getName());
        DictionaryDTO result = dictionaryService.create(dto);
        return Result.success("创建成功", result);
    }

    /**
     * 获取字典详情
     * <p>
     * 根据字典编码获取字典的详细信息。
     * </p>
     *
     * @param code 字典编码
     * @return 字典详情
     */
    @Operation(summary = "获取字典详情", description = "根据字典编码获取字典详细信息")
    @GetMapping("/{code}")
    public Result<DictionaryDTO> getByCode(
            @Parameter(description = "字典编码") @PathVariable String code) {
        log.debug("获取字典详情: code={}", code);
        DictionaryDTO dto = dictionaryService.getByCode(code);
        return Result.success(dto);
    }

    /**
     * 更新字典
     * <p>
     * 更新指定字典的基本信息，不包括条目数据。
     * </p>
     *
     * @param code 字典编码
     * @param dto  字典数据传输对象
     * @return 更新后的字典信息
     */
    @Operation(summary = "更新字典", description = "更新数据字典的基本信息")
    @PutMapping("/{code}")
    public Result<DictionaryDTO> update(
            @Parameter(description = "字典编码") @PathVariable String code,
            @Parameter(description = "字典信息") @RequestBody @Valid DictionaryDTO dto) {
        log.info("更新字典: code={}", code);
        DictionaryDTO result = dictionaryService.update(code, dto);
        return Result.success("更新成功", result);
    }

    /**
     * 删除字典
     * <p>
     * 删除指定的数据字典及其所有条目。已发布的字典不能直接删除。
     * </p>
     *
     * @param code 字典编码
     * @return 操作结果
     */
    @Operation(summary = "删除字典", description = "删除指定的数据字典及其所有条目")
    @DeleteMapping("/{code}")
    public Result<Void> delete(
            @Parameter(description = "字典编码") @PathVariable String code) {
        log.info("删除字典: code={}", code);
        dictionaryService.delete(code);
        return Result.success("删除成功", null);
    }

    // ==================== 业务操作 ====================

    /**
     * 发布字典
     * <p>
     * 将字典状态从草稿变更为已发布，并创建一个新的版本记录。
     * </p>
     *
     * @param code      字典编码
     * @param changeLog 变更日志（可选）
     * @return 发布后的字典信息
     */
    @Operation(summary = "发布字典", description = "发布数据字典，创建新版本")
    @PostMapping("/{code}/publish")
    public Result<DictionaryDTO> publish(
            @Parameter(description = "字典编码") @PathVariable String code,
            @Parameter(description = "变更日志") @RequestParam(required = false) String changeLog) {
        log.info("发布字典: code={}, changeLog={}", code, changeLog);
        DictionaryDTO result = dictionaryService.publish(code, changeLog);
        return Result.success("发布成功", result);
    }

    /**
     * 复制字典
     * <p>
     * 创建一个新的字典，并复制源字典的所有条目。
     * </p>
     *
     * @param code    源字典编码
     * @param newCode 新字典编码
     * @param newName 新字典名称
     * @return 新创建的字典信息
     */
    @Operation(summary = "复制字典", description = "复制数据字典及其所有条目")
    @PostMapping("/{code}/duplicate")
    public Result<DictionaryDTO> duplicate(
            @Parameter(description = "源字典编码") @PathVariable String code,
            @Parameter(description = "新字典编码") @RequestParam String newCode,
            @Parameter(description = "新字典名称") @RequestParam String newName) {
        log.info("复制字典: sourceCode={}, newCode={}, newName={}", code, newCode, newName);
        DictionaryDTO result = dictionaryService.duplicate(code, newCode, newName);
        return Result.success("复制成功", result);
    }

    // ==================== 版本管理 ====================

    /**
     * 获取字典版本历史
     * <p>
     * 获取指定字典的所有版本记录。
     * </p>
     *
     * @param code 字典编码
     * @return 版本历史列表
     */
    @Operation(summary = "获取字典版本历史", description = "获取指定字典的所有版本记录")
    @GetMapping("/{code}/versions")
    public Result<List<DictionaryVersionDTO>> getVersionHistory(
            @Parameter(description = "字典编码") @PathVariable String code) {
        log.debug("获取字典版本历史: code={}", code);
        List<DictionaryVersionDTO> versions = dictionaryService.getVersionHistory(code);
        return Result.success(versions);
    }

    /**
     * 获取字典指定版本
     * <p>
     * 获取指定字典的特定版本信息。
     * </p>
     *
     * @param code    字典编码
     * @param version 版本号
     * @return 版本信息
     */
    @Operation(summary = "获取字典指定版本", description = "获取指定字典的特定版本信息")
    @GetMapping("/{code}/versions/{version}")
    public Result<DictionaryVersionDTO> getVersion(
            @Parameter(description = "字典编码") @PathVariable String code,
            @Parameter(description = "版本号") @PathVariable String version) {
        log.debug("获取字典版本: code={}, version={}", code, version);
        DictionaryVersionDTO versionDTO = dictionaryService.getVersion(code, version);
        return Result.success(versionDTO);
    }

    // ==================== 导入导出 ====================

    /**
     * 导入字典数据
     * <p>
     * 从文件导入字典数据，支持 JSON 和 Excel 格式。
     * </p>
     *
     * @param code      字典编码
     * @param file      上传的文件
     * @param overwrite 是否覆盖已有数据
     * @return 导入结果
     */
    @Operation(summary = "导入字典数据", description = "从文件导入字典数据，支持 JSON 格式")
    @PostMapping(value = "/{code}/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<DictionaryImportService.ImportResult> importDictionary(
            @Parameter(description = "字典编码") @PathVariable String code,
            @Parameter(description = "上传文件") @RequestParam("file") MultipartFile file,
            @Parameter(description = "是否覆盖") @RequestParam(defaultValue = "false") boolean overwrite) {
        log.info("导入字典数据: code={}, file={}, overwrite={}", code, file.getOriginalFilename(), overwrite);
        try {
            String content = new String(file.getBytes());
            DictionaryImportService.ImportResult result = dictionaryImportService.importFromJson(content, code, overwrite);
            return Result.success("导入完成", result);
        } catch (Exception e) {
            log.error("导入字典数据失败", e);
            return Result.error(500, "导入失败: " + e.getMessage());
        }
    }

    /**
     * 从服务器目录导入字典
     * <p>
     * 从服务器指定目录批量导入字典数据。
     * </p>
     *
     * @param directoryPath 目录路径
     * @return 导入结果
     */
    @Operation(summary = "批量导入字典", description = "从服务器目录批量导入字典数据")
    @PostMapping("/import-directory")
    public Result<Map<String, DictionaryImportService.ImportResult>> importFromDirectory(
            @Parameter(description = "目录路径") @RequestParam String directoryPath) {
        log.info("批量导入字典: directoryPath={}", directoryPath);
        Map<String, DictionaryImportService.ImportResult> results = dictionaryImportService.importFromDirectory(directoryPath);
        return Result.success("批量导入完成", results);
    }

    /**
     * 导入标准字典
     * <p>
     * 导入系统预置的标准字典（ICD-10、手术操作等）。
     * </p>
     *
     * @param type   字典类型（icd10/surgery/patient-attributes）
     * @param filePath 文件路径
     * @return 导入结果
     */
    @Operation(summary = "导入标准字典", description = "导入系统预置的标准字典")
    @PostMapping("/import-standard")
    public Result<DictionaryImportService.ImportResult> importStandardDictionary(
            @Parameter(description = "字典类型") @RequestParam String type,
            @Parameter(description = "文件路径") @RequestParam String filePath) {
        log.info("导入标准字典: type={}, filePath={}", type, filePath);
        DictionaryImportService.ImportResult result;
        switch (type.toLowerCase()) {
            case "icd10":
                result = dictionaryImportService.importIcd10(filePath);
                break;
            case "surgery":
                result = dictionaryImportService.importSurgery(filePath);
                break;
            case "patient-attributes":
                result = dictionaryImportService.importPatientAttributes(filePath);
                break;
            default:
                return Result.error(400, "不支持的字典类型: " + type);
        }
        return Result.success("导入完成", result);
    }

    /**
     * 导出字典数据
     * <p>
     * 导出字典及其条目数据，支持 JSON 和 Excel 格式。
     * </p>
     *
     * @param code    字典编码
     * @param version 版本号（可选，不传则导出当前版本）
     * @param format  导出格式（json/excel）
     * @return 导出的数据
     */
    @Operation(summary = "导出字典数据", description = "导出字典及其条目数据")
    @GetMapping("/{code}/export")
    public Result<Object> exportDictionary(
            @Parameter(description = "字典编码") @PathVariable String code,
            @Parameter(description = "版本号") @RequestParam(required = false) String version,
            @Parameter(description = "导出格式") @RequestParam(defaultValue = "json") String format) {
        log.info("导出字典数据: code={}, version={}, format={}", code, version, format);
        // TODO: 实现导出功能
        return Result.error(501, "导出功能暂未实现");
    }
}
