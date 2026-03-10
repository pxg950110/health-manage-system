package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.DictTagValue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DictTagValueRepository extends JpaRepository<DictTagValue, Long> {

    List<DictTagValue> findByTagIdOrderBySortOrder(Long tagId);

    @Query("SELECT v FROM DictTagValue v WHERE v.tagId = :tagId AND v.isActive = true ORDER BY v.sortOrder")
    List<DictTagValue> findActiveByTagId(@Param("tagId") Long tagId);

    @Query("SELECT v FROM DictTagValue v WHERE v.tagId = :tagId AND v.isDefault = true")
    DictTagValue findDefaultValueByTagId(@Param("tagId") Long tagId);
}

