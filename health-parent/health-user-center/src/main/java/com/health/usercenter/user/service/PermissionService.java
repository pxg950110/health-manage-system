package com.health.usercenter.user.service;

import com.health.usercenter.user.dto.CreatePermissionRequest;
import com.health.usercenter.user.dto.UpdatePermissionRequest;
import com.health.usercenter.user.entity.Permission;
import com.health.usercenter.user.repository.PermissionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PermissionService {

    private final PermissionRepository permissionRepository;

    @Cacheable(value = "permissions", key = "#root.methodName")
    public List<Permission> getAllPermissions() {
        return permissionRepository.findAll();
    }

    @Cacheable(value = "permissions", key = "#id")
    public Permission getPermissionById(Long id) {
        return permissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("权限不存在"));
    }

    @Cacheable(value = "permissions", key = "'code:' + #code")
    public Permission getPermissionByCode(String code) {
        return permissionRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("权限不存在"));
    }

    @Cacheable(value = "permissions", key = "'type:' + #type")
    public List<Permission> getPermissionsByResourceType(String type) {
        return permissionRepository.findByResourceType(type);
    }

    @CacheEvict(value = "permissions", allEntries = true)
    @Transactional
    public Permission createPermission(CreatePermissionRequest request) {
        Permission permission = new Permission();
        permission.setCode(request.getCode());
        permission.setName(request.getName());
        permission.setDescription(request.getDescription());
        permission.setResourceType(request.getResourceType());
        permission.setResourcePath(request.getResourcePath());
        permission.setParentId(request.getParentId());
        permission.setSortOrder(request.getSortOrder());
        
        return permissionRepository.save(permission);
    }

    @CacheEvict(value = "permissions", allEntries = true)
    @Transactional
    public Permission updatePermission(Long id, UpdatePermissionRequest request) {
        Permission permission = getPermissionById(id);
        
        if (request.getName() != null) {
            permission.setName(request.getName());
        }
        if (request.getDescription() != null) {
            permission.setDescription(request.getDescription());
        }
        if (request.getSortOrder() != null) {
            permission.setSortOrder(request.getSortOrder());
        }
        
        return permissionRepository.save(permission);
    }

    @CacheEvict(value = "permissions", allEntries = true)
    @Transactional
    public void deletePermission(Long id) {
        Permission permission = getPermissionById(id);
        permissionRepository.delete(permission);
    }
}

