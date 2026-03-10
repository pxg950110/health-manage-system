package com.health.usercenter.user.service;

import com.health.usercenter.user.dto.CreateRoleRequest;
import com.health.usercenter.user.dto.RoleDTO;
import com.health.usercenter.user.dto.UpdateRoleRequest;
import com.health.usercenter.user.entity.Role;
import com.health.usercenter.user.entity.RolePermission;
import com.health.usercenter.user.repository.RoleRepository;
import com.health.usercenter.user.repository.RolePermissionRepository;
import com.health.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色服务 - Spring Data JPA 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;
    private final RolePermissionRepository rolePermissionRepository;

    private static final String CACHE_NAME = "role";

    /**
     * 获取所有角色
     */
    @Cacheable(value = CACHE_NAME, key = "'all'")
    public List<RoleDTO> getAllRoles() {
        return roleRepository.findAll().stream()
                .filter(role -> role.getIsEnabled() == 1)
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 根据ID获取角色
     */
    @Cacheable(value = CACHE_NAME, key = "#id")
    public RoleDTO getRoleById(Long id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new BusinessException("角色不存在"));
        return convertToDTO(role);
    }

    /**
     * 创建角色
     */
    @Transactional
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public RoleDTO createRole(CreateRoleRequest request) {
        if (roleRepository.existsByCode(request.getCode())) {
            throw new BusinessException("角色编码已存在");
        }

        Role role = new Role();
        role.setName(request.getName());
        role.setCode(request.getCode());
        role.setDescription(request.getDescription());
        role.setIsEnabled(1);

        Role saved = roleRepository.save(role);
        log.info("角色创建成功: roleId={}", saved.getId());

        return convertToDTO(saved);
    }

    /**
     * 更新角色
     */
    @Transactional
    @CacheEvict(value = CACHE_NAME, key = "#id")
    public RoleDTO updateRole(Long id, UpdateRoleRequest request) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new BusinessException("角色不存在"));

        if (request.getName() != null) {
            role.setName(request.getName());
        }
        if (request.getDescription() != null) {
            role.setDescription(request.getDescription());
        }

        Role saved = roleRepository.save(role);
        log.info("角色更新成功: roleId={}", saved.getId());

        return convertToDTO(saved);
    }

    /**
     * 删除角色
     */
    @Transactional
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public void deleteRole(Long id) {
        if (!roleRepository.existsById(id)) {
            throw new BusinessException("角色不存在");
        }

        rolePermissionRepository.deleteByRoleId(id);
        roleRepository.deleteById(id);
        log.info("角色删除成功: roleId={}", id);
    }

    /**
     * 为角色分配权限
     */
    @Transactional
    @CacheEvict(value = CACHE_NAME, key = "#roleId")
    public void assignPermissionsToRole(Long roleId, List<Long> permissionIds) {
        if (!roleRepository.existsById(roleId)) {
            throw new BusinessException("角色不存在");
        }

        // 先删除角色原有的所有权限
        rolePermissionRepository.deleteByRoleId(roleId);

        // 添加新权限
        for (Long permissionId : permissionIds) {
            RolePermission rolePermission = new RolePermission();
            rolePermission.setRoleId(roleId);
            rolePermission.setPermissionId(permissionId);
            rolePermissionRepository.save(rolePermission);
        }

        log.info("为角色分配权限成功: roleId={}, permissions={}", roleId, permissionIds.size());
    }

    /**
     * 转换为DTO
     */
    private RoleDTO convertToDTO(Role role) {
        RoleDTO dto = new RoleDTO();
        dto.setId(role.getId());
        dto.setName(role.getName());
        dto.setCode(role.getCode());
        dto.setDescription(role.getDescription());
        dto.setIsEnabled(role.getIsEnabled());
        dto.setCreatedAt(role.getCreatedAt());
        dto.setUpdatedAt(role.getUpdatedAt());
        return dto;
    }
}

