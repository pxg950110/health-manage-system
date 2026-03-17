package com.health.usercenter.management.service;

import com.health.usercenter.management.entity.SpecialDiseaseType;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 专病类型配置服务接口
 */
public interface SpecialDiseaseTypeService {

    /**
     * 创建专病类型
     */
    SpecialDiseaseType create(SpecialDiseaseType type);

    /**
     * 根据ID获取专病类型
     */
    SpecialDiseaseType getById(Long id);

    /**
     * 根据编码获取专病类型
     */
    SpecialDiseaseType getByCode(String diseaseCode);

    /**
     * 更新专病类型
     */
    SpecialDiseaseType update(Long id, SpecialDiseaseType type);

    /**
     * 删除专病类型
     */
    void delete(Long id);

    /**
     * 获取所有激活的专病类型列表
     */
    List<SpecialDiseaseType> getActiveList();

    /**
     * 根据分类获取专病类型列表
     */
    List<SpecialDiseaseType> getByCategory(String category);

    /**
     * 分页查询
     */
    Page<SpecialDiseaseType> search(int page, int size, String diseaseName, String category, String status);

    /**
     * 获取所有分类
     */
    List<String> getAllCategories();

    /**
     * 更新状态
     */
    void updateStatus(Long id, String status);
}
