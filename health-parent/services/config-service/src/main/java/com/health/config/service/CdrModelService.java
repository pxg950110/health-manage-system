package com.health.config.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.health.config.dto.CdrFieldMappingDTO;
import com.health.config.dto.CdrModelDTO;
import com.health.config.entity.CdrFieldMapping;
import com.health.config.entity.CdrModel;
import com.health.config.mapper.CdrFieldMappingMapper;
import com.health.config.mapper.CdrModelMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * CDR模型管理服务
 */
@Slf4j
@Service
public class CdrModelService extends ServiceImpl<CdrModelMapper, CdrModel> {

    @Autowired
    private CdrFieldMappingMapper fieldMappingMapper;

    // CDR类型枚举
    public static final String CDR_TYPE_PATIENT = "PATIENT";
    public static final String CDR_TYPE_LAB_RESULT = "LAB_RESULT";
    public static final String CDR_TYPE_EXAM_REPORT = "EXAM_REPORT";
    public static final String CDR_TYPE_PRESCRIPTION = "PRESCRIPTION";
    public static final String CDR_TYPE_DIAGNOSIS = "DIAGNOSIS";
    public static final String CDR_TYPE_PROCEDURE = "PROCEDURE";
    public static final String CDR_TYPE_ALLERGY = "ALLERGY";
    public static final String CDR_TYPE_IMMUNIZATION = "IMMUNIZATION";
    public static final String CDR_TYPE_VITAL_SIGN = "VITAL_SIGN";
    public static final String CDR_TYPE_MEDICATION = "MEDICATION";

    /**
     * 创建CDR模型
     */
    @Transactional(rollbackFor = Exception.class)
    public Long createCdrModel(CdrModelDTO dto) {
        // 检查modelCode是否已存在
        Long count = lambdaQuery()
            .eq(CdrModel::getModelCode, dto.getModelCode())
            .count();
        if (count > 0) {
            throw new RuntimeException("模型标识已存在");
        }

        // 保存CDR模型
        CdrModel model = new CdrModel();
        BeanUtils.copyProperties(dto, model);
        model.setStatus("draft");
        model.setVersion("1.0.0");
        save(model);

        // 保存字段映射
        if (dto.getFields() != null && !dto.getFields().isEmpty()) {
            saveFieldMappings(model.getId(), dto.getFields());
        }

        log.info("创建CDR模型成功，modelId: {}, modelCode: {}", model.getId(), model.getModelCode());
        return model.getId();
    }

    /**
     * 更新CDR模型
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateCdrModel(Long id, CdrModelDTO dto) {
        CdrModel model = getById(id);
        if (model == null) {
            throw new RuntimeException("模型不存在");
        }

        // 更新模型信息
        BeanUtils.copyProperties(dto, model);
        updateById(model);

        // 删除旧字段映射
        fieldMappingMapper.delete(new QueryWrapper<CdrFieldMapping>()
            .eq("model_id", id));

        // 保存新字段映射
        if (dto.getFields() != null && !dto.getFields().isEmpty()) {
            saveFieldMappings(id, dto.getFields());
        }

        log.info("更新CDR模型成功，modelId: {}", id);
    }

    /**
     * 获取CDR模型详情
     */
    public CdrModelDTO getCdrModelDetail(Long id) {
        CdrModel model = getById(id);
        if (model == null) {
            throw new RuntimeException("模型不存在");
        }

        CdrModelDTO dto = new CdrModelDTO();
        BeanUtils.copyProperties(model, dto);

        // 查询字段映射
        List<CdrFieldMapping> fields = fieldMappingMapper.selectList(
            new QueryWrapper<CdrFieldMapping>()
                .eq("model_id", id)
                .orderByAsc("sort_order")
        );

        dto.setFields(fields.stream().map(field -> {
            CdrFieldMappingDTO fieldDTO = new CdrFieldMappingDTO();
            BeanUtils.copyProperties(field, fieldDTO);
            return fieldDTO;
        }).collect(Collectors.toList()));

        // 设置类型名称
        dto.setCdrTypeName(getCdrTypeName(model.getCdrType()));
        dto.setDataSourceName(getDataSourceName(model.getDataSource()));

        return dto;
    }

