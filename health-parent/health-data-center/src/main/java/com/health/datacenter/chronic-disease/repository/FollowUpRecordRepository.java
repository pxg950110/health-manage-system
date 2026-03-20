package com.health.datacenter.chronicdisease.repository;

import com.health.datacenter.chronicdisease.entity.FollowUpRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 随访记录仓库
 */
@Repository
public interface FollowUpRecordRepository extends JpaRepository<FollowUpRecord, Long> {

    /**
     * 根据随访ID查找
     */
    Optional<FollowUpRecord> findByFollowUpId(String followUpId);

    /**
     * 根据EMPI和疾病代码分页查询
     */
    @Query("SELECT f FROM FollowUpRecord f WHERE f.empi = :empi AND f.diseaseCode = :diseaseCode ORDER BY f.followUpDate DESC")
    Page<FollowUpRecord> findByEmpiAndDiseaseCode(
        @Param("empi") String empi,
        @Param("diseaseCode") String diseaseCode,
        Pageable pageable
    );

    /**
     * 根据EMPI查询所有随访记录
     */
    List<FollowUpRecord> findByEmpiOrderByFollowUpDateDesc(String empi);

    /**
     * 根据EMPI和疾病代码查询所有随访记录
     */
    List<FollowUpRecord> findByEmpiAndDiseaseCodeOrderByFollowUpDateDesc(String empi, String diseaseCode);

    /**
     * 查询待提醒的随访记录
     */
    @Query("SELECT f FROM FollowUpRecord f WHERE f.nextFollowUpDate = :date AND f.reminderEnabled = true")
    List<FollowUpRecord> findFollowUpsToRemind(@Param("date") String date);

    /**
     * 查询某个疾病的随访记录数量
     */
    long countByDiseaseCode(String diseaseCode);

    /**
     * 查询某个患者的随访记录数量
     */
    long countByEmpiAndDiseaseCode(String empi, String diseaseCode);

    /**
     * 查询最近一次随访记录
     */
    Optional<FollowUpRecord> findFirstByEmpiAndDiseaseCodeOrderByFollowUpDateDesc(String empi, String diseaseCode);

    /**
     * 删除患者的所有随访记录
     */
    void deleteByEmpiAndDiseaseCode(String empi, String diseaseCode);
}
