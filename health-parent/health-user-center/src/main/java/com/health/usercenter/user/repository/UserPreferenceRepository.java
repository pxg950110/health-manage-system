package com.health.usercenter.user.repository;

import com.health.usercenter.user.entity.UserPreference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

/**
 * User Preference Repository - Spring Data JPA
 */
public interface UserPreferenceRepository extends
        JpaRepository<UserPreference, Long>,
        JpaSpecificationExecutor<UserPreference> {

    /**
     * 根据用户ID查找所有偏好设置
     */
    List<UserPreference> findByUserId(Long userId);

    /**
     * 根据用户ID和偏好类型查找
     */
    UserPreference findByUserIdAndPreferenceType(Long userId, String preferenceType);

    /**
     * 根据用户ID和偏好类型删除
     */
    void deleteByUserIdAndPreferenceType(Long userId, String preferenceType);
}

