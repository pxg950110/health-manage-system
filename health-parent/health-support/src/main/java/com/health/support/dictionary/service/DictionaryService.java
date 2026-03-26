package com.health.support.dictionary.service;

import com.health.support.dictionary.dto.DictionaryDTO;
import com.health.support.dictionary.dto.DictionaryQueryRequest;
import com.health.support.dictionary.dto.DictionaryVersionDTO;
import com.health.support.dictionary.enums.DictionaryType;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 数据字典服务接口
 * <p>
 * 提供数据字典的管理功能，包括字典的创建、更新、删除、查询、发布、复制等操作。
 * 支持字典的版本管理和类型分类。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
public interface DictionaryService {

    // ==================== CRUD 操作 ====================

    /**
     * 创建数据字典
     *
     * @param dto 字典数据传输对象
     * @return 创建后的字典信息
     * @throws IllegalArgumentException 当参数无效或字典编码已存在时抛出
     */
    DictionaryDTO create(DictionaryDTO dto);

    /**
     * 更新数据字典
     *
     * @param code 字典编码
     * @param dto  字典数据传输对象
     * @return 更新后的字典信息
     * @throws IllegalArgumentException 当字典不存在或参数无效时抛出
     */
    DictionaryDTO update(String code, DictionaryDTO dto);

    /**
     * 删除数据字典
     * <p>
     * 删除字典时，将同时删除该字典下的所有条目和版本信息。
     * 已发布的字典不能直接删除，需要先废弃。
     * </p>
     *
     * @param code 字典编码
     * @throws IllegalArgumentException 当字典不存在或字典状态不允许删除时抛出
     */
    void delete(String code);

    /**
     * 根据编码获取字典详情
     *
     * @param code 字典编码
     * @return 字典信息
     * @throws IllegalArgumentException 当字典不存在时抛出
     */
    DictionaryDTO getByCode(String code);

    /**
     * 分页查询字典列表
     *
     * @param request 查询请求参数
     * @return 分页结果
     */
    Page<DictionaryDTO> list(DictionaryQueryRequest request);

    // ==================== 业务方法 ====================

    /**
     * 发布字典
     * <p>
     * 将字典状态从草稿变更为已发布，并创建一个新的版本记录。
     * </p>
     *
     * @param code       字典编码
     * @param changeLog  变更日志
     * @return 发布后的字典信息
     * @throws IllegalArgumentException 当字典不存在或状态不允许发布时抛出
     */
    DictionaryDTO publish(String code, String changeLog);

    /**
     * 复制字典
     * <p>
     * 创建一个新的字典，并复制源字典的所有条目。
     * </p>
     *
     * @param sourceCode 源字典编码
     * @param newCode    新字典编码
     * @param newName    新字典名称
     * @return 新创建的字典信息
     * @throws IllegalArgumentException 当源字典不存在或新字典编码已存在时抛出
     */
    DictionaryDTO duplicate(String sourceCode, String newCode, String newName);

    /**
     * 根据类型获取字典列表
     *
     * @param type 字典类型
     * @return 字典列表
     */
    List<DictionaryDTO> listByType(DictionaryType type);

    // ==================== 版本管理 ====================

    /**
     * 获取字典的版本历史
     *
     * @param code 字典编码
     * @return 版本历史列表
     * @throws IllegalArgumentException 当字典不存在时抛出
     */
    List<DictionaryVersionDTO> getVersionHistory(String code);

    /**
     * 获取字典的指定版本
     *
     * @param code    字典编码
     * @param version 版本号
     * @return 版本信息
     * @throws IllegalArgumentException 当字典或版本不存在时抛出
     */
    DictionaryVersionDTO getVersion(String code, String version);
}
