package com.health.usercenter.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 用户权限DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPermissionsDTO {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 角色列表
     */
    private List<RoleItem> roles;

    /**
     * 权限列表
     */
    private List<PermissionItem> permissions;

    /**
     * 角色项
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RoleItem {
        private Long id;
        private String name;
        private String code;
    }

    /**
     * 权限项
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PermissionItem {
        private Long id;
        private String name;
        private String code;
        private String resourceType;
        private String resourcePath;
    }
}

