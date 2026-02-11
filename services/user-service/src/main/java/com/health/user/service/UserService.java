package com.health.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.health.user.dto.UpdatePreferencesRequest;
import com.health.user.dto.UpdateProfileRequest;
import com.health.user.dto.UserProfileDTO;
import com.health.user.entity.User;
import com.health.user.repository.UserMapper;
import com.health.common.context.UserContext;
import com.health.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;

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
            LambdaQueryWrapper<User> emailQuery = new LambdaQueryWrapper<>();
            emailQuery.eq(User::getEmail, request.getEmail())
                    .ne(User::getId, userId);
            if (userMapper.exists(emailQuery)) {
                throw new BusinessException("邮箱已被其他用户使用");
            }
            user.setEmail(request.getEmail());
        }

        if (request.getPreferences() != null) {
            user.setPreferences(request.getPreferences());
        }

        userMapper.updateById(user);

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
        userMapper.updateById(user);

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
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return user;
    }

    /**
     * 转换为DTO
     */
    private UserProfileDTO convertToDTO(User user) {
        UserProfileDTO dto = new UserProfileDTO();
        BeanUtils.copyProperties(user, dto);
        // 不返回密码字段
        return dto;
    }
}
