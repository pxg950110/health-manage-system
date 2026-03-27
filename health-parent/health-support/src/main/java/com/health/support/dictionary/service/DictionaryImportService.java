package com.health.support.dictionary.service;

import com.health.support.dictionary.dto.DictionaryDTO;
import com.health.support.dictionary.dto.DictionaryEntryDTO;

import java.util.List;
import java.util.Map;

/**
 * 数据字典导入服务接口
 * <p>
 * 提供从 JSON 文件导入字典数据的功能，支持 ICD-10、手术操作、患者属性等标准字典的导入。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
public interface DictionaryImportService {

    /**
     * 导入结果
     */
    record ImportResult(
        String dictionaryCode,
        int totalEntries,
        int importedEntries,
        int skippedEntries,
        List<String> errors
    ) {}

    /**
     * 从 JSON 文件导入字典数据
     *
     * @param filePath JSON 文件路径
     * @param dictionaryCode 字典编码
     * @param overwrite 是否覆盖已有数据
     * @return 导入结果
     */
    ImportResult importFromJsonFile(String filePath, String dictionaryCode, boolean overwrite);

    /**
     * 从 JSON 字符串导入字典数据
     *
     * @param jsonContent JSON 内容
     * @param dictionaryCode 字典编码
     * @param overwrite 是否覆盖已有数据
     * @return 导入结果
     */
    ImportResult importFromJson(String jsonContent, String dictionaryCode, boolean overwrite);

    /**
     * 批量导入目录下的所有字典文件
     *
     * @param directoryPath 目录路径
     * @return 各字典的导入结果
     */
    Map<String, ImportResult> importFromDirectory(String directoryPath);

    /**
     * 导入 ICD-10 字典
     *
     * @param filePath ICD-10 JSON 文件路径
     * @return 导入结果
     */
    ImportResult importIcd10(String filePath);

    /**
     * 导入手术操作字典
     *
     * @param filePath 手术操作 JSON 文件路径
     * @return 导入结果
     */
    ImportResult importSurgery(String filePath);

    /**
     * 导入患者属性字典
     *
     * @param filePath 患者属性 JSON 文件路径
     * @return 导入结果
     */
    ImportResult importPatientAttributes(String filePath);

    /**
     * 创建字典（如果不存在）
     *
     * @param dto 字典信息
     * @return 创建或获取的字典
     */
    DictionaryDTO getOrCreateDictionary(DictionaryDTO dto);

    /**
     * 批量导入字典条目
     *
     * @param dictionaryCode 字典编码
     * @param entries 条目列表
     * @param overwrite 是否覆盖已有条目
     * @return 导入的条目数量
     */
    int importEntries(String dictionaryCode, List<DictionaryEntryDTO> entries, boolean overwrite);
}
