package com.health.usercenter.management.dto.merge;

import com.health.usercenter.management.dto.PatientDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 合并预览DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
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
