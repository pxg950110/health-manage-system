package com.health.usercenter.management.dto.merge;

import com.health.usercenter.management.dto.PatientDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 重复患者检测请求
 */
@Data
@Builder
@NoArgsConstructor
public class DuplicateCheckRequest {


    /**
     * 指定患者ID列表，为空则检查全部
     */
    private List<Long> patientIds;

    /**
     * 匹配阈值(0-1)，默认0.8
     */
    private Double threshold = 0.8;

    /**
     * 匹配字段列表
     */
    private List<String> matchFields;

    /**
     * 检测模式
     */
    private String mode = "auto"; // auto, manual
}

/**
 * 重复患者组DTO
 */
@Data
@Builder
@NoArgsConstructor
public class DuplicateGroupDTO {

    /**
     * 组ID
     */
    private String groupId;

    /**
     * 匹配置信度分数
     */
    private Double matchScore;

    /**
     * 匹配原因
     */
    private String matchReason;

    /**
     * 匹配的字段
     */
    private List<String> matchedFields;

    /**
     * 组内患者列表
     */
    private List<PatientMatchDTO> patients;
}

/**
 * 患者匹配信息DTO
 */
@Data
@Builder
@NoArgsConstructor
public class PatientMatchDTO {

    private Long id;
    private String patientNo;
    private String name;
    private String gender;
    private String birthDate;
    private String phone;
    private String idCard;
    private String status;
    private String riskLevel;
    private Integer recordCount; // 关联记录数
    private java.time.LocalDateTime createdAt;
}

/**
 * 合并请求
 */
@Data
@Builder
@NoArgsConstructor
public class MergeRequest {


    /**
     * 主患者ID
     */
    @jakarta.validation.constraints.NotNull
    private Long masterPatientId;

    /**
     * 被合并患者ID列表
     */
    @jakarta.validation.constraints.NotEmpty
    private List<Long> mergedPatientIds;

    /**
     * 合并原因
     */
    private String mergeReason;

    /**
     * 合并策略
     */
    private MergeStrategy strategy = MergeStrategy.MASTER_WINS;
}

/**
 * 合并策略枚举
 */
public enum MergeStrategy {
    /**
     * 主记录优先
     */
    MASTER_WINS,

    /**
     * 最新数据优先
     */
    NEWEST_WINS,

    /**
     * 最完整数据优先
     */
    MOST_COMPLETE
}

/**
 * 合并预览DTO
 */
@Data
@Builder
@NoArgsConstructor
public class MergePreviewDTO {

    /**
     * 合并后的患者预览
     */
    private PatientDTO mergedPatient;

    /**
     * 冲突列表
     */
    private List<MergeConflict> conflicts;

    /**
     * 受影响的关联记录
     */
    private List<AffectedRecord> affectedRecords;

    /**
     * 总影响记录数
     */
    private Integer totalAffectedCount;
}

/**
 * 合并冲突
 */
@Data
@Builder
@NoArgsConstructor
public class MergeConflict {

    /**
     * 冲突字段名
     */
    private String field;

    /**
     * 字段中文标签
     */
    private String fieldLabel;

    /**
     * 主记录值
     */
    private Object masterValue;

    /**
     * 被合并记录值
     */
    private Object mergedValue;

    /**
     * 解决方案
     */
    private String resolution; // master, merged, manual
}

/**
 * 受影响的关联记录
 */
@Data
@Builder
@NoArgsConstructor
public class AffectedRecord {

    private String recordType; // visit, follow_up, health_record, etc.
    private String recordTypeName;
    private Long recordId;
    private String recordSummary;
    private java.time.LocalDateTime recordDate;
}

/**
 * 合并历史DTO
 */
@Data
@Builder
@NoArgsConstructor
public class MergeHistoryDTO {

    private Long id;
    private Long masterPatientId;
    private String masterPatientName;
    private List<Long> mergedPatientIds;
    private List<String> mergedPatientNames;
    private String mergeReason;
    private MergeStrategy strategy;
    private String mergedBy;
    private java.time.LocalDateTime mergedAt;
    private Boolean canRollback;
    private java.time.LocalDateTime rollbackDeadline;
}

/**
 * 合并回滚请求
 */
@Data
@Builder
@NoArgsConstructor
public class MergeRollbackRequest {


    @jakarta.validation.constraints.NotNull
    private Long logId;

    private String rollbackReason;
}
