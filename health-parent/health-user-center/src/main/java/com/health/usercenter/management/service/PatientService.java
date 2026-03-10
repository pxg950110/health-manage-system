package com.health.usercenter.management.service;

import com.health.usercenter.management.dto.AISearchRequest;
import com.health.usercenter.management.dto.AISearchResult;
import com.health.usercenter.management.dto.ChatMessage;
import com.health.usercenter.management.dto.ChatSession;
import com.health.usercenter.management.dto.CreatePatientRequest;
import com.health.usercenter.management.dto.PatientDTO;
import com.health.usercenter.management.dto.PatientImportDTO;
import com.health.usercenter.management.entity.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface PatientService {
    
    PatientDTO createPatient(CreatePatientRequest request);
    
    PatientDTO updatePatient(Long id, CreatePatientRequest request);
    
    PatientDTO getPatientById(Long id);
    
    PatientDTO getPatientByPatientNo(String patientNo);
    
    Page<PatientDTO> searchPatients(String name, String patientNo, String phone, String gender,
                                     String status, String riskLevel, Pageable pageable);
    
    Page<PatientDTO> getPatientsByStatus(String status, Pageable pageable);
    
    Page<PatientDTO> getPatientsByRiskLevel(String riskLevel, Pageable pageable);
    
    Page<PatientDTO> getPatientsByDepartment(Long departmentId, Pageable pageable);
    
    void updatePatientStatus(Long id, String status);
    
    void updatePatientRiskLevel(Long id, String riskLevel);
    
    void assignDoctor(Long patientId, Long doctorId);
    
    void assignNurse(Long patientId, Long nurseId);
    
    void addTags(Long patientId, List<Long> tagIds);
    
    void removeTags(Long patientId, List<Long> tagIds);
    
    void deletePatient(Long id);
    
    Map<String, Long> getPatientStatistics();
    
    String generatePatientNo();

    /**
     * 从Excel文件导入患者
     */
    PatientImportDTO importFromExcel(MultipartFile file);

    /**
     * 从解析的患者数据批量导入
     */
    PatientImportDTO importFromParsedData(List<CreatePatientRequest> patients);

    /**
     * AI语义搜索患者
     */
    AISearchResult aiSearchPatients(AISearchRequest request);

    /**
     * 创建对话会话
     */
    ChatSession createChatSession();

    /**
     * 处理对话消息
     */
    ChatSession processChatMessage(String sessionId, String userMessage);

    /**
     * 确认搜索条件并执行搜索
     */
    ChatSession confirmAndSearch(String sessionId);

    /**
     * 重置对话会话
     */
    ChatSession resetChatSession(String sessionId);
}

