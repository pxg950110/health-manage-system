package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.CdrPrescriptionItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * CDR处方药品明细Repository
 * 提供处方药品数据的数据库访问操作
 */
@Repository
public interface CdrPrescriptionItemRepository extends JpaRepository<CdrPrescriptionItem, Long> {

    /**
     * 根据处方ID查询
     */
    List<CdrPrescriptionItem> findByPrescriptionId(String prescriptionId);

    /**
     * 根据处方ID查询（未删除）
     */
    List<CdrPrescriptionItem> findByPrescriptionIdAndDeletedFalse(String prescriptionId);

    /**
     * 根据患者ID查询
     */
    List<CdrPrescriptionItem> findByPatientId(String patientId);

    /**
     * 根据患者ID查询（未删除）
     */
    List<CdrPrescriptionItem> findByPatientIdAndDeletedFalse(String patientId);

    /**
     * 根据药品编码查询
     */
    List<CdrPrescriptionItem> findByDrugCode(String drugCode);

    /**
     * 根据ATC编码查询
     */
    List<CdrPrescriptionItem> findByAtcCode(String atcCode);

    /**
     * 查询患者的当前有效用药
     * 处方日期在指定范围内且未删除
     */
    @Query("SELECT i FROM CdrPrescriptionItem i WHERE i.patientId = :patientId " +
           "AND i.deleted = false " +
           "AND (i.endDate IS NULL OR i.endDate >= :currentDate) " +
           "ORDER BY i.prescriptionDate DESC, i.drugName")
    List<CdrPrescriptionItem> findCurrentMedications(@Param("patientId") String patientId,
                                                     @Param("currentDate") LocalDate currentDate);

    /**
     * 查询患者在日期范围内的用药记录
     */
    @Query("SELECT i FROM CdrPrescriptionItem i WHERE i.patientId = :patientId " +
           "AND i.deleted = false " +
           "AND i.prescriptionDate BETWEEN :startDate AND :endDate " +
           "ORDER BY i.prescriptionDate DESC")
    List<CdrPrescriptionItem> findByPatientIdAndDateRange(@Param("patientId") String patientId,
                                                          @Param("startDate") LocalDate startDate,
                                                          @Param("endDate") LocalDate endDate);

    /**
     * 统计患者的当前用药数量
     */
    @Query("SELECT COUNT(i) FROM CdrPrescriptionItem i WHERE i.patientId = :patientId " +
           "AND i.deleted = false " +
           "AND (i.endDate IS NULL OR i.endDate >= :currentDate)")
    Long countCurrentMedications(@Param("patientId") String patientId,
                                @Param("currentDate") LocalDate currentDate);

    /**
     * 检查处方明细ID是否存在
     */
    boolean existsByItemId(String itemId);

    /**
     * 根据处方ID删除所有明细（逻辑删除）
     */
    @Query("UPDATE CdrPrescriptionItem i SET i.deleted = true WHERE i.prescriptionId = :prescriptionId")
    void softDeleteByPrescriptionId(@Param("prescriptionId") String prescriptionId);

    /**
     * 查询患者特殊药品（麻醉、精神药品）
     */
    @Query("SELECT i FROM CdrPrescriptionItem i WHERE i.patientId = :patientId " +
           "AND i.deleted = false " +
           "AND (i.isNarcotic = true OR i.isPsychotropic = true) " +
           "AND (i.endDate IS NULL OR i.endDate >= :currentDate) " +
           "ORDER BY i.prescriptionDate DESC")
    List<CdrPrescriptionItem> findSpecialMedications(@Param("patientId") String patientId,
                                                     @Param("currentDate") LocalDate currentDate);

    /**
     * 查询患者抗生素用药
     */
    @Query("SELECT i FROM CdrPrescriptionItem i WHERE i.patientId = :patientId " +
           "AND i.deleted = false " +
           "AND i.isAntibiotic = true " +
           "AND (i.endDate IS NULL OR i.endDate >= :currentDate) " +
           "ORDER BY i.prescriptionDate DESC")
    List<CdrPrescriptionItem> findAntibioticMedications(@Param("patientId") String patientId,
                                                        @Param("currentDate") LocalDate currentDate);

    /**
     * 根据患者ID和药品编码查询重复用药
     */
    @Query("SELECT i FROM CdrPrescriptionItem i WHERE i.patientId = :patientId " +
           "AND i.drugCode = :drugCode " +
           "AND i.deleted = false " +
           "AND (i.endDate IS NULL OR i.endDate >= :currentDate)")
    List<CdrPrescriptionItem> findDuplicateMedications(@Param("patientId") String patientId,
                                                      @Param("drugCode") String drugCode,
                                                      @Param("currentDate") LocalDate currentDate);

    /**
     * 根据ATC编码查询患者用药（用于检测同类药物）
     */
    @Query("SELECT i FROM CdrPrescriptionItem i WHERE i.patientId = :patientId " +
           "AND i.atcCode = :atcCode " +
           "AND i.deleted = false " +
           "AND (i.endDate IS NULL OR i.endDate >= :currentDate)")
    List<CdrPrescriptionItem> findByAtcCodeAndPatient(@Param("patientId") String patientId,
                                                      @Param("atcCode") String atcCode,
                                                      @Param("currentDate") LocalDate currentDate);
}
