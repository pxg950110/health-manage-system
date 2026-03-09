package com.health.common.security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.security.access.prepost.PreAuthorize;

/**
 * 管理员权限注解
 * 
 * 使用示例：
 * <pre>
 * &#64;DeleteMapping("/{id}")
 * &#64;RequireAdmin
 * public Result<Void> delete(@PathVariable Long id) {
 *     // 只有管理员可以执行
 * }
 * </pre>
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@PreAuthorize("hasRole('ADMIN')")
public @interface RequireAdmin {
}
