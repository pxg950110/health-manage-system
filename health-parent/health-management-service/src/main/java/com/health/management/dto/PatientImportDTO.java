package com.health.management.dto;

import lombok.Data;

import java.util.List;

/**
 * 患者导入结果DTO
 */
@Data
public class PatientImportDTO {
    private Integer total;           // 总数
    private Integer success;         // 成功数
    private Integer failed;          // 失败数
    private List<PatientImportError> errors;  // 错误列表
    private List<PatientDTO> importedPatients;  // 成功导入的患者列表

    @Data
    public static class PatientImportError {
        private Integer row;         // 行号
        private String name;         // 患者姓名
        private String reason;       // 失败原因

        public PatientImportError(Integer row, String name, String reason) {
            this.row = row;
            this.name = name;
            this.reason = reason;
        }
    }
}
