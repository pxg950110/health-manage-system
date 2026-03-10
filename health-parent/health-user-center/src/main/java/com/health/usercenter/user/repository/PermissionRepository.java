package com.health.usercenter.user.repository;

import com.health.usercenter.user.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.PagingAndSortingRepository;

import java.util.List;
import java.util.Optional;

/**
 * Permission Repository - Spring Data JPA
 */
public interface PermissionRepository extends
        JpaRepository<Permission, Long>,
        JpaSpecificationExecutor<Permission>,
        PagingAndSortingRepository<Permission, Long> {

    Optional<Permission> findByCode(String code);
    List<Permission> findByResourceType(String resourceType);
}

