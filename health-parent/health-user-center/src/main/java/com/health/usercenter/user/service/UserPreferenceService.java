package com.health.usercenter.user.service;

import com.health.usercenter.user.dto.ThemeDTO;
import com.health.usercenter.user.dto.UserPreferenceDTO;
import com.health.usercenter.user.entity.UserPreference;
import com.health.usercenter.user.repository.UserPreferenceRepository;
import com.health.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户偏好设置服务 - Spring Data JPA 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserPreferenceService {

    private final UserPreferenceRepository userPreferenceRepository;

    private static final String CACHE_NAME = "userPreference";

    /**
     * 获取用户的所有偏好设置
     */
    @Cacheable(value = CACHE_NAME, key = "#userId")
    public List<UserPreferenceDTO> getUserPreferences(Long userId) {
        return userPreferenceRepository.findByUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 获取用户特定类型的偏好设置
     */
    @Cacheable(value = CACHE_NAME, key = "#userId + ':' + #preferenceType")
    public UserPreferenceDTO getUserPreference(Long userId, String preferenceType) {
        UserPreference pref = userPreferenceRepository.findByUserIdAndPreferenceType(userId, preferenceType);
        if (pref == null) {
            throw new BusinessException("偏好设置不存在");
        }
        return convertToDTO(pref);
    }

    /**
     * 创建或更新用户偏好设置
     */
    @Transactional
    @CacheEvict(value = CACHE_NAME, key = "#userId + ':' + #preferenceType")
    public UserPreferenceDTO saveUserPreference(Long userId, String preferenceType, String preferenceData) {
        UserPreference preference = userPreferenceRepository.findByUserIdAndPreferenceType(userId, preferenceType);

        if (preference == null) {
            // 创建新的偏好设置
            preference = new UserPreference();
            preference.setUserId(userId);
            preference.setPreferenceType(preferenceType);
            preference.setPreferenceData(preferenceData);
            log.info("创建用户偏好设置: userId={}, type={}", userId, preferenceType);
        } else {
            // 更新现有偏好设置
            preference.setPreferenceData(preferenceData);
            log.info("更新用户偏好设置: userId={}, type={}", userId, preferenceType);
        }

        UserPreference saved = userPreferenceRepository.save(preference);
        return convertToDTO(saved);
    }

    /**
     * 删除用户偏好设置
     */
    @Transactional
    @CacheEvict(value = CACHE_NAME, key = "#userId + ':' + #preferenceType")
    public void deleteUserPreference(Long userId, String preferenceType) {
        userPreferenceRepository.deleteByUserIdAndPreferenceType(userId, preferenceType);
        log.info("删除用户偏好设置: userId={}, type={}", userId, preferenceType);
    }

    /**
     * 转换为DTO
     */
    private UserPreferenceDTO convertToDTO(UserPreference preference) {
        return UserPreferenceDTO.builder()
                .id(preference.getId())
                .userId(preference.getUserId())
                .preferenceType(preference.getPreferenceType())
                .preferenceData(preference.getPreferenceData())
                .createdAt(preference.getCreatedAt() != null ? preference.getCreatedAt().toString() : null)
                .updatedAt(preference.getUpdatedAt() != null ? preference.getUpdatedAt().toString() : null)
                .build();
    }

    /**
     * 转换为ThemeDTO
     */
    public ThemeDTO getThemePreference(Long userId) {
        UserPreference pref = userPreferenceRepository.findByUserIdAndPreferenceType(userId, "theme");
        if (pref == null) {
            // 返回默认主题
            ThemeDTO defaultTheme = new ThemeDTO();
            defaultTheme.setMode("light");
            return defaultTheme;
        }
        // 简化处理 - 实际应解析JSON数据
        ThemeDTO theme = new ThemeDTO();
        theme.setMode(pref.getPreferenceData()); // 简化处理
        return theme;
    }
}

