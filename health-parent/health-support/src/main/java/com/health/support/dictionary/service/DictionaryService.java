package com.health.support.dictionary.service;

import com.health.support.dictionary.common.PageResult;
import com.health.support.dictionary.dto.*;
import com.health.support.dictionary.entity.Dictionary;

import java.util.List;

/**
 * 数据字典服务接口
 */
public interface DictionaryService {

    /**
     * 创建字典
     *
     * @param request 创建请求
     * @return 字典DTO
     */
    DictionaryDTO create(CreateDictionaryRequest request);

    /**
     * 更新字典
     *
     * @param code 字典代码
     * @param request 更新请求
     * @return 字典DTO
     */
    DictionaryDTO update(String code, UpdateDictionaryRequest request);

    /**
     * 根据代码获取字典
     *
     * @param code 字典代码
     * @return 字典DTO
     */
    DictionaryDTO getByCode(String code);

    /**
     * 根据ID获取字典
     *
     * @param id 字典ID
     * @return 字典DTO
     */
    DictionaryDTO getById(Long id);

    /**
     * 删除字典
     *
     * @param code 字典代码
     */
    void delete(String code);

    /**
     * 分页查询字典
     *
     * @param request 查询请求
     * @return 分页结果
     */
    PageResult<DictionaryDTO> query(DictionaryQueryRequest request);

    /**
     * 获取所有字典列表
     *
     * @return 字典列表
     */
    List<DictionaryDTO> listAll();

    /**
     * 根据类型获取字典列表
     *
     * @param type 字典类型
     * @return 字典列表
     */
    List<DictionaryDTO> listByType(String type);

    /**
     * 根据状态获取字典列表
     *
     * @param status 字典状态
     * @return 字典列表
     */
    List<DictionaryDTO> listByStatus(String status);

    /**
     * 获取子字典列表
     *
     * @param parentCode 父字典代码
     * @return 子字典列表
     */
    List<DictionaryDTO> listByParentCode(String parentCode);

    /**
     * 检查字典代码是否存在
     *
     * @param code 字典代码
     * @return 是否存在
     */
    boolean existsByCode(String code);

    /**
     * 发布字典版本
     *
     * @param code 字典代码
     * @param request 发布请求
     * @return 版本DTO
     */
    DictionaryVersionDTO publishVersion(String code, PublishVersionRequest request);

    /**
     * 获取字典实体（内部使用）
     *
     * @param code 字典代码
     * @return 字典实体
     */
    Dictionary getEntityByCode(String code);

    /**
     * 检查字典代码是否存在
     *
     * @param code 字典代码
     * @return 是否存在
     */
    boolean existsByCode(String code);
}
