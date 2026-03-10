package com.health.datacenter.data.service;

import com.health.datacenter.data.dto.EmpiMergeRequestDTO;

import java.time.LocalDate;
import java.util.List;

/**
 * EMPI合并服务接口
 * 提供重复患者检测、EMPI记录合并、合并日志记录、合并撤销功能
 */
public interface EmpiMergeService {

    /**
     * 检测可能的重复患者（基于身份证号）
     *
     * @param patientId 患者ID
     * @return 可能重复的患者ID列表
     */
    List<Long> detectDuplicatesByIdCard(String patientId);

    /**
     * 检测可能的重复患者（基于手机号）
     *
     * @param patientId 患者ID
     * @return 可能重复的患者ID列表
     */
    List<Long> detectDuplicatesByPhone(String patientId);

    /**
     * 检测可能的重复患者（基于姓名和生日）
     *
     * @param patientId 患者ID
     * @return 可能重复的患者ID列表
     */
    List<Long> detectDuplicatesByNameAndBirthDate(String patientId);

    /**
     * 综合检测重复患者
     *
     * @param patientId 患者ID
     * @return 可能重复的患者ID列表（按相似度降序排序）
     */
    List<DuplicateCandidate> detectDuplicatesComprehensive(String patientId);

    /**
     * 计算两个患者之间的相似度
     *
     * @param patientId1 患者ID1
     * @param patientId2 患者ID2
     * @return 相似度分数 (0-100)
     */
    Double calculateSimilarity(String patientId1, String patientId2);

    /**
     * 合并EMPI记录
     *
     * @param request 合并请求
     * @return 合并后的主EMPI记录ID
     */
    Long mergeEmpiRecords(EmpiMergeRequestDTO request);

    /**
     * 批量合并EMPI记录
     *
     * @param masterEmpiId  主EMPI ID
     * @param mergedEmpiIds 被合并的EMPI ID列表
     * @param mergeReason   合并原因
     * @param operatorId    操作人员ID
     * @return 合并记录数
     */
    Integer batchMergeEmpiRecords(Long masterEmpiId, List<Long> mergedEmpiIds,
                                   String mergeReason, Long operatorId);

    /**
     * 撤销合并操作
     *
     * @param mergeLogId 合并日志ID
     * @return 撤销是否成功
     */
    Boolean rollbackMerge(Long mergeLogId);

    /**
     * 获取患者的合并历史
     *
     * @param empiId EMPI ID
     * @return 合并历史记录
     */
    List<MergeHistoryRecord> getMergeHistory(Long empiId);

    /**
     * 检查患者是否已被合并
     *
     * @param empiId EMPI ID
     * @return 是否已被合并
     */
    Boolean isMerged(Long empiId);

    /**
     * 获取患者的主记录ID
     *
     * @param empiId EMPI ID
     * @return 主记录ID，如果未被合并则返回自身
     */
    Long getMasterEmpiId(Long empiId);

    /**
     * 获取所有合并到指定主记录的EMPI ID列表
     *
     * @param masterEmpiId 主EMPI ID
     * @return 被合并的EMPI ID列表
     */
    List<Long> getMergedEmpiIds(Long masterEmpiId);

    /**
     * 重复候选者信息
     */
    class DuplicateCandidate {
        private Long empiId;
        private String patientId;
        private String name;
        private Double similarity;
        private String matchReason;

        public DuplicateCandidate() {}

        public DuplicateCandidate(Long empiId, String patientId, String name,
                                  Double similarity, String matchReason) {
            this.empiId = empiId;
            this.patientId = patientId;
            this.name = name;
            this.similarity = similarity;
            this.matchReason = matchReason;
        }

        // Getters and Setters
        public Long getEmpiId() { return empiId; }
        public void setEmpiId(Long empiId) { this.empiId = empiId; }
        public String getPatientId() { return patientId; }
        public void setPatientId(String patientId) { this.patientId = patientId; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public Double getSimilarity() { return similarity; }
        public void setSimilarity(Double similarity) { this.similarity = similarity; }
        public String getMatchReason() { return matchReason; }
        public void setMatchReason(String matchReason) { this.matchReason = matchReason; }
    }

    /**
     * 合并历史记录
     */
    class MergeHistoryRecord {
        private Long mergeLogId;
        private Long masterEmpiId;
        private Long mergedEmpiId;
        private String mergeReason;
        private LocalDate mergedAt;
        private Long mergedBy;
        private Boolean isRolledBack;
        private LocalDate rollbackTime;

        // Getters and Setters
        public Long getMergeLogId() { return mergeLogId; }
        public void setMergeLogId(Long mergeLogId) { this.mergeLogId = mergeLogId; }
        public Long getMasterEmpiId() { return masterEmpiId; }
        public void setMasterEmpiId(Long masterEmpiId) { this.masterEmpiId = masterEmpiId; }
        public Long getMergedEmpiId() { return mergedEmpiId; }
        public void setMergedEmpiId(Long mergedEmpiId) { this.mergedEmpiId = mergedEmpiId; }
        public String getMergeReason() { return mergeReason; }
        public void setMergeReason(String mergeReason) { this.mergeReason = mergeReason; }
        public LocalDate getMergedAt() { return mergedAt; }
        public void setMergedAt(LocalDate mergedAt) { this.mergedAt = mergedAt; }
        public Long getMergedBy() { return mergedBy; }
        public void setMergedBy(Long mergedBy) { this.mergedBy = mergedBy; }
        public Boolean getIsRolledBack() { return isRolledBack; }
        public void setIsRolledBack(Boolean isRolledBack) { this.isRolledBack = isRolledBack; }
        public LocalDate getRollbackTime() { return rollbackTime; }
        public void setRollbackTime(LocalDate rollbackTime) { this.rollbackTime = rollbackTime; }
    }
}
