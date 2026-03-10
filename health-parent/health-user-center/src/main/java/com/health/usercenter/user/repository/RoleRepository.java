package com.health.usercenter.user.repository;

import com.health.usercenter.user.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.PagingAndSortingRepository;

import java.util.Optional;

/**
 * Role Repository - Spring Data JPA
 */
public interface RoleRepository extends
        JpaRepository<Role, Long>,
        JpaSpecificationExecutor<Role>,
        PagingAndSortingRepository<Role, Long> {

    /**
     * 根据编码查找角色
     */
    Optional<Role> findByCode(String code);

    /**
     * 检查编码是否存在
     */
    boolean existsByCode(String code);
}

