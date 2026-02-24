package com.health.user.service;

import com.health.user.dto.AssignRolesRequest;
import com.health.user.dto.UpdatePreferencesRequest;
import com.health.user.dto.UpdateProfileRequest;
import com.health.user.dto.UserProfileDTO;
import com.health.user.dto.RoleDTO;
import com.health.user.entity.User;
import com.health.user.repository.UserRepository;
import com.health.user.repository.UserRoleRepository;
import com.health.user.repository.RoleRepository;
import com.health.health.common.context.UserContext;
import com.health.health.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;

    // 缓存名称
    private static final String CACHE_NAME_USER = "user";

    /**
     * 获取用户资料
     */
    @Cacheable(value = CACHE_NAME_USER, key = "#userId", unless = "#result == null")
    public UserProfileDTO getUserProfile(Long userId) {
        User user = getUserById(userId);
        return convertToDTO(user);
    }

    /**
     * 获取当前登录用户的资料
     */
    public UserProfileDTO getCurrentUserProfile() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }
        return getUserProfile(userId);
    }

    /**
     * 更新用户资料
     */
    @Transactional
    @CacheEvict(value = CACHE_NAME_USER, key = "#userId")
    public UserProfileDTO updateProfile(Long userId, UpdateProfileRequest request) {
        User user = getUserById(userId);

        // 检查邮箱是否被其他用户使用
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new BusinessException("邮箱已被其他用户使用");
            }
            user.setEmail(request.getEmail());
        }

        if (request.getPreferences() != null) {
            user.setPreferences(request.getPreferences());
        }

        userRepository.save(user);

        log.info("用户资料更新成功: userId={}", userId);

        return convertToDTO(user);
    }

    /**
     * 更新当前登录用户的资料
     */
    @Transactional
    public UserProfileDTO updateCurrentUserProfile(UpdateProfileRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }
        return updateProfile(userId, request);
    }

    /**
     * 更新用户偏好设置
     */
    @Transactional
    @CacheEvict(value = CACHE_NAME_USER, key = "#userId")
    public void updatePreferences(Long userId, UpdatePreferencesRequest request) {
        User user = getUserById(userId);
        user.setPreferences(request.getPreferences());
        userRepository.save(user);
        log.info("用户偏好设置更新成功: userId={}", userId);
    }

    /**
     * 更新当前登录用户的偏好设置
     */
    @Transactional
    public void updateCurrentUserPreferences(UpdatePreferencesRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }
        updatePreferences(userId, request);
    }

    /**
     * 根据ID获取用户
     */
    private User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
    }

    /**
     * 检查用户名是否存在
     */
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    /**
     * 检查邮箱是否存在
     */
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    /**
     * 分页查询用户列表
     */
    public Page<User> getUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    /**
     * 根据条件查询用户
     */
    public Page<User> searchUsers(Specification<User> spec, Pageable pageable) {
        return userRepository.findAll(spec, pageable);
    }

    /**
     * 删除用户
     */
    @Transactional
    public void deleteUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new BusinessException("用户不存在");
        }
        userRepository.deleteById(userId);
        log.info("用户删除成功: userId={}", userId);
    }

    /**
     * 为用户分配角色
     */
    @Transactional
    public void assignRolesToUsers(AssignRolesRequest request) {
        for (Long userId : request.getUserIds()) {
            if (!userRepository.existsById(userId)) {
                throw new BusinessException("用户不存在: " + userId);
            }

            // 先删除用户原有的所有角色
            userRoleRepository.deleteByUserId(userId);

            // 添加新角色
            for (Long roleId : request.getRoleIds()) {
                if (!roleRepository.existsById(roleId)) {
                    throw new BusinessException("角色不存在: " + roleId);
                }
                com.health.user.entity.UserRole userRole = new com.health.user.entity.UserRole();
                userRole.setUserId(userId);
                userRole.setRoleId(roleId);
                userRoleRepository.save(userRole);
            }
        }

        log.info("为用户分配角色成功: userIds={}, roles={}", request.getUserIds().size(), request.getRoleIds().size());
    }

    /**
     * 获取用户的角色列表
     */
    public List<RoleDTO> getUserRolesByUserId(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new BusinessException("用户不存在");
        }

        List<com.health.user.entity.UserRole> userRoles = userRoleRepository.findByUserId(userId);
        return userRoles.stream()
                .map(ur -> {
                    com.health.user.entity.Role role = roleRepository.findById(ur.getRoleId()).orElse(null);
                    if (role == null) {
                        return null;
                    }
                    RoleDTO dto = new RoleDTO();
                    dto.setId(role.getId());
                    dto.setName(role.getName());
                    dto.setCode(role.getCode());
                    dto.setDescription(role.getDescription());
                    dto.setIsEnabled(role.getIsEnabled());
                    dto.setCreatedAt(role.getCreatedAt());
                    dto.setUpdatedAt(role.getUpdatedAt());
                    return dto;
                })
                .filter(dto -> dto != null)
                .collect(Collectors.toList());
    }

    /**
     * 移除用户的角色
     */
    @Transactional
    public void removeUserRole(Long userId, Long roleId) {
        if (!userRepository.existsById(userId)) {
            throw new BusinessException("用户不存在");
        }
        if (!roleRepository.existsById(roleId)) {
            throw new BusinessException("角色不存在");
        }

        userRoleRepository.deleteByUserIdAndRoleId(userId, roleId);
        log.info("移除用户角色成功: userId={}, roleId={}", userId, roleId);
    }

    /**
     * 转换为DTO
     */
    private UserProfileDTO convertToDTO(User user) {
        UserProfileDTO dto = new UserProfileDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setAvatarUrl(user.getAvatarUrl());
        dto.setIsActive(user.getIsActive() != null && user.getIsActive() == 1);
        dto.setPreferences(user.getPreferences());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());
        return dto;
    }
}
