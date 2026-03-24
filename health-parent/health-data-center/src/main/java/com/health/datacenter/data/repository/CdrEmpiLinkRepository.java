package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.CdrEmpiLink;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * CDR EMPI关联Repository
 */
@Repository
public interface CdrEmpiLinkRepository extends JpaRepository<CdrEmpiLink, Long> {

    Optional<CdrEmpiLink> findByEmpi(String empi);

    Optional<CdrEmpiLink> findBySourceSystemAndSourcePatientId(String sourceSystem, String sourcePatientId);

    List<CdrEmpiLink> findBySourceSystem(String sourceSystem);

    List<CdrEmpiLink> findByLinkStatus(String linkStatus);

    List<CdrEmpiLink> findByLinkType(String linkType);

    Page<CdrEmpiLink> findByLinkStatus(String linkStatus, Pageable pageable);

    @Query("SELECT el FROM CdrEmpiLink el WHERE el.sourceIdCard = :idCard")
    List<CdrEmpiLink> findByIdCard(@Param("idCard") String idCard);

    @Query("SELECT el FROM CdrEmpiLink el WHERE el.confidenceScore >= :minScore ORDER BY el.confidenceScore DESC")
    List<CdrEmpiLink> findByHighConfidence(@Param("minScore") Integer minScore);

    @Query("SELECT COUNT(el) FROM CdrEmpiLink el WHERE el.sourceSystem = :system")
    long countBySourceSystem(@Param("system") String system);

    @Query("SELECT el.sourceSystem, COUNT(el) FROM CdrEmpiLink el GROUP BY el.sourceSystem")
    List<Object[]> countGroupBySourceSystem();

    @Query("SELECT el.linkStatus, COUNT(el) FROM CdrEmpiLink el GROUP BY el.linkStatus")
    List<Object[]> countGroupByLinkStatus();

    @Modifying
    @Query("UPDATE CdrEmpiLink el SET el.linkStatus = :status WHERE el.empi = :empi")
    int updateLinkStatusByEmpi(@Param("empi") String empi, @Param("status") String status);

    @Modifying
    @Query("UPDATE CdrEmpiLink el SET el.lastVerifiedAt = CURRENT_TIMESTAMP WHERE el.empi = :empi")
    int updateVerifiedAtByEmpi(@Param("empi") String empi);

    boolean existsByEmpi(String empi);

    boolean existsBySourceSystemAndSourcePatientId(String sourceSystem, String sourcePatientId);
}
