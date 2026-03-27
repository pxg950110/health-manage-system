package com.health.support.dictionary.service;

import com.health.support.dictionary.common.PageResult;
import com.health.support.dictionary.dto.*;

import java.util.List;

/**
 * 字典条目服务接口
 */
public interface DictionaryEntryService {

    /**
     * 创建条目
     *
     * @param request 创建请求
     * @return 条目DTO
     */
    DictionaryEntryDTO create(CreateDictionaryEntryRequest request);

    /**
     * 更新条目
     *
     * @param id 条目ID
     * @param request 更新请求
     * @return 条目DTO
     */
    DictionaryEntryDTO update(Long id, UpdateDictionaryEntryRequest request);

    /**
     * 根据ID获取条目
     *
     * @param id 条目ID
     * @return 条目DTO
     */
    DictionaryEntryDTO getById(Long id);

    /**
     * 删除条目
     *
     * @param id 条目ID
     */
    void delete(Long id);

    /**
     * 批量删除条目
     *
     * @param ids 条目ID列表
     */
    void batchDelete(List<Long> ids);

    /**
     * 获取字典的所有条目
     *
     * @param dictionaryCode 字典代码
     * @return 条目列表
     */
    List<DictionaryEntryDTO> listByDictionaryCode(String dictionaryCode);

    /**
     * 分页查询条目
     *
     * @param dictionaryCode 字典代码
     * @param code 条目代码（模糊搜索）
     * @param name 条目名称（模糊搜索）
     * @param parentCode 父条目代码
     * @param isEnabled 是否启用
     * @param page 页码
     * @param size 每页大小
     * @return 分页结果
     */
    PageResult<DictionaryEntryDTO> query(String dictionaryCode, String code, String name,
                                          String parentCode, Boolean isEnabled, int page, int size);

    /**
     * 获取树形结构的条目
     *
     * @param dictionaryCode 字典代码
     * @return 树形条目列表
     */
    List<DictionaryEntryDTO> getTree(String dictionaryCode);

    /**
     * 获取子条目列表
     *
     * @param dictionaryCode 字典代码
     * @param parentCode 父条目代码
     * @return 子条目列表
     */
    List<DictionaryEntryDTO> listByParentCode(String dictionaryCode, String parentCode);

    /**
     * 切换条目启用状态
     *
     * @param id 条目ID
     * @param enabled 是否启用
     * @return 条目DTO
     */
    DictionaryEntryDTO toggleEnabled(Long id, boolean enabled);

    /**
     * 检查条目代码是否存在
     *
     * @param dictionaryCode 字典代码
     * @param entryCode 条目代码
     * @return 是否存在
     */
    boolean existsByCode(String dictionaryCode, String entryCode);

    /**
     * 复制条目到新版本
     *
     * @param dictionaryCode 字典代码
     * @param fromVersion 源版本
     * @param toVersion 目标版本
     */
    void copyToVersion(String dictionaryCode, String fromVersion, String toVersion);

    /**
     * 统计条目数量
     *
     * @param dictionaryCode 字典代码
     * @return 条目数量
     */
    long countByDictionaryCode(String dictionaryCode);
}
