package com.health.datacenter.component.service;

import com.health.datacenter.component.dto.ComponentLibraryDTO;
import com.health.datacenter.component.dto.CreateComponentRequest;
import com.health.datacenter.component.dto.UpdateComponentRequest;
import com.health.datacenter.component.entity.ComponentLibrary;
import com.health.datacenter.component.entity.ComponentLibrary.ComponentStatus;
import com.health.datacenter.component.entity.ComponentLibrary.ComponentType;
import com.health.datacenter.component.repository.ComponentLibraryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 组件库业务逻辑层
 */
@Service
public class ComponentLibraryService {

    private final ComponentLibraryRepository repository;

    public ComponentLibraryService(ComponentLibraryRepository repository) {
        this.repository = repository;
    }

    /**
     * 获取所有组件（不限状态）
     */
    public List<ComponentLibraryDTO> getAll() {
        return repository.findAll(Sort.by("sortOrder").ascending())
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * 获取所有已发布的组件
     */
    public List<ComponentLibraryDTO> getAllPublished() {
        return repository.findByStatusOrderBySortOrderAsc(ComponentStatus.PUBLISHED)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * 根据疾病代码获取可用组件
     */
    public List<ComponentLibraryDTO> getComponentsForDisease(String diseaseCode) {
        return repository.findAvailableForDisease(diseaseCode, ComponentStatus.PUBLISHED.name())
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * 根据类型获取组件
     */
    public List<ComponentLibraryDTO> getByType(ComponentType type) {
        return repository.findByComponentType(type)
                .stream()
                .filter(c -> c.getStatus() == ComponentStatus.PUBLISHED)
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * 分页查询
     */
    public Page<ComponentLibraryDTO> search(int page, int size, ComponentType type, ComponentStatus status) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("sortOrder").ascending());
        Page<ComponentLibrary> result;

        if (type != null && status != null) {
            result = repository.findByStatusAndComponentType(status, type, pageRequest);
        } else if (status != null) {
            result = repository.findByStatus(status, pageRequest);
        } else {
            result = repository.findAll(pageRequest);
        }

        return result.map(this::toDTO);
    }

    /**
     * 根据ID获取详情
     */
    public ComponentLibraryDTO getById(Long id) {
        return repository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new RuntimeException("组件不存在: " + id));
    }

    /**
     * 根据代码获取详情
     */
    public ComponentLibraryDTO getByCode(String code) {
        return repository.findByComponentCode(code)
                .map(this::toDTO)
                .orElseThrow(() -> new RuntimeException("组件不存在: " + code));
    }

    /**
     * 创建组件
     */
    @Transactional
    public ComponentLibraryDTO create(CreateComponentRequest request) {
        if (repository.existsByComponentCode(request.getComponentCode())) {
            throw new RuntimeException("组件代码已存在: " + request.getComponentCode());
        }

        ComponentLibrary entity = new ComponentLibrary();
        entity.setComponentCode(request.getComponentCode());
        entity.setComponentName(request.getComponentName());
        entity.setComponentType(request.getComponentType());
        entity.setComponentPath(request.getComponentPath());
        entity.setDiseaseCodes(request.getDiseaseCodes());
        entity.setIcon(request.getIcon());
        entity.setDescription(request.getDescription());
        entity.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        entity.setPropsSchema(request.getPropsSchema());
        entity.setDefaultProps(request.getDefaultProps());
        entity.setStatus(ComponentStatus.PUBLISHED);

        return toDTO(repository.save(entity));
    }

    /**
     * 更新组件
     */
    @Transactional
    public ComponentLibraryDTO update(Long id, UpdateComponentRequest request) {
        ComponentLibrary entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("组件不存在: " + id));

        if (request.getComponentName() != null) {
            entity.setComponentName(request.getComponentName());
        }
        if (request.getComponentType() != null) {
            entity.setComponentType(request.getComponentType());
        }
        if (request.getComponentPath() != null) {
            entity.setComponentPath(request.getComponentPath());
        }
        if (request.getDiseaseCodes() != null) {
            entity.setDiseaseCodes(request.getDiseaseCodes());
        }
        if (request.getIcon() != null) {
            entity.setIcon(request.getIcon());
        }
        if (request.getDescription() != null) {
            entity.setDescription(request.getDescription());
        }
        if (request.getSortOrder() != null) {
            entity.setSortOrder(request.getSortOrder());
        }
        if (request.getPropsSchema() != null) {
            entity.setPropsSchema(request.getPropsSchema());
        }
        if (request.getDefaultProps() != null) {
            entity.setDefaultProps(request.getDefaultProps());
        }
        if (request.getStatus() != null) {
            entity.setStatus(request.getStatus());
        }

        return toDTO(repository.save(entity));
    }

    /**
     * 删除组件
     */
    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("组件不存在: " + id);
        }
        repository.deleteById(id);
    }

    /**
     * 更新状态
     */
    @Transactional
    public ComponentLibraryDTO updateStatus(Long id, ComponentStatus status) {
        ComponentLibrary entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("组件不存在: " + id));
        entity.setStatus(status);
        return toDTO(repository.save(entity));
    }

    /**
     * 获取统计信息
     */
    public ComponentStats getStats() {
        List<ComponentLibrary> all = repository.findAll();
        ComponentStats stats = new ComponentStats();
        stats.setTotal((long) all.size());
        stats.setCommon(all.stream().filter(c -> c.getComponentType() == ComponentType.COMMON).count());
        stats.setSpecialized(all.stream().filter(c -> c.getComponentType() == ComponentType.SPECIALIZED).count());
        stats.setComposite(all.stream().filter(c -> c.getComponentType() == ComponentType.COMPOSITE).count());
        stats.setPublished(all.stream().filter(c -> c.getStatus() == ComponentStatus.PUBLISHED).count());
        return stats;
    }

    /**
     * 转换为DTO
     */
    private ComponentLibraryDTO toDTO(ComponentLibrary entity) {
        ComponentLibraryDTO dto = new ComponentLibraryDTO();
        dto.setId(entity.getId());
        dto.setComponentCode(entity.getComponentCode());
        dto.setComponentName(entity.getComponentName());
        dto.setComponentType(entity.getComponentType());
        dto.setComponentPath(entity.getComponentPath());
        dto.setDiseaseCodes(entity.getDiseaseCodes());
        dto.setIcon(entity.getIcon());
        dto.setDescription(entity.getDescription());
        dto.setSortOrder(entity.getSortOrder());
        dto.setPropsSchema(entity.getPropsSchema());
        dto.setDefaultProps(entity.getDefaultProps());
        dto.setStatus(entity.getStatus());
        dto.setVersion(entity.getVersion());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }

    /**
     * 组件统计信息
     */
    public static class ComponentStats {
        private Long total;
        private Long common;
        private Long specialized;
        private Long composite;
        private Long published;

        public Long getTotal() {
            return total;
        }

        public void setTotal(Long total) {
            this.total = total;
        }

        public Long getCommon() {
            return common;
        }

        public void setCommon(Long common) {
            this.common = common;
        }

        public Long getSpecialized() {
            return specialized;
        }

        public void setSpecialized(Long specialized) {
            this.specialized = specialized;
        }

        public Long getComposite() {
            return composite;
        }

        public void setComposite(Long composite) {
            this.composite = composite;
        }

        public Long getPublished() {
            return published;
        }

        public void setPublished(Long published) {
            this.published = published;
        }
    }
}
