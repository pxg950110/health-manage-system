package com.health.usercenter.user.repository;

import com.health.usercenter.user.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * User Role Repository - Spring Data JPA
 */
public interface UserRoleRepository extends JpaRepository<UserRole, Long> {

    /**
     * 根据用户ID查找用户角色
     */
    List<UserRole> findByUserId(Long userId);

    /**
     * 根据角色ID查找用户角色
     */
    List<UserRole> findByRoleId(Long roleId);

    /**
     * 删除用户的所有角色
     */
    void deleteByUserId(Long userId);

    /**
     * 删除用户的指定角色
     */
    void deleteByUserIdAndRoleId(Long userId, Long roleId);
}

