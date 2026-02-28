package com.health.config.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.health.config.dto.AiModelDTO;
import com.health.config.dto.AiModelParamsDTO;
import com.health.config.entity.AiModel;
import com.health.config.entity.AiModelParams;
import com.health.config.mapper.AiModelMapper;
import com.health.config.mapper.AiModelParamsMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * AI模型服务
 */
@Slf4j
@Service
public class AiModelService extends ServiceImpl<AiModelMapper, AiModel> {

    @Autowired
    private AiModelParamsMapper paramsMapper;

    /**
     * 创建AI模型
     */
    @Transactional(rollbackFor = Exception.class)
    public Long createAiModel(AiModelDTO dto) {
        // 检查modelCode是否已存在
        Long count = lambdaQuery()
            .eq(AiModel::getModelCode, dto.getModelCode())
            .count();
        if (count > 0) {
            throw new RuntimeException("模型标识已存在");
        }

        // 保存AI模型
        AiModel model = new AiModel();
        BeanUtils.copyProperties(dto, model);
        model.setStatus("disabled");
        model.setConfigVersion("1.0.0");
        save(model);

        // 保存参数配置
        if (dto.getParams() != null) {
            saveParams(model.getId(), dto.getParams());
        }

        return model.getId();
    }

    /**
     * 更新AI模型
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateAiModel(Long id, AiModelDTO dto) {
        AiModel model = getById(id);
        if (model == null) {
            throw new RuntimeException("模型不存在");
        }

        // 更新模型信息
        BeanUtils.copyProperties(dto, model);
        updateById(model);

        // 更新参数配置
        if (dto.getParams() != null) {
            AiModelParams existingParams = paramsMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<AiModelParams>()
                    .eq("model_id", id)
            );

            if (existingParams != null) {
                updateParams(existingParams, dto.getParams());
            } else {
                saveParams(id, dto.getParams());
            }
        }
    }

    /**
     * 获取AI模型详情
     */
    public AiModelDTO getAiModelDetail(Long id) {
        AiModel model = getById(id);
        if (model == null) {
            throw new RuntimeException("模型不存在");
        }

        AiModelDTO dto = new AiModelDTO();
        BeanUtils.copyProperties(model, dto);

        // 查询参数配置
        AiModelParams params = paramsMapper.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<AiModelParams>()
                .eq("model_id", id)
        );

        if (params != null) {
            AiModelParamsDTO paramsDTO = new AiModelParamsDTO();
            BeanUtils.copyProperties(params, paramsDTO);
            dto.setParams(paramsDTO);
        }

        return dto;
    }

    /**
     * 启用/禁用模型
     */
    @Transactional(rollbackFor = Exception.class)
    public void toggleModelStatus(Long id, String status) {
        AiModel model = getById(id);
        if (model == null) {
            throw new RuntimeException("模型不存在");
        }

        model.setStatus(status);
        updateById(model);

        log.info("更新AI模型状态成功，modelId: {}, status: {}", id, status);
    }

    /**
     * 保存参数配置
     */
    private void saveParams(Long modelId, AiModelParamsDTO dto) {
        AiModelParams params = new AiModelParams();
        BeanUtils.copyProperties(dto, params);
        params.setModelId(modelId);
        paramsMapper.insert(params);
    }

    /**
     * 更新参数配置
     */
    private void updateParams(AiModelParams params, AiModelParamsDTO dto) {
        BeanUtils.copyProperties(dto, params);
        paramsMapper.updateById(params);
    }
}