    /**
     * 获取CDR模型列表
     */
    public List<CdrModelDTO> getCdrModelList(String cdrType, String status) {
        QueryWrapper<CdrModel> wrapper = new QueryWrapper<>();
        if (cdrType != null && !cdrType.isEmpty()) {
            wrapper.eq("cdr_type", cdrType);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("created_time");

        List<CdrModel> models = list(wrapper);
        return models.stream().map(model -> {
            CdrModelDTO dto = new CdrModelDTO();
            BeanUtils.copyProperties(model, dto);
            dto.setCdrTypeName(getCdrTypeName(model.getCdrType()));
            dto.setDataSourceName(getDataSourceName(model.getDataSource()));
            return dto;
        }).collect(Collectors.toList());
    }

    /**
     * 发布CDR模型
     */
    @Transactional(rollbackFor = Exception.class)
    public void publishCdrModel(Long id, String publishedBy) {
        CdrModel model = getById(id);
        if (model == null) {
            throw new RuntimeException("模型不存在");
        }

        // 验证模型配置
        validateModelConfig(id);

        model.setStatus("published");
        updateById(model);

        log.info("发布CDR模型成功，modelId: {}, publishedBy: {}", id, publishedBy);
    }

    /**
     * 导入CDR模型配置
     */
    @Transactional(rollbackFor = Exception.class)
    public Long importCdrModel(String configJson) {
        // TODO: 解析JSON配置并创建模型
        throw new RuntimeException("功能开发中");
    }

    /**
     * 导出CDR模型配置
     */
    public String exportCdrModel(Long id) {
        CdrModelDTO dto = getCdrModelDetail(id);
        // TODO: 转换为JSON
        return "{}";
    }

    /**
     * 生成ETL脚本
     */
    public String generateEtlScript(Long id) {
        CdrModelDTO dto = getCdrModelDetail(id);
        
        StringBuilder script = new StringBuilder();
        script.append("-- ETL Script for CDR Model: ").append(dto.getModelName()).append("\n");
        script.append("-- Generated at: ").append(java.time.LocalDateTime.now()).append("\n\n");
        
        script.append("INSERT INTO ").append(dto.getTargetTable()).append(" (");
        
        // 添加字段列表
        List<String> targetFields = dto.getFields().stream()
            .map(CdrFieldMappingDTO::getTargetField)
            .collect(Collectors.toList());
        script.append(String.join(", ", targetFields));
        
        script.append(")\nSELECT ");
        
        // 添加源字段列表（应用转换规则）
        List<String> sourceFields = dto.getFields().stream()
            .map(field -> {
                if (field.getTransformRule() != null && !field.getTransformRule().isEmpty()) {
                    return field.getTransformRule().replace("${field}", field.getSourceField());
                }
                return field.getSourceField();
            })
            .collect(Collectors.toList());
        script.append(String.join(", ", sourceFields));
        
        script.append("\nFROM ").append(dto.getSourceTable()).append(";\n");
        
        return script.toString();
    }

    /**
     * 同步CDR数据
     */
    @Transactional(rollbackFor = Exception.class)
    public void syncCdrData(Long id) {
        CdrModel model = getById(id);
        if (model == null || !"published".equals(model.getStatus())) {
            throw new RuntimeException("模型不存在或未发布");
        }

        // TODO: 执行数据同步
        log.info("开始同步CDR数据，modelId: {}", id);
        
        // 更新最后同步时间
        model.setLastSyncTime(java.time.LocalDateTime.now());
        updateById(model);
    }

    // 保存字段映射
    private void saveFieldMappings(Long modelId, List<CdrFieldMappingDTO> fields) {
        for (int i = 0; i < fields.size(); i++) {
            CdrFieldMappingDTO dto = fields.get(i);
            CdrFieldMapping mapping = new CdrFieldMapping();
            BeanUtils.copyProperties(dto, mapping);
            mapping.setModelId(modelId);
            mapping.setSortOrder(i);
            fieldMappingMapper.insert(mapping);
        }
    }

    // 验证模型配置
    private void validateModelConfig(Long modelId) {
        List<CdrFieldMapping> fields = fieldMappingMapper.selectList(
            new QueryWrapper<CdrFieldMapping>().eq("model_id", modelId)
        );
        
        if (fields.isEmpty()) {
            throw new RuntimeException("模型字段映射不能为空");
        }
        
        // 检查是否有主键
        boolean hasPrimaryKey = fields.stream()
            .anyMatch(f -> f.getIsPrimaryKey() == 1);
        if (!hasPrimaryKey) {
            throw new RuntimeException("模型必须至少有一个主键字段");
        }
    }

    // 获取CDR类型名称
    private String getCdrTypeName(String cdrType) {
        switch (cdrType) {
            case CDR_TYPE_PATIENT: return "患者基本信息";
            case CDR_TYPE_LAB_RESULT: return "检验结果";
            case CDR_TYPE_EXAM_REPORT: return "检查报告";
            case CDR_TYPE_PRESCRIPTION: return "处方信息";
            case CDR_TYPE_DIAGNOSIS: return "诊断信息";
            case CDR_TYPE_PROCEDURE: return "手术/操作";
            case CDR_TYPE_ALLERGY: return "过敏信息";
            case CDR_TYPE_IMMUNIZATION: return "免疫接种";
            case CDR_TYPE_VITAL_SIGN: return "生命体征";
            case CDR_TYPE_MEDICATION: return "用药记录";
            default: return cdrType;
        }
    }

    // 获取数据来源名称
    private String getDataSourceName(String dataSource) {
        switch (dataSource) {
            case "HIS": return "医院信息系统";
            case "LIS": return "实验室信息系统";
            case "PACS": return "影像系统";
            case "EMR": return "电子病历";
            default: return dataSource;
        }
    }
}
