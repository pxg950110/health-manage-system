package com.health.usercenter.user.service;

import com.health.common.exception.BusinessException;
import com.health.usercenter.user.dto.CreateDepartmentRequest;
import com.health.usercenter.user.dto.DepartmentDTO;
import com.health.usercenter.user.dto.UpdateDepartmentRequest;
import com.health.usercenter.user.entity.UserDepartment;
import com.health.usercenter.user.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 科室服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    /**
     * 创建科室
     */
    @Transactional
    public DepartmentDTO createDepartment(CreateDepartmentRequest request) {
        if (departmentRepository.existsByCode(request.getCode())) {
            throw new BusinessException("科室编码已存在: " + request.getCode());
        }

        UserDepartment department = new UserDepartment();
        department.setName(request.getName());
        department.setCode(request.getCode());
        department.setParentId(request.getParentId());
        department.setType(request.getType());
        department.setDescription(request.getDescription());
        department.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        department.setIsEnabled(request.getIsEnabled() != null ? request.getIsEnabled() : 1);
        department.setIsSystem(0);
        department.setCreatedAt(LocalDateTime.now());

        departmentRepository.save(department);

        log.info("科室创建成功: id={}, code={}, name={}", department.getId(), department.getCode(), department.getName());

        return convertToDTO(department);
    }

    /**
     * 根据ID获取科室
     */
    public DepartmentDTO getDepartmentById(Long id) {
        UserDepartment department = departmentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("科室不存在"));
        return convertToDTO(department);
    }

    /**
     * 获取所有科室
     */
    public List<DepartmentDTO> getAllDepartments() {
        return departmentRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 获取启用的科室列表
     */
    public List<DepartmentDTO> getEnabledDepartments() {
        return departmentRepository.findByIsEnabled(1).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 分页查询科室
     */
    public Page<DepartmentDTO> getDepartments(Pageable pageable) {
        return departmentRepository.findAll(pageable)
                .map(this::convertToDTO);
    }

    /**
     * 条件查询科室
     */
    public Page<DepartmentDTO> searchDepartments(Specification<UserDepartment> spec, Pageable pageable) {
        return departmentRepository.findAll(spec, pageable)
                .map(this::convertToDTO);
    }

    /**
     * 获取子科室
     */
    public List<DepartmentDTO> getSubDepartments(Long parentId) {
        return departmentRepository.findByParentId(parentId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 根据类型获取科室
     */
    public List<DepartmentDTO> getDepartmentsByType(String type) {
        return departmentRepository.findByType(type).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 更新科室
     */
    @Transactional
    public DepartmentDTO updateDepartment(Long id, UpdateDepartmentRequest request) {
        UserDepartment department = departmentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("科室不存在"));

        if (department.getIsSystem() == 1) {
            throw new BusinessException("系统内置科室不允许修改");
        }

        if (request.getName() != null) {
            department.setName(request.getName());
        }
        if (request.getParentId() != null) {
            if (request.getParentId().equals(id)) {
                throw new BusinessException("父科室不能是自己");
            }
            department.setParentId(request.getParentId());
        }
        if (request.getType() != null) {
            department.setType(request.getType());
        }
        if (request.getDescription() != null) {
            department.setDescription(request.getDescription());
        }
        if (request.getSortOrder() != null) {
            department.setSortOrder(request.getSortOrder());
        }
        if (request.getIsEnabled() != null) {
            department.setIsEnabled(request.getIsEnabled());
        }
        department.setUpdatedAt(LocalDateTime.now());

        departmentRepository.save(department);

        log.info("科室更新成功: id={}", id);

        return convertToDTO(department);
    }

    /**
     * 删除科室
     */
    @Transactional
    public void deleteDepartment(Long id) {
        UserDepartment department = departmentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("科室不存在"));

        if (department.getIsSystem() == 1) {
            throw new BusinessException("系统内置科室不允许删除");
        }

        List<UserDepartment> subDepartments = departmentRepository.findByParentId(id);
        if (!subDepartments.isEmpty()) {
            throw new BusinessException("存在子科室，无法删除");
        }

        departmentRepository.deleteById(id);

        log.info("科室删除成功: id={}", id);
    }

    /**
     * 转换为DTO
     */
    private DepartmentDTO convertToDTO(UserDepartment department) {
        DepartmentDTO dto = new DepartmentDTO();
        dto.setId(department.getId());
        dto.setName(department.getName());
        dto.setCode(department.getCode());
        dto.setParentId(department.getParentId());
        dto.setType(department.getType());
        dto.setDescription(department.getDescription());
        dto.setSortOrder(department.getSortOrder());
        dto.setIsEnabled(department.getIsEnabled());
        dto.setIsSystem(department.getIsSystem());
        dto.setCreatedAt(department.getCreatedAt());
        dto.setUpdatedAt(department.getUpdatedAt());

        if (department.getParentId() != null) {
            departmentRepository.findById(department.getParentId())
                    .ifPresent(parent -> dto.setParentName(parent.getName()));
        }

        return dto;
    }
}

