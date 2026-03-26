package com.health.support.dictionary.service;

import com.health.support.dictionary.dto.DictionaryVersionDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * 数据字典版本服务接口
 * <p>
 * 提供数据字典版本的管理功能，包括版本的创建、发布、回滚等操作。
 * 支持版本快照的生成和验证。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
public interface DictionaryVersionService {

    // ==================== 版本管理 ====================

    /**
     * 创建新版本
     * <p>
     * 基于当前字典条目创建一个新的版本快照。
     * </p>
     *
     * @param dictionaryCode 字典编码
     * @param version        版本号
     * @param changeLog      变更日志
     * @return 创建后的版本信息
     * @throws IllegalArgumentException 当字典不存在或版本号已存在时抛出
     */
    DictionaryVersionDTO createVersion(String dictionaryCode, String version, String changeLog);

    /**
     * 发布版本
     * <p>
     * 将指定版本发布为当前激活版本。
     * </p>
     *
     * @param dictionaryCode 字典编码
     * @param version        版本号
     * @return 发布后的版本信息
     * @throws IllegalArgumentException 当字典或版本不存在时抛出
     */
    DictionaryVersionDTO publishVersion(String dictionaryCode, String version);

    /**
     * 回滚到指定版本
     * <p>
     * 将字典条目恢复到指定版本的状态。
     * </p>
     *
     * @param dictionaryCode 字典编码
     * @param version        目标版本号
     * @return 回滚后的版本信息
     * @throws IllegalArgumentException 当字典或版本不存在时抛出
     */
    DictionaryVersionDTO rollback(String dictionaryCode, String version);

    // ==================== 查询 ====================

    /**
     * 分页查询字典版本列表
     *
     * @param dictionaryCode 字典编码
     * @param pageable       分页参数
     * @return 分页结果
     * @throws IllegalArgumentException 当字典不存在时抛出
     */
    Page<DictionaryVersionDTO> listVersions(String dictionaryCode, Pageable pageable);

    /**
     * 获取最新发布的版本
     *
     * @param dictionaryCode 字典编码
     * @return 最新发布的版本信息，如果没有已发布版本则返回 null
     * @throws IllegalArgumentException 当字典不存在时抛出
     */
    DictionaryVersionDTO getLatestPublished(String dictionaryCode);

    // ==================== 快照 ====================

    /**
     * 生成版本快照
     * <p>
     * 将当前字典的所有条目序列化为 JSON 格式的快照。
     * </p>
     *
     * @param dictionaryCode 字典编码
     * @param version        版本号
     * @return 快照 JSON 字符串
     * @throws IllegalArgumentException 当字典或版本不存在时抛出
     */
    String generateSnapshot(String dictionaryCode, String version);

    /**
     * 验证快照完整性
     * <p>
     * 验证指定版本的快照数据是否完整和有效。
     * </p>
     *
     * @param dictionaryCode 字典编码
     * @param version        版本号
     * @throws IllegalArgumentException 当快照无效或不完整时抛出
     */
    void validateSnapshot(String dictionaryCode, String version);
}
