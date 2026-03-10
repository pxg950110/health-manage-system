package com.health.usercenter.management.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "对话消息")
public class ChatMessage {

    @Schema(description = "消息角色", example = "user", allowableValues = {"user", "assistant", "system"})
    private String role;

    @Schema(description = "消息内容")
    private String content;

    @Schema(description = "时间戳")
    private Long timestamp;

    @Schema(description = "提取的搜索条件（assistant消息）")
    private ExtractedConditions conditions;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "提取的搜索条件")
    public static class ExtractedConditions {
        @Schema(description = "患者姓名")
        private String name;

        @Schema(description = "患者编号")
        private String patientNo;

        @Schema(description = "手机号")
        private String phone;

        @Schema(description = "性别")
        private String gender;

        @Schema(description = "最小年龄")
        private Integer ageMin;

        @Schema(description = "最大年龄")
        private Integer ageMax;

        @Schema(description = "状态")
        private String status;

        @Schema(description = "风险等级")
        private String riskLevel;

        @Schema(description = "城市")
        private String city;

        @Schema(description = "血型")
        private String bloodType;

        @Schema(description = "疾病关键词")
        private String diseaseKeyword;

        @Schema(description = "条件描述")
        private List<String> descriptions;

        @Schema(description = "是否确认")
        private Boolean confirmed;
    }
}

