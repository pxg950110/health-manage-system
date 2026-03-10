package com.health.usercenter.management.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "患者匹配结果")
public class PatientMatchDTO {

    @Schema(description = "患者ID")
    private Long id;

    @Schema(description = "患者编号")
    private String patientNo;

    @Schema(description = "患者姓名")
    private String name;

    @Schema(description = "性别")
    private String gender;

    @Schema(description = "年龄")
    private Integer age;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "风险等级")
    private String riskLevel;

    @Schema(description = "匹配分数")
    private Double score;

    @Schema(description = "匹配原因")
    private String reason;

    @Schema(description = "高亮字段")
    private List<HighlightField> highlights;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "高亮字段")
    public static class HighlightField {
        @Schema(description = "字段名称")
        private String field;

        @Schema(description = "字段标签")
        private String label;

        @Schema(description = "高亮内容")
        private String content;

        @Schema(description = "匹配的文本")
        private String matchedText;
    }
}

