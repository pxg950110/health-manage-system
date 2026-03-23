package com.health.usercenter.management.service.patientimport.impl;

import com.alibaba.excel.EasyExcel;
import com.health.usercenter.management.dto.patientimport.*;
import com.health.usercenter.management.entity.Patient;
import com.health.usercenter.management.repository.PatientRepository;
import com.health.usercenter.management.service.PatientService;
import com.health.usercenter.management.service.patientimport.PatientImportService;
import com.opencsv.CSVReader;
import com.opencsv.bean.CsvBindByName;
import com.opencsv.exceptions.CsvValidationException;
import com.opencsv.exceptions.CsvValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 患者批量导入服务实现
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class PatientImportServiceImpl implements PatientImportService {

    private final PatientService patientService;
    private final PatientRepository patientRepository;

    // 存储导入进度的缓存（生产环境应使用Redis）
    private final Map<String, PatientImportProgressDTO> progressMap = new ConcurrentHashMap<>();

    @Override
    public String importAsync(MultipartFile file, PatientImportRequest request) {
        String taskId = generateTaskId();

        // 初始化进度
        PatientImportProgressDTO progress = PatientImportProgressDTO.builder()
                .taskId(taskId)
                .status("pending")
                .total(0)
                .processed(0)
                .success(0)
                .failed(0)
                .percentage(0)
                .startTime(LocalDateTime.now())
                .errors(new ArrayList<>())
                .build();
        progressMap.put(taskId, progress);

        // 异步处理导入
        processImportAsync(taskId, file, request);

        return taskId;
    }

    @Async
    protected void processImportAsync(String taskId, MultipartFile file, PatientImportRequest request) {
        PatientImportProgressDTO progress = progressMap.get(taskId);
        try {
            progress.setStatus("processing");

            // 解析文件
            List<PatientExcelRow> rows = parseFile(file, request.getFileType());
            progress.setTotal(rows.size());

            // 处理每一行
            for (int i = 0; i < rows.size(); i++) {
                PatientExcelRow row = rows.get(i);
                try {
                    processRow(row, request, i + 1);
                    progress.setSuccess(progress.getSuccess() + 1);
                } catch (Exception e) {
                    progress.setFailed(progress.getFailed() + 1);
                    if (!request.getSkipErrors()) {
                        progress.getErrors().add(PatientImportError.builder()
                                .rowNum(i + 1)
                                .fieldName("数据处理错误")
                                .errorMessage(e.getMessage())
                                .build());
                    }
                    log.error("导入第{}行数据失败: {}", i + 1, e.getMessage());
                }
                progress.setProcessed(i + 1);
                progress.calculatePercentage();
            }

            progress.setStatus("completed");
            progress.setEndTime(LocalDateTime.now());

        } catch (Exception e) {
            progress.setStatus("failed");
            progress.setEndTime(LocalDateTime.now());
            progress.getErrors().add(PatientImportError.builder()
                    .rowNum(0)
                    .fieldName("文件处理错误")
                    .errorMessage(e.getMessage())
                    .build());
            log.error("导入文件处理失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 解析上传文件
     */
    private List<PatientExcelRow> parseFile(MultipartFile file, String fileType) throws IOException {
        String filename = file.getOriginalFilename();
        if (filename == null) {
            throw new IllegalArgumentException("文件名不能为空");
        }

        try {
            if (fileType.equalsIgnoreCase("csv") || filename.toLowerCase().endsWith(".csv")) {
                return parseCsvFile(file);
            } else {
                return parseExcelFile(file);
            }
        } catch (CsvValidationException e) {
                throw new IOException("CSV文件解析失败: " + e.getMessage(), e);
            }
        }

    /**
     * 解析Excel文件
     */
    @SuppressWarnings("unchecked")
    private List<PatientExcelRow> parseExcelFile(MultipartFile file) throws IOException {
        List<Object> objects = EasyExcel.read(file.getInputStream())
                .head(PatientExcelRow.class)
                .sheet()
                .doReadSync();
        List<PatientExcelRow> rows = new ArrayList<>();
        for (Object obj : objects) {
            if (obj instanceof PatientExcelRow) {
                rows.add((PatientExcelRow) obj);
            }
        }
        return rows;
    }

    /**
     * 解析CSV文件
     */
    private List<PatientExcelRow> parseCsvFile(MultipartFile file) throws IOException, CsvValidationException {
        List<PatientExcelRow> rows = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()));
             CSVReader csvReader = new CSVReader(reader)) {
            String[] headers = csvReader.readNext();
            if (headers == null) {
                return rows;
            }

            // 创建标题到索引的映射
            Map<String, Integer> headerMap = new HashMap<>();
            for (int i = 0; i < headers.length; i++) {
                headerMap.put(headers[i].trim(), i);
            }

            String[] line;
            while ((line = csvReader.readNext()) != null) {
                PatientExcelRow row = new PatientExcelRow();
                row.setPatientNo(getCsvValue(line, headerMap, "患者编号"));
                row.setName(getCsvValue(line, headerMap, "姓名"));
                row.setGender(getCsvValue(line, headerMap, "性别"));
                row.setBirthDate(getCsvValue(line, headerMap, "出生日期"));
                row.setPhone(getCsvValue(line, headerMap, "手机号"));
                row.setIdCard(getCsvValue(line, headerMap, "身份证号"));
                row.setBloodType(getCsvValue(line, headerMap, "血型"));
                row.setAddress(getCsvValue(line, headerMap, "地址"));
                row.setEmergencyContact(getCsvValue(line, headerMap, "紧急联系人"));
                row.setEmergencyPhone(getCsvValue(line, headerMap, "紧急联系电话"));
                row.setRiskLevel(getCsvValue(line, headerMap, "风险等级"));
                row.setTags(getCsvValue(line, headerMap, "标签"));
                rows.add(row);
            }
        }
        return rows;
    }

    private String getCsvValue(String[] line, Map<String, Integer> headerMap, String headerName) {
        Integer index = headerMap.get(headerName);
        if (index != null && index < line.length) {
            return line[index];
        }
        return null;
    }

    /**
     * 处理单行数据
     */
    private void processRow(PatientExcelRow row, PatientImportRequest request, int rowNum) {
        // 验证必填字段
        if (row.getName() == null || row.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("姓名不能为空");
        }

        // 检查是否存在重复患者
        Patient existingPatient = findExistingPatient(row, request.getMatchField());

        if (existingPatient != null) {
            if (request.getUpdateExisting()) {
                // 更新现有患者
                updateExistingPatient(existingPatient, row);
            } else {
                throw new IllegalArgumentException("患者已存在: " + getMatchFieldValue(existingPatient, request.getMatchField()));
            }
        } else {
            // 创建新患者
            createNewPatient(row);
        }
    }

    /**
     * 查找已存在的患者
     */
    private Patient findExistingPatient(PatientExcelRow row, String matchField) {
        if (matchField == null) {
            return null;
        }

        switch (matchField) {
            case "idCard":
                if (row.getIdCard() != null && !row.getIdCard().isEmpty()) {
                    return patientRepository.findByIdCard(row.getIdCard()).orElse(null);
                }
                break;
            case "phone":
                if (row.getPhone() != null && !row.getPhone().isEmpty()) {
                    return patientRepository.findByPhone(row.getPhone()).orElse(null);
                }
                break;
            case "patientNo":
                if (row.getPatientNo() != null && !row.getPatientNo().isEmpty()) {
                    return patientRepository.findByPatientNo(row.getPatientNo()).orElse(null);
                }
                break;
        }
        return null;
    }

    private String getMatchFieldValue(Patient patient, String matchField) {
        switch (matchField) {
            case "idCard": return patient.getIdCard();
            case "phone": return patient.getPhone();
            case "patientNo": return patient.getPatientNo();
            default: return "";
        }
    }

    /**
     * 更新已存在的患者
     */
    private void updateExistingPatient(Patient patient, PatientExcelRow row) {
        if (row.getPhone() != null) patient.setPhone(row.getPhone());
        if (row.getAddress() != null) patient.setAddress(row.getAddress());
        if (row.getEmergencyContact() != null) patient.setEmergencyContact(row.getEmergencyContact());
        if (row.getEmergencyPhone() != null) patient.setEmergencyPhone(row.getEmergencyPhone());
        if (row.getRiskLevel() != null) {
            try {
                patient.setRiskLevel(row.mapRiskLevel());
            } catch (IllegalArgumentException e) {
                log.warn("无效的风险等级: {}", row.getRiskLevel());
            }
        }
        patientRepository.save(patient);
    }

    /**
     * 创建新患者
     */
    private void createNewPatient(PatientExcelRow row) {
        Patient patient = row.toEntity(new Patient());
        patient.setPatientNo(patientService.generatePatientNo());
        patient.setStatus("active");
        patientRepository.save(patient);
    }

    @Override
    public PatientImportProgressDTO getImportProgress(String taskId) {
        return progressMap.get(taskId);
    }

    @Override
    public String getImportTemplateUrl() {
        return "/templates/patient_import_template.xlsx";
    }

    @Override
    public PatientImportProgressDTO validateOnly(MultipartFile file, PatientImportRequest request) {
        String validateTaskId = UUID.randomUUID().toString();
        PatientImportProgressDTO progress = PatientImportProgressDTO.builder()
                .taskId(validateTaskId)
                .status("validating")
                .total(0)
                .processed(0)
                .success(0)
                .failed(0)
                .percentage(0)
                .startTime(LocalDateTime.now())
                .errors(new ArrayList<>())
                .build();

        try {
            List<PatientExcelRow> rows = parseFile(file, request.getFileType());
            progress.setTotal(rows.size());

            for (int i = 0; i < rows.size(); i++) {
                PatientExcelRow row = rows.get(i);
                List<String> errors = validateRow(row, request);
                if (errors.isEmpty()) {
                    progress.setSuccess(progress.getSuccess() + 1);
                } else {
                    progress.setFailed(progress.getFailed() + 1);
                    for (String error : errors) {
                        progress.getErrors().add(PatientImportError.builder()
                                .rowNum(i + 1)
                                .fieldName("验证失败")
                                .errorMessage(error)
                                .build());
                    }
                }
                progress.setProcessed(i + 1);
            }

            progress.setStatus("completed");
            progress.setPercentage(100);
            progress.setEndTime(LocalDateTime.now());

        } catch (Exception e) {
            progress.setStatus("failed");
            progress.setEndTime(LocalDateTime.now());
            progress.getErrors().add(PatientImportError.builder()
                                .rowNum(0)
                                .fieldName("文件验证错误")
                                .errorMessage(e.getMessage())
                                .build());
        }

        return progress;
    }

    /**
     * 验证单行数据
     */
    private List<String> validateRow(PatientExcelRow row, PatientImportRequest request) {
        List<String> errors = new ArrayList<>();

        if (row.getName() == null || row.getName().trim().isEmpty()) {
            errors.add("姓名不能为空");
        }

        if (row.getPhone() != null && !row.getPhone().isEmpty()) {
            if (!row.getPhone().matches("^1[3-9]\\d{9}$")) {
                errors.add("手机号格式不正确");
            }
        }

        if (row.getIdCard() != null && !row.getIdCard().isEmpty()) {
            if (!row.getIdCard().matches("^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])\\d{4}[0-9]{4}$")) {
                errors.add("身份证号格式不正确");
            }
        }

        if (row.getBirthDate() != null && !row.getBirthDate().isEmpty()) {
            try {
                LocalDate.parse(row.getBirthDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            } catch (DateTimeParseException e) {
                errors.add("出生日期格式不正确，应为yyyy-MM-dd");
            }
        }

        // 检查重复
        Patient existing = findExistingPatient(row, request.getMatchField());
        if (existing != null && !request.getUpdateExisting()) {
            errors.add("患者已存在: " + getMatchFieldValue(existing, request.getMatchField()));
        }

        return errors;
    }

    @Override
    public List<PatientImportProgressDTO> getImportHistory(org.springframework.data.domain.Pageable page) {
        // TODO: 从数据库读取历史记录
        return new ArrayList<>();
    }

    private String generateTaskId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
