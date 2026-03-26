package com.health.support.dictionary.service;

import com.health.support.dictionary.dto.DictionaryEntryDTO;
import com.health.support.dictionary.dto.DictionaryQueryRequest;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 数据字典条目服务接口
 * <p>
 * 提供数据字典条目的管理功能，包括条目的创建、更新、删除、查询等操作。
 * 支持树形结构的条目管理和批量操作。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
public interface DictionaryEntryService {

    // ==================== CRUD 操作 ====================

    /**
     * 创建字典条目
     *
     * @param dictionaryCode 字典编码
     * @param dto            条目数据传输对象
     * @return 创建后的条目信息
     * @throws IllegalArgumentException 当字典不存在或参数无效时抛出
     */
    DictionaryEntryDTO create(String dictionaryCode, DictionaryEntryDTO dto);

    /**
     * 更新字典条目
     *
     * @param dictionaryCode 字典编码
     * @param entryId        条目ID
     * @param dto            条目数据传输对象
     * @return 更新后的条目信息
     * @throws IllegalArgumentException 当字典或条目不存在时抛出
     */
    DictionaryEntryDTO update(String dictionaryCode, Long entryId, DictionaryEntryDTO dto);

    /**
     * 删除字典条目
     * <p>
     * 如果条目有子条目，将同时删除所有子条目。
     * </p>
     *
     * @param dictionaryCode 字典编码
     * @param entryId        条目ID
     * @throws IllegalArgumentException 当字典或条目不存在时抛出
     */
    void delete(String dictionaryCode, Long entryId);

    /**
     * 根据条目编码获取条目详情
     *
     * @param dictionaryCode 字典编码
     * @param entryCode      条目编码
     * @return 条目信息
     * @throws IllegalArgumentException 当字典或条目不存在时抛出
     */
    DictionaryEntryDTO getByCode(String dictionaryCode, String entryCode);

    // ==================== 列表查询 ====================

    /**
     * 获取字典的所有条目
     *
     * @param dictionaryCode 字典编码
     * @param version        版本号（可选，为空则获取当前版本）
     * @return 条目列表
     * @throws IllegalArgumentException 当字典不存在时抛出
     */
    List<DictionaryEntryDTO> listByDictionary(String dictionaryCode, String version);

    /**
     * 分页查询字典条目
     *
     * @param dictionaryCode 字典编码
     * @param request        查询请求参数
     * @return 分页结果
     * @throws IllegalArgumentException 当字典不存在时抛出
     */
    Page<DictionaryEntryDTO> listPaged(String dictionaryCode, DictionaryQueryRequest request);

    // ==================== 树形结构 ====================

    /**
     * 获取字典条目的树形结构
     *
     * @param dictionaryCode 字典编码
     * @param version        版本号（可选，为空则获取当前版本）
     * @return 树形结构的条目列表
     * @throws IllegalArgumentException 当字典不存在时抛出
     */
    List<DictionaryEntryDTO> getTree(String dictionaryCode, String version);

    /**
     * 获取指定父条目下的所有子条目
     *
     * @param dictionaryCode 字典编码
     * @param parentCode     父条目编码（为空则获取顶级条目）
     * @param version        版本号（可选，为空则获取当前版本）
     * @return 子条目列表
     * @throws IllegalArgumentException 当字典不存在时抛出
     */
    List<DictionaryEntryDTO> getChildren(String dictionaryCode, String parentCode, String version);

    // ==================== 批量操作 ====================

    /**
     * 批量创建字典条目
     *
     * @param dictionaryCode 字典编码
     * @param entries        条目列表
     * @throws IllegalArgumentException 当字典不存在或参数无效时抛出
     */
    void batchCreate(String dictionaryCode, List<DictionaryEntryDTO> entries);

    /**
     * 批量更新字典条目
     *
     * @param dictionaryCode 字典编码
     * @param entries        条目列表
     * @throws IllegalArgumentException 当字典不存在或参数无效时抛出
     */
    void batchUpdate(String dictionaryCode, List<DictionaryEntryDTO> entries);

    /**
     * 批量删除字典条目
     *
     * @param dictionaryCode 字典编码
     * @param entryIds       条目ID列表
     * @throws IllegalArgumentException 当字典不存在时抛出
     */
    void batchDelete(String dictionaryCode, List<Long> entryIds);

    /**
     * 批量启用/禁用字典条目
     *
     * @param dictionaryCode 字典编码
     * @param entryIds       条目ID列表
     * @param enabled        是否启用
     * @throws IllegalArgumentException 当字典不存在时抛出
     */
    void batchEnable(String dictionaryCode, List<Long> entryIds, boolean enabled);

    // ==================== 统计 ====================

    /**
     * 统计字典的条目数量
     *
     * @param dictionaryCode 字典编码
     * @return 条目数量
     * @throws IllegalArgumentException 当字典不存在时抛出
     */
    long countByDictionary(String dictionaryCode);
}
