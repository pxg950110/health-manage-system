package com.health.support.dictionary.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.support.dictionary.dto.DictionaryDTO;
import com.health.support.dictionary.dto.DictionaryEntryDTO;
import com.health.support.dictionary.entity.Dictionary;
import com.health.support.dictionary.entity.DictionaryEntry;
import com.health.support.dictionary.enums.DictionaryStatus;
import com.health.support.dictionary.enums.DictionaryType;
import com.health.support.dictionary.repository.DictionaryEntryRepository;
import com.health.support.dictionary.repository.DictionaryRepository;
import com.health.support.dictionary.service.DictionaryImportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * 数据字典导入服务实现
 *
 * @author health-system
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DictionaryImportServiceImpl implements DictionaryImportService {

    private final DictionaryRepository dictionaryRepository;
    private final DictionaryEntryRepository entryRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public ImportResult importFromJsonFile(String filePath, String dictionaryCode, boolean overwrite) {
        try {
            String content = Files.readString(Path.of(filePath));
            return importFromJson(content, dictionaryCode, overwrite);
        } catch (IOException e) {
            log.error("Failed to read file: {}", filePath, e);
            return new ImportResult(dictionaryCode, 0, 0, 0, List.of("Failed to read file: " + e.getMessage()));
        }
    }

    @Override
    @Transactional
    public ImportResult importFromJson(String jsonContent, String dictionaryCode, boolean overwrite) {
        List<String> errors = new ArrayList<>();
        int totalEntries = 0;
        int importedEntries = 0;
        int skippedEntries = 0;

        try {
            JsonNode root = objectMapper.readTree(jsonContent);
            List<DictionaryEntryDTO> entries = new ArrayList<>();

            // 解析不同格式的 JSON
            if (root.has("subcategories")) {
                // ICD-10 格式
                entries = parseIcd10Format(root);
            } else if (root.has("diseases")) {
                // 单个分类格式
                entries = parseDiseaseFormat(root, null);
            } else if (root.isArray()) {
                // 数组格式
                entries = parseArrayFormat(root);
            } else if (root.has("attributes")) {
                // 患者属性格式
                entries = parseAttributesFormat(root);
            }

            totalEntries = entries.size();

            // 导入条目
            importedEntries = importEntries(dictionaryCode, entries, overwrite);
            skippedEntries = totalEntries - importedEntries;

        } catch (Exception e) {
            log.error("Failed to parse JSON for dictionary: {}", dictionaryCode, e);
            errors.add("Failed to parse JSON: " + e.getMessage());
        }

        return new ImportResult(dictionaryCode, totalEntries, importedEntries, skippedEntries, errors);
    }

    @Override
    @Transactional
    public Map<String, ImportResult> importFromDirectory(String directoryPath) {
        Map<String, ImportResult> results = new HashMap<>();
        File directory = new File(directoryPath);

        if (!directory.isDirectory()) {
            results.put("error", new ImportResult("error", 0, 0, 0, List.of("Not a directory: " + directoryPath)));
            return results;
        }

        // 遍历目录下的 JSON 文件
        File[] files = directory.listFiles((dir, name) -> name.endsWith(".json"));
        if (files == null || files.length == 0) {
            return results;
        }

        for (File file : files) {
            String fileName = file.getName();
            String dictionaryCode = fileName.replace(".json", "");

            try {
                ImportResult result = importFromJsonFile(file.getAbsolutePath(), dictionaryCode, false);
                results.put(dictionaryCode, result);
            } catch (Exception e) {
                log.error("Failed to import file: {}", fileName, e);
                results.put(dictionaryCode, new ImportResult(dictionaryCode, 0, 0, 0, List.of(e.getMessage())));
            }
        }

        return results;
    }

    @Override
    @Transactional
    public ImportResult importIcd10(String filePath) {
        try {
            String content = Files.readString(Path.of(filePath));
            JsonNode root = objectMapper.readTree(content);

            // 创建或获取 ICD-10 字典
            DictionaryDTO dictionary = new DictionaryDTO();
            dictionary.setCode("icd10");
            dictionary.setName("ICD-10疾病编码字典");
            dictionary.setType(DictionaryType.STANDARD);
            dictionary.setDescription("国际疾病分类第十次修订版编码字典");
            getOrCreateDictionary(dictionary);

            List<DictionaryEntryDTO> entries = new ArrayList<>();

            // 解析 ICD-10 格式
            if (root.has("subcategories")) {
                entries = parseIcd10Format(root);
            } else if (root.has("category")) {
                entries = parseDiseaseFormat(root, null);
            }

            int imported = importEntries("icd10", entries, false);

            return new ImportResult("icd10", entries.size(), imported, entries.size() - imported, List.of());

        } catch (Exception e) {
            log.error("Failed to import ICD-10", e);
            return new ImportResult("icd10", 0, 0, 0, List.of(e.getMessage()));
        }
    }

    @Override
    @Transactional
    public ImportResult importSurgery(String filePath) {
        try {
            String content = Files.readString(Path.of(filePath));
            JsonNode root = objectMapper.readTree(content);

            // 创建或获取手术操作字典
            DictionaryDTO dictionary = new DictionaryDTO();
            dictionary.setCode("surgery");
            dictionary.setName("手术操作编码字典");
            dictionary.setType(DictionaryType.STANDARD);
            dictionary.setDescription("手术操作分类编码字典");
            getOrCreateDictionary(dictionary);

            List<DictionaryEntryDTO> entries = new ArrayList<>();

            // 解析手术操作格式
            if (root.has("subcategories")) {
                entries = parseIcd10Format(root);
            } else if (root.has("chapters")) {
                entries = parseChaptersFormat(root);
            }

            int imported = importEntries("surgery", entries, false);

            return new ImportResult("surgery", entries.size(), imported, entries.size() - imported, List.of());

        } catch (Exception e) {
            log.error("Failed to import surgery", e);
            return new ImportResult("surgery", 0, 0, 0, List.of(e.getMessage()));
        }
    }

    @Override
    @Transactional
    public ImportResult importPatientAttributes(String filePath) {
        try {
            String content = Files.readString(Path.of(filePath));
            JsonNode root = objectMapper.readTree(content);

            // 创建或获取患者属性字典
            DictionaryDTO dictionary = new DictionaryDTO();
            dictionary.setCode("patient-attributes");
            dictionary.setName("患者属性字典");
            dictionary.setType(DictionaryType.BUSINESS);
            dictionary.setDescription("患者基本属性分类字典");
            getOrCreateDictionary(dictionary);

            List<DictionaryEntryDTO> entries = new ArrayList<>();

            // 解析患者属性格式
            if (root.has("attributes")) {
                entries = parseAttributesFormat(root);
            }

            int imported = importEntries("patient-attributes", entries, false);

            return new ImportResult("patient-attributes", entries.size(), imported, entries.size() - imported, List.of());

        } catch (Exception e) {
            log.error("Failed to import patient attributes", e);
            return new ImportResult("patient-attributes", 0, 0, 0, List.of(e.getMessage()));
        }
    }

    @Override
    @Transactional
    public DictionaryDTO getOrCreateDictionary(DictionaryDTO dto) {
        Optional<Dictionary> existing = dictionaryRepository.findByCode(dto.getCode());

        if (existing.isPresent()) {
            Dictionary dict = existing.get();
            return toDTO(dict);
        }

        Dictionary dictionary = new Dictionary();
        dictionary.setCode(dto.getCode());
        dictionary.setName(dto.getName());
        dictionary.setType(dto.getType() != null ? dto.getType() : DictionaryType.CUSTOM);
        dictionary.setDescription(dto.getDescription());
        dictionary.setStatus(DictionaryStatus.DRAFT);
        dictionary.setCurrentVersion("v1.0");

        dictionary = dictionaryRepository.save(dictionary);
        return toDTO(dictionary);
    }

    @Override
    @Transactional
    public int importEntries(String dictionaryCode, List<DictionaryEntryDTO> entries, boolean overwrite) {
        if (entries == null || entries.isEmpty()) {
            return 0;
        }

        // 检查字典是否存在
        Optional<Dictionary> dictOpt = dictionaryRepository.findByCode(dictionaryCode);
        if (dictOpt.isEmpty()) {
            log.warn("Dictionary not found: {}", dictionaryCode);
            return 0;
        }

        int imported = 0;
        int sortOrder = 0;

        for (DictionaryEntryDTO dto : entries) {
            try {
                // 检查条目是否已存在
                Optional<DictionaryEntry> existing = entryRepository.findByDictionaryCodeAndCode(dictionaryCode, dto.getCode());

                DictionaryEntry entry;
                if (existing.isPresent()) {
                    if (overwrite) {
                        entry = existing.get();
                        updateEntryFromDTO(entry, dto);
                    } else {
                        continue; // 跳过已存在的条目
                    }
                } else {
                    entry = new DictionaryEntry();
                    entry.setDictionaryCode(dictionaryCode);
                    updateEntryFromDTO(entry, dto);
                }

                entry.setSortOrder(sortOrder++);
                entry.setIsStandard(true);
                entryRepository.save(entry);
                imported++;

            } catch (Exception e) {
                log.warn("Failed to import entry: {} - {}", dto.getCode(), e.getMessage());
            }
        }

        return imported;
    }

    // ==================== 私有方法 ====================

    private List<DictionaryEntryDTO> parseIcd10Format(JsonNode root) {
        List<DictionaryEntryDTO> entries = new ArrayList<>();

        if (root.has("category")) {
            // 添加分类作为父条目
            String categoryCode = root.get("category").asText();
            String[] parts = categoryCode.split(" ", 2);
            String code = parts[0];
            String name = parts.length > 1 ? parts[1] : "";

            DictionaryEntryDTO categoryEntry = new DictionaryEntryDTO();
            categoryEntry.setCode(code);
            categoryEntry.setName(name);
            categoryEntry.setDescription(root.has("description") ? root.get("description").asText() : null);
            categoryEntry.setLevel(1);
            categoryEntry.setParentCode(null);
            entries.add(categoryEntry);
        }

        if (root.has("subcategories")) {
            JsonNode subcategories = root.get("subcategories");
            for (JsonNode subcategory : subcategories) {
                String subcategoryCode = subcategory.has("code") ? subcategory.get("code").asText() : "";
                String subcategoryName = subcategory.has("name") ? subcategory.get("name").asText() : "";

                // 添加子分类
                DictionaryEntryDTO subcategoryEntry = new DictionaryEntryDTO();
                subcategoryEntry.setCode(subcategoryCode);
                subcategoryEntry.setName(subcategoryName);
                subcategoryEntry.setLevel(2);
                subcategoryEntry.setParentCode(entries.isEmpty() ? null : entries.get(0).getCode());
                entries.add(subcategoryEntry);

                // 添加疾病
                if (subcategory.has("diseases")) {
                    for (JsonNode disease : subcategory.get("diseases")) {
                        DictionaryEntryDTO diseaseEntry = new DictionaryEntryDTO();
                        diseaseEntry.setCode(disease.has("code") ? disease.get("code").asText() : "");
                        diseaseEntry.setName(disease.has("name") ? disease.get("name").asText() : "");
                        diseaseEntry.setDescription(disease.has("description") ? disease.get("description").asText() : null);
                        diseaseEntry.setLevel(3);
                        diseaseEntry.setParentCode(subcategoryCode);
                        entries.add(diseaseEntry);
                    }
                }
            }
        }

        return entries;
    }

    private List<DictionaryEntryDTO> parseDiseaseFormat(JsonNode root, String parentCode) {
        List<DictionaryEntryDTO> entries = new ArrayList<>();

        if (root.has("category")) {
            String category = root.get("category").asText();
            String[] parts = category.split(" ", 2);
            String code = parts[0];
            String name = parts.length > 1 ? parts[1] : "";

            DictionaryEntryDTO entry = new DictionaryEntryDTO();
            entry.setCode(code);
            entry.setName(name);
            entry.setDescription(root.has("description") ? root.get("description").asText() : null);
            entry.setLevel(1);
            entry.setParentCode(parentCode);
            entries.add(entry);
        }

        if (root.has("diseases")) {
            String parentCategoryCode = entries.isEmpty() ? parentCode : entries.get(0).getCode();
            for (JsonNode disease : root.get("diseases")) {
                DictionaryEntryDTO entry = new DictionaryEntryDTO();
                entry.setCode(disease.has("code") ? disease.get("code").asText() : "");
                entry.setName(disease.has("name") ? disease.get("name").asText() : "");
                entry.setDescription(disease.has("description") ? disease.get("description").asText() : null);
                entry.setLevel(2);
                entry.setParentCode(parentCategoryCode);
                entries.add(entry);
            }
        }

        return entries;
    }

    private List<DictionaryEntryDTO> parseArrayFormat(JsonNode root) {
        List<DictionaryEntryDTO> entries = new ArrayList<>();

        for (JsonNode node : root) {
            DictionaryEntryDTO entry = new DictionaryEntryDTO();
            entry.setCode(node.has("code") ? node.get("code").asText() : "");
            entry.setName(node.has("name") ? node.get("name").asText() : "");
            entry.setDescription(node.has("description") ? node.get("description").asText() : null);
            entry.setValue(node.has("value") ? node.get("value").asText() : null);
            entry.setLevel(node.has("level") ? node.get("level").asInt() : 1);
            entry.setParentCode(node.has("parentCode") ? node.get("parentCode").asText() : null);
            entries.add(entry);
        }

        return entries;
    }

    private List<DictionaryEntryDTO> parseChaptersFormat(JsonNode root) {
        List<DictionaryEntryDTO> entries = new ArrayList<>();

        if (root.has("chapters")) {
            for (JsonNode chapter : root.get("chapters")) {
                DictionaryEntryDTO chapterEntry = new DictionaryEntryDTO();
                chapterEntry.setCode(chapter.has("code") ? chapter.get("code").asText() : "");
                chapterEntry.setName(chapter.has("name") ? chapter.get("name").asText() : "");
                chapterEntry.setDescription(chapter.has("description") ? chapter.get("description").asText() : null);
                chapterEntry.setLevel(1);
                entries.add(chapterEntry);

                // 解析子章节
                if (chapter.has("sections")) {
                    for (JsonNode section : chapter.get("sections")) {
                        DictionaryEntryDTO sectionEntry = new DictionaryEntryDTO();
                        sectionEntry.setCode(section.has("code") ? section.get("code").asText() : "");
                        sectionEntry.setName(section.has("name") ? section.get("name").asText() : "");
                        sectionEntry.setLevel(2);
                        sectionEntry.setParentCode(chapterEntry.getCode());
                        entries.add(sectionEntry);
                    }
                }
            }
        }

        return entries;
    }

    private List<DictionaryEntryDTO> parseAttributesFormat(JsonNode root) {
        List<DictionaryEntryDTO> entries = new ArrayList<>();

        if (root.has("attributes")) {
            for (JsonNode attr : root.get("attributes")) {
                DictionaryEntryDTO entry = new DictionaryEntryDTO();
                entry.setCode(attr.has("code") ? attr.get("code").asText() : "");
                entry.setName(attr.has("name") ? attr.get("name").asText() : "");
                entry.setDescription(attr.has("description") ? attr.get("description").asText() : null);
                entry.setValue(attr.has("value") ? attr.get("value").asText() : null);
                entry.setLevel(1);
                entries.add(entry);

                // 解析选项
                if (attr.has("options")) {
                    for (JsonNode option : attr.get("options")) {
                        DictionaryEntryDTO optionEntry = new DictionaryEntryDTO();
                        optionEntry.setCode(option.has("code") ? option.get("code").asText() : "");
                        optionEntry.setName(option.has("name") ? option.get("name").asText() : "");
                        optionEntry.setValue(option.has("value") ? option.get("value").asText() : null);
                        optionEntry.setLevel(2);
                        optionEntry.setParentCode(entry.getCode());
                        entries.add(optionEntry);
                    }
                }
            }
        }

        return entries;
    }

    private void updateEntryFromDTO(DictionaryEntry entry, DictionaryEntryDTO dto) {
        entry.setCode(dto.getCode());
        entry.setName(dto.getName());
        entry.setDescription(dto.getDescription());
        entry.setValue(dto.getValue());
        entry.setShortName(dto.getShortName());
        entry.setParentCode(dto.getParentCode());
        entry.setLevel(dto.getLevel() != null ? dto.getLevel() : 1);
        entry.setIsEnabled(dto.getIsEnabled() != null ? dto.getIsEnabled() : true);
    }

    private DictionaryDTO toDTO(Dictionary dictionary) {
        DictionaryDTO dto = new DictionaryDTO();
        dto.setId(dictionary.getId());
        dto.setCode(dictionary.getCode());
        dto.setName(dictionary.getName());
        dto.setType(dictionary.getType());
        dto.setDescription(dictionary.getDescription());
        dto.setStatus(dictionary.getStatus());
        dto.setCurrentVersion(dictionary.getCurrentVersion());
        dto.setCreatedAt(dictionary.getCreatedAt());
        dto.setUpdatedAt(dictionary.getUpdatedAt());
        dto.setCreatedBy(dictionary.getCreatedBy());
        dto.setUpdatedBy(dictionary.getUpdatedBy());
        return dto;
    }
}
