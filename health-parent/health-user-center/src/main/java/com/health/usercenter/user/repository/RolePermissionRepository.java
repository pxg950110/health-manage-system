package com.health.usercenter.user.repository;

import com.health.usercenter.user.entity.RolePermission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Role Permission Repository - Spring Data JPA
 */
public interface RolePermissionRepository extends JpaRepository<RolePermission, Long> {

    /**
     * 根据角色ID查找所有权限ID
     */
    List<Long> findPermissionIdsByRoleId(Long roleId);

    /**
     * 根据角色ID删除所有权限
     */
    void deleteByRoleId(Long roleId);

    /**
     * 根据角色ID和权限ID查找
     */
    RolePermission findByRoleIdAndPermissionId(Long roleId, Long permissionId);
}

