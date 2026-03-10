package com.health.support.metadata.service;

import com.health.support.metadata.dto.CreateMetadataRelationRequest;
import com.health.support.metadata.dto.MetadataRelationDTO;
import com.health.support.metadata.entity.MetadataField;
import com.health.support.metadata.entity.MetadataRelation;
import com.health.support.metadata.entity.MetadataTable;
import com.health.support.metadata.repository.MetadataFieldRepository;
import com.health.support.metadata.repository.MetadataRelationRepository;
import com.health.support.metadata.repository.MetadataTableRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 元数据关联关系服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MetadataRelationService {

    private final MetadataRelationRepository relationRepository;
    private final MetadataTableRepository tableRepository;
    private final MetadataFieldRepository fieldRepository;

    /**
     * 创建元数据关联关系
     */
    @Transactional
    public MetadataRelationDTO createRelation(CreateMetadataRelationRequest request) {
        // 检查关联编码是否已存在
        if (relationRepository.existsByRelationCode(request.getRelationCode())) {
            throw new RuntimeException("关联编码已存在: " + request.getRelationCode());
        }

        // 验证源表和目标表是否存在
        if (!tableRepository.existsById(request.getSourceTableId())) {
            throw new RuntimeException("源表不存在: " + request.getSourceTableId());
        }
        if (!tableRepository.existsById(request.getTargetTableId())) {
            throw new RuntimeException("目标表不存在: " + request.getTargetTableId());
        }

        // 验证字段是否存在（如果提供了）
        if (request.getSourceFieldId() != null && !fieldRepository.existsById(request.getSourceFieldId())) {
            throw new RuntimeException("源字段不存在: " + request.getSourceFieldId());
        }
        if (request.getTargetFieldId() != null && !fieldRepository.existsById(request.getTargetFieldId())) {
            throw new RuntimeException("目标字段不存在: " + request.getTargetFieldId());
        }

        MetadataRelation relation = new MetadataRelation();
        relation.setRelationName(request.getRelationName());
        relation.setRelationCode(request.getRelationCode());
        relation.setRelationType(request.getRelationType());
        relation.setSourceTableId(request.getSourceTableId());
        relation.setSourceFieldId(request.getSourceFieldId());
        relation.setTargetTableId(request.getTargetTableId());
        relation.setTargetFieldId(request.getTargetFieldId());
        relation.setJoinTableId(request.getJoinTableId());
        relation.setCascadeType(request.getCascadeType());
        relation.setFetchType(request.getFetchType());
        relation.setIsBidirectional(request.getIsBidirectional());
        relation.setMappedByField(request.getMappedByField());
        relation.setDescription(request.getDescription());
        relation.setIsActive(request.getIsActive());

        relation = relationRepository.save(relation);

        return getRelationById(relation.getId());
    }

    /**
     * 更新元数据关联关系
     */
    @Transactional
    public MetadataRelationDTO updateRelation(Long id, CreateMetadataRelationRequest request) {
        MetadataRelation relation = relationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("元数据关联关系不存在: " + id));

        // 检查关联编码是否与其他关系冲突
        relationRepository.findByRelationCode(request.getRelationCode()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new RuntimeException("关联编码已被使用: " + request.getRelationCode());
            }
        });

        relation.setRelationName(request.getRelationName());
        relation.setRelationType(request.getRelationType());
        relation.setCascadeType(request.getCascadeType());
        relation.setFetchType(request.getFetchType());
        relation.setIsBidirectional(request.getIsBidirectional());
        relation.setMappedByField(request.getMappedByField());
        relation.setDescription(request.getDescription());
        relation.setIsActive(request.getIsActive());

        relation = relationRepository.save(relation);

        return getRelationById(relation.getId());
    }

    /**
     * 根据ID获取元数据关联关系
     */
    public MetadataRelationDTO getRelationById(Long id) {
        MetadataRelation relation = relationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("元数据关联关系不存在: " + id));

        MetadataRelationDTO dto = MetadataRelationDTO.fromEntity(relation);

        // 加载表名称
        tableRepository.findById(relation.getSourceTableId()).ifPresent(table -> {
            dto.setSourceTableName(table.getTableName());
        });
        tableRepository.findById(relation.getTargetTableId()).ifPresent(table -> {
            dto.setTargetTableName(table.getTableName());
        });

        // 加载字段名称
        if (relation.getSourceFieldId() != null) {
            fieldRepository.findById(relation.getSourceFieldId()).ifPresent(field -> {
                dto.setSourceFieldName(field.getFieldName());
            });
        }
        if (relation.getTargetFieldId() != null) {
            fieldRepository.findById(relation.getTargetFieldId()).ifPresent(field -> {
                dto.setTargetFieldName(field.getFieldName());
            });
        }

        return dto;
    }

    /**
     * 根据关联编码获取元数据关联关系
     */
    public MetadataRelationDTO getRelationByCode(String relationCode) {
        MetadataRelation relation = relationRepository.findByRelationCode(relationCode)
                .orElseThrow(() -> new RuntimeException("元数据关联关系不存在: " + relationCode));
        return getRelationById(relation.getId());
    }

    /**
     * 获取所有元数据关联关系
     */
    public List<MetadataRelationDTO> getAllRelations() {
        return relationRepository.findAll().stream()
                .map(relation -> getRelationById(relation.getId()))
                .collect(Collectors.toList());
    }

    /**
     * 根据源表ID获取关联关系
     */
    public List<MetadataRelationDTO> getRelationsBySourceTable(Long sourceTableId) {
        return relationRepository.findBySourceTableId(sourceTableId).stream()
                .map(relation -> getRelationById(relation.getId()))
                .collect(Collectors.toList());
    }

    /**
     * 根据目标表ID获取关联关系
     */
    public List<MetadataRelationDTO> getRelationsByTargetTable(Long targetTableId) {
        return relationRepository.findByTargetTableId(targetTableId).stream()
                .map(relation -> getRelationById(relation.getId()))
                .collect(Collectors.toList());
    }

    /**
     * 获取表的所有关联关系（作为源表或目标表）
     */
    public List<MetadataRelationDTO> getRelationsByTableId(Long tableId) {
        return relationRepository.findRelationsByTableId(tableId).stream()
                .map(relation -> getRelationById(relation.getId()))
                .collect(Collectors.toList());
    }

    /**
     * 根据关联类型获取关联关系
     */
    public List<MetadataRelationDTO> getRelationsByType(String relationType) {
        return relationRepository.findByRelationType(relationType).stream()
                .map(relation -> getRelationById(relation.getId()))
                .collect(Collectors.toList());
    }

    /**
     * 删除元数据关联关系
     */
    @Transactional
    public void deleteRelation(Long id) {
        if (!relationRepository.existsById(id)) {
            throw new RuntimeException("元数据关联关系不存在: " + id);
        }
        relationRepository.deleteById(id);
    }
}
