package com.health.config.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.health.config.dto.FieldModelDTO;
import com.health.config.dto.TableModelDTO;
import com.health.config.entity.FieldModel;
import com.health.config.entity.TableModel;
import com.health.config.mapper.FieldModelMapper;
import com.health.config.mapper.TableModelMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 表模型服务
 */
@Slf4j
@Service
public class TableModelService extends ServiceImpl<TableModelMapper, TableModel> {

    @Autowired
    private FieldModelMapper fieldModelMapper;

    /**
     * 创建表模型
     */
    @Transactional(rollbackFor = Exception.class)
    public Long createTableModel(TableModelDTO dto) {
        // 检查modelCode是否已存在
        Long count = lambdaQuery()
            .eq(TableModel::getModelCode, dto.getModelCode())
            .count();
        if (count > 0) {
            throw new RuntimeException("模型标识已存在");
        }

        // 保存表模型
        TableModel model = new TableModel();
        BeanUtils.copyProperties(dto, model);
        model.setStatus("draft");
        model.setVersion("1.0.0");
        save(model);

        // 保存字段
        if (dto.getFields() != null && !dto.getFields().isEmpty()) {
            saveFields(model.getId(), dto.getFields());
        }

        return model.getId();
    }

    /**
     * 更新表模型
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateTableModel(Long id, TableModelDTO dto) {
        TableModel model = getById(id);
        if (model == null) {
            throw new RuntimeException("模型不存在");
        }

        // 更新表模型
        BeanUtils.copyProperties(dto, model);
        updateById(model);

        // 删除旧字段
        fieldModelMapper.delete(
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<FieldModel>()
                .eq("model_id", id)
        );

        // 保存新字段
        if (dto.getFields() != null && !dto.getFields().isEmpty()) {
            saveFields(id, dto.getFields());
        }
    }

    /**
     * 获取表模型详情
     */
    public TableModelDTO getTableModelDetail(Long id) {
        TableModel model = getById(id);
        if (model == null) {
            throw new RuntimeException("模型不存在");
        }

        TableModelDTO dto = new TableModelDTO();
        BeanUtils.copyProperties(model, dto);

        // 查询字段
        List<FieldModel> fields = fieldModelMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<FieldModel>()
                .eq("model_id", id)
                .orderByAsc("sort_order")
        );

        dto.setFields(fields.stream().map(field -> {
            FieldModelDTO fieldDTO = new FieldModelDTO();
            BeanUtils.copyProperties(field, fieldDTO);
            return fieldDTO;
        }).collect(Collectors.toList()));

        return dto;
    }

    /**
     * 发布表模型
     */
    @Transactional(rollbackFor = Exception.class)
    public void publishTableModel(Long id, String publishedBy) {
        TableModel model = getById(id);
        if (model == null) {
            throw new RuntimeException("模型不存在");
        }

        model.setStatus("published");
        model.setPublishedBy(publishedBy);
        updateById(model);

        log.info("发布表模型成功，modelId: {}, publishedBy: {}", id, publishedBy);
    }

    /**
     * 保存字段列表
     */
    private void saveFields(Long modelId, List<FieldModelDTO> fields) {
        for (int i = 0; i < fields.size(); i++) {
            FieldModelDTO dto = fields.get(i);
            FieldModel field = new FieldModel();
            BeanUtils.copyProperties(dto, field);
            field.setModelId(modelId);
            field.setSortOrder(i);
            fieldModelMapper.insert(field);
        }
    }
}
