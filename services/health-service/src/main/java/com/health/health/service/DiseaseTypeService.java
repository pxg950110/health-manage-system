package com.health.health.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.health.health.dto.DiseaseTypeDTO;
import com.health.health.entity.DiseaseType;
import com.health.health.repository.DiseaseTypeMapper;
import com.health.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 疾病类型服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DiseaseTypeService {

    private final DiseaseTypeMapper diseaseTypeMapper;

    /**
     * 获取所有疾病类型
     */
    public List<DiseaseTypeDTO> getAllDiseaseTypes() {
        LambdaQueryWrapper<DiseaseType> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(DiseaseType::getName);

        List<DiseaseType> diseaseTypes = diseaseTypeMapper.selectList(queryWrapper);

        return diseaseTypes.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 根据分类获取疾病类型
     */
    public List<DiseaseTypeDTO> getDiseaseTypesByCategory(String category) {
        LambdaQueryWrapper<DiseaseType> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DiseaseType::getCategory, category);
        queryWrapper.orderByAsc(DiseaseType::getName);

        List<DiseaseType> diseaseTypes = diseaseTypeMapper.selectList(queryWrapper);

        return diseaseTypes.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 根据ID获取疾病类型
     */
    public DiseaseTypeDTO getDiseaseTypeById(Long id) {
        DiseaseType diseaseType = diseaseTypeMapper.selectById(id);
        if (diseaseType == null) {
            throw new BusinessException("疾病类型不存在");
        }
        return convertToDTO(diseaseType);
    }

    /**
     * 根据名称获取疾病类型
     */
    public DiseaseTypeDTO getDiseaseTypeByName(String name) {
        LambdaQueryWrapper<DiseaseType> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DiseaseType::getName, name);

        DiseaseType diseaseType = diseaseTypeMapper.selectOne(queryWrapper);
        if (diseaseType == null) {
            throw new BusinessException("疾病类型不存在");
        }
        return convertToDTO(diseaseType);
    }

    /**
     * 转换为DTO
     */
    private DiseaseTypeDTO convertToDTO(DiseaseType diseaseType) {
        DiseaseTypeDTO dto = new DiseaseTypeDTO();
        BeanUtils.copyProperties(diseaseType, dto);
        return dto;
    }
}
