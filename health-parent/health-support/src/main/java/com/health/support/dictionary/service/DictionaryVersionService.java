package com.health.support.dictionary.service;

import com.health.support.dictionary.dto.DictionaryVersionDTO;

import java.util.List;

/**
 * 字典版本服务接口
 */
public interface DictionaryVersionService {

    /**
     * 创建新版本
     *
     * @param dictionaryCode 字典代码
     * @param version 版本号
     * @return 版本DTO
     */
    DictionaryVersionDTO createVersion(String dictionaryCode, String version);

    /**
     * 发布版本
     *
     * @param dictionaryCode 字典代码
     * @param version 版本号
     * @param changeLog 变更说明
     * @return 版本DTO
     */
    DictionaryVersionDTO publishVersion(String dictionaryCode, String version, String changeLog);

    /**
     * 获取字典的所有版本
     *
     * @param dictionaryCode 字典代码
     * @return 版本列表
     */
    List<DictionaryVersionDTO> listByDictionaryCode(String dictionaryCode);

    /**
     * 获取指定版本
     *
     * @param dictionaryCode 字典代码
     * @param version 版本号
     * @return 版本DTO
     */
    DictionaryVersionDTO getByDictionaryCodeAndVersion(String dictionaryCode, String version);

    /**
     * 获取最新版本
     *
     * @param dictionaryCode 字典代码
     * @return 版本DTO
     */
    DictionaryVersionDTO getLatestVersion(String dictionaryCode);

    /**
     * 获取最新已发布版本
     *
     * @param dictionaryCode 字典代码
     * @return 版本DTO
     */
    DictionaryVersionDTO getLatestPublishedVersion(String dictionaryCode);

    /**
     * 废弃版本
     *
     * @param dictionaryCode 字典代码
     * @param version 版本号
     * @return 版本DTO
     */
    DictionaryVersionDTO deprecateVersion(String dictionaryCode, String version);

    /**
     * 删除版本
     *
     * @param dictionaryCode 字典代码
     * @param version 版本号
     */
    void deleteVersion(String dictionaryCode, String version);

    /**
     * 生成下一个版本号
     *
     * @param dictionaryCode 字典代码
     * @return 新版本号
     */
    String generateNextVersion(String dictionaryCode);

    /**
     * 检查版本是否存在
     *
     * @param dictionaryCode 字典代码
     * @param version 版本号
     * @return 是否存在
     */
    boolean existsVersion(String dictionaryCode, String version);

    /**
     * 统计版本数量
     *
     * @param dictionaryCode 字典代码
     * @return 版本数量
     */
    long countByDictionaryCode(String dictionaryCode);
}
