package com.health.common.security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.security.access.prepost.PreAuthorize;

/**
 * 用户权限注解（包括管理员）
 * 
 * 使用示例：
 * <pre>
 * &#64;GetMapping
 * &#64;RequireUser
 * public Result<List<Patient>> list() {
 *     // 所有认证用户都可以执行
 * }
 * </pre>
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
public @interface RequireUser {
}
