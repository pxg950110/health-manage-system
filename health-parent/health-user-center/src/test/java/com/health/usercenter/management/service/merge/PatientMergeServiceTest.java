package com.health.usercenter.management.service.merge;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.usercenter.management.dto.merge.*;
import com.health.usercenter.management.entity.Patient;
import com.health.usercenter.management.entity.PatientMergeLog;
import com.health.usercenter.management.repository.*;
import com.health.usercenter.management.service.merge.impl.PatientMergeServiceImpl;
import org.junit.jupiter.api.*;
import org.mockito.*;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 患者合并服务测试类
 */
@DisplayName("患者合并服务测试")
class PatientMergeServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private PatientMergeLogRepository mergeLogRepository;

    @Mock
    private VisitRepository visitRepository;

    @Mock
    private FollowUpRecordRepository followUpRecordRepository;

    @Mock
    private HealthExamRepository healthExamRepository;

    @Mock
    private ChronicDiseaseRecordRepository chronicDiseaseRecordRepository;

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private PatientMergeServiceImpl mergeService;

    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
    }

    // ========== 检测重复患者测试 ==========

    @Test
    @DisplayName("检测重复患者 - 基于身份证号精确匹配")
    void testDetectDuplicates_ByldCard() {
        // 准备测试数据
        Patient p1 = createPatient(1L, "P001", "张三", "110101199001011234", "13800138001");
        Patient p2 = createPatient(2L, "P002", "张三", "110101199001011234", "13900139001"); // 同一身份证

        when(patientRepository.findByStatus(anyString())).thenReturn(Arrays.asList(p1, p2));

        DuplicateCheckRequest request = DuplicateCheckRequest.builder()
                .threshold(0.5)
                .matchFields(Arrays.asList("idCard", "phone", "name"))
                .build();

        // 执行测试
        List<DuplicateGroupDTO> result = mergeService.detectDuplicates(request);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        DuplicateGroupDTO group = result.get(0);
        assertEquals(2, group.getPatients().size());
        assertTrue(group.getMatchScore() >= 0.5);
    }

    @Test
    @DisplayName("检测重复患者 - 无重复")
    void testDetectDuplicates_NoDuplicates() {
        Patient p1 = createPatient(1L, "P001", "张三", "110101199001011234", "13800138001");
        Patient p2 = createPatient(2L, "P002", "李四", "110101199002022345", "13900139001");

        when(patientRepository.findByStatus(anyString())).thenReturn(Arrays.asList(p1, p2));

        DuplicateCheckRequest request = DuplicateCheckRequest.builder()
                .threshold(0.8)
                .matchFields(Arrays.asList("idCard", "phone", "name"))
                .build();

        List<DuplicateGroupDTO> result = mergeService.detectDuplicates(request);

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("检测重复患者 - 指定患者ID列表")
    void testDetectDuplicates_WithSpecificPatientIds() {
        Patient p1 = createPatient(1L, "P001", "张三", "110101199001011234", "13800138001");
        Patient p2 = createPatient(2L, "P002", "张三", "110101199001011234", "13900139001");

        when(patientRepository.findAllById(anyList())).thenReturn(Arrays.asList(p1, p2));

        DuplicateCheckRequest request = DuplicateCheckRequest.builder()
                .patientIds(Arrays.asList(1L, 2L))
                .threshold(0.5)
                .matchFields(Arrays.asList("idCard"))
                .build();

        List<DuplicateGroupDTO> result = mergeService.detectDuplicates(request);

        assertEquals(1, result.size());
        verify(patientRepository, never()).findByStatus(anyString());
        verify(patientRepository, times(1)).findAllById(anyList());
    }

    // ========== 获取指定患者重复候选测试 ==========

    @Test
    @DisplayName("获取指定患者的重复候选 - 存在重复")
    void testGetDuplicatesForPatient_WithDuplicates() {
        Patient p1 = createPatient(1L, "P001", "张三", "110101199001011234", "13800138001");
        Patient p2 = createPatient(2L, "P002", "张三", "110101199001011234", "13900139001");

        when(patientRepository.findById(1L)).thenReturn(Optional.of(p1));
        when(patientRepository.findByIdCard("110101199001011234")).thenReturn(Optional.of(p2));
        when(patientRepository.findByPhone(anyString())).thenReturn(Optional.empty());

        DuplicateGroupDTO result = mergeService.getDuplicatesForPatient(1L);

        assertNotNull(result);
        assertEquals(2, result.getPatients().size());
    }

    @Test
    @DisplayName("获取指定患者的重复候选 - 无重复")
    void testGetDuplicatesForPatient_NoDuplicates() {
        Patient p1 = createPatient(1L, "P001", "张三", "110101199001011234", "13800138001");

        when(patientRepository.findById(1L)).thenReturn(Optional.of(p1));
        when(patientRepository.findByIdCard(anyString())).thenReturn(Optional.empty());
        when(patientRepository.findByPhone(anyString())).thenReturn(Optional.empty());

        DuplicateGroupDTO result = mergeService.getDuplicatesForPatient(1L);

        assertNull(result);
    }

    @Test
    @DisplayName("获取指定患者的重复候选 - 患者不存在")
    void testGetDuplicatesForPatient_PatientNotFound() {
        when(patientRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            mergeService.getDuplicatesForPatient(999L);
        });
    }

    // ========== 预览合并测试 ==========

    @Test
    @DisplayName("预览合并 - 成功")
    void testPreviewMerge_Success() {
        Patient master = createPatient(1L, "P001", "张三", "110101199001011234", "13800138001");
        master.setAddress("北京市朝阳区");

        Patient merged = createPatient(2L, "P002", "张三", "110101199001011234", "13900139001");
        merged.setAddress("北京市海淀区");

        when(patientRepository.findById(1L)).thenReturn(Optional.of(master));
        when(patientRepository.findAllById(Arrays.asList(2L))).thenReturn(Arrays.asList(merged));
        when(visitRepository.findByPatientIdOrderByVisitDateDesc(anyLong())).thenReturn(Collections.emptyList());
        when(followUpRecordRepository.findByPatientIdOrderByFollowUpDateDesc(anyLong())).thenReturn(Collections.emptyList());
        when(healthExamRepository.findByPatientIdOrderByExamDateDesc(anyLong())).thenReturn(Collections.emptyList());
        when(chronicDiseaseRecordRepository.findByPatientId(anyLong())).thenReturn(Collections.emptyList());

        MergePreviewDTO result = mergeService.previewMerge(1L, Arrays.asList(2L));

        assertNotNull(result);
        assertNotNull(result.getMergedPatient());
        assertNotNull(result.getConflicts());
        // 地址冲突应该被检测到
        assertTrue(result.getConflicts().stream()
                .anyMatch(c -> "address".equals(c.getField())));
    }

    @Test
    @DisplayName("预览合并 - 主患者不存在")
    void testPreviewMerge_MasterNotFound() {
        when(patientRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            mergeService.previewMerge(999L, Arrays.asList(2L));
        });
    }

    // ========== 执行合并测试 ==========

    @Test
    @DisplayName("执行合并 - 成功")
    void testExecuteMerge_Success() {
        Patient master = createPatient(1L, "P001", "张三", "110101199001011234", "13800138001");
        Patient merged = createPatient(2L, "P002", "张三", "110101199001011234", "13900139001");

        PatientMergeLog savedLog = PatientMergeLog.builder()
                .id(100L)
                .masterPatientId(1L)
                .mergedPatientIdsJson("[2]")
                .mergeStrategy("MASTER_WINS")
                .mergedAt(LocalDateTime.now())
                .build();

        when(patientRepository.findById(1L)).thenReturn(Optional.of(master));
        when(patientRepository.findAllById(Arrays.asList(2L))).thenReturn(Arrays.asList(merged));
        when(patientRepository.save(any(Patient.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(mergeLogRepository.save(any(PatientMergeLog.class))).thenReturn(savedLog);
        when(visitRepository.findByPatientIdOrderByVisitDateDesc(anyLong())).thenReturn(Collections.emptyList());
        when(followUpRecordRepository.findByPatientIdOrderByFollowUpDateDesc(anyLong())).thenReturn(Collections.emptyList());
        when(healthExamRepository.findByPatientIdOrderByExamDateDesc(anyLong())).thenReturn(Collections.emptyList());
        when(chronicDiseaseRecordRepository.findByPatientId(anyLong())).thenReturn(Collections.emptyList());

        MergeRequest request = MergeRequest.builder()
                .masterPatientId(1L)
                .mergedPatientIds(Arrays.asList(2L))
                .mergeReason("测试合并")
                .strategy(MergeStrategy.MASTER_WINS)
                .build();

        Long logId = mergeService.executeMerge(request);

        assertNotNull(logId);
        assertEquals(100L, logId);
        verify(patientRepository, atLeast(2)).save(any(Patient.class));
        verify(mergeLogRepository, times(1)).save(any(PatientMergeLog.class));
    }

    @Test
    @DisplayName("执行合并 - 使用最新数据优先策略")
    void testExecuteMerge_NewestWinsStrategy() {
        Patient master = createPatient(1L, "P001", "张三", "110101199001011234", "13800138001");
        master.setUpdatedAt(LocalDateTime.now().minusDays(1));

        Patient merged = createPatient(2L, "P002", "张三", "110101199001011234", "13900139001");
        merged.setAddress("新地址");
        merged.setUpdatedAt(LocalDateTime.now());

        PatientMergeLog savedLog = PatientMergeLog.builder()
                .id(100L)
                .masterPatientId(1L)
                .mergedPatientIdsJson("[2]")
                .mergeStrategy("NEWEST_WINS")
                .mergedAt(LocalDateTime.now())
                .build();

        when(patientRepository.findById(1L)).thenReturn(Optional.of(master));
        when(patientRepository.findAllById(Arrays.asList(2L))).thenReturn(Arrays.asList(merged));
        when(patientRepository.save(any(Patient.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(mergeLogRepository.save(any(PatientMergeLog.class))).thenReturn(savedLog);
        when(visitRepository.findByPatientIdOrderByVisitDateDesc(anyLong())).thenReturn(Collections.emptyList());
        when(followUpRecordRepository.findByPatientIdOrderByFollowUpDateDesc(anyLong())).thenReturn(Collections.emptyList());
        when(healthExamRepository.findByPatientIdOrderByExamDateDesc(anyLong())).thenReturn(Collections.emptyList());
        when(chronicDiseaseRecordRepository.findByPatientId(anyLong())).thenReturn(Collections.emptyList());

        MergeRequest request = MergeRequest.builder()
                .masterPatientId(1L)
                .mergedPatientIds(Arrays.asList(2L))
                .strategy(MergeStrategy.NEWEST_WINS)
                .build();

        mergeService.executeMerge(request);

        // 验证保存被调用
        verify(patientRepository, atLeast(1)).save(any(Patient.class));
    }

    // ========== 回滚合并测试 ==========

    @Test
    @DisplayName("回滚合并 - 成功")
    void testRollbackMerge_Success() {
        Patient mergedPatient = createPatient(2L, "P002", "张三", "110101199001011234", "13900139001");
        mergedPatient.setStatus(Patient.PatientStatus.MERGED.getCode());
        mergedPatient.setMasterId(1L);
        mergedPatient.setMergedAt(LocalDateTime.now());

        PatientMergeLog mergeLog = PatientMergeLog.builder()
                .id(100L)
                .masterPatientId(1L)
                .mergedPatientIdsJson("[2]")
                .mergedAt(LocalDateTime.now())
                .isRolledBack(false)
                .build();

        when(mergeLogRepository.findById(100L)).thenReturn(Optional.of(mergeLog));
        when(patientRepository.findById(2L)).thenReturn(Optional.of(mergedPatient));
        when(patientRepository.save(any(Patient.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(mergeLogRepository.save(any(PatientMergeLog.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(visitRepository.findByPatientIdOrderByVisitDateDesc(anyLong())).thenReturn(Collections.emptyList());
        when(followUpRecordRepository.findByPatientIdOrderByFollowUpDateDesc(anyLong())).thenReturn(Collections.emptyList());
        when(healthExamRepository.findByPatientIdOrderByExamDateDesc(anyLong())).thenReturn(Collections.emptyList());
        when(chronicDiseaseRecordRepository.findByPatientId(anyLong())).thenReturn(Collections.emptyList());

        MergeRollbackRequest request = MergeRollbackRequest.builder()
                .logId(100L)
                .rollbackReason("测试回滚")
                .build();

        mergeService.rollbackMerge(request);

        verify(patientRepository, times(1)).save(any(Patient.class));
        verify(mergeLogRepository, times(1)).save(any(PatientMergeLog.class));
    }

    @Test
    @DisplayName("回滚合并 - 已回滚记录")
    void testRollbackMerge_AlreadyRolledBack() {
        PatientMergeLog mergeLog = PatientMergeLog.builder()
                .id(100L)
                .isRolledBack(true)
                .build();

        when(mergeLogRepository.findById(100L)).thenReturn(Optional.of(mergeLog));

        MergeRollbackRequest request = MergeRollbackRequest.builder()
                .logId(100L)
                .build();

        assertThrows(IllegalStateException.class, () -> {
            mergeService.rollbackMerge(request);
        });
    }

    @Test
    @DisplayName("回滚合并 - 记录不存在")
    void testRollbackMerge_LogNotFound() {
        when(mergeLogRepository.findById(999L)).thenReturn(Optional.empty());

        MergeRollbackRequest request = MergeRollbackRequest.builder()
                .logId(999L)
                .build();

        assertThrows(IllegalArgumentException.class, () -> {
            mergeService.rollbackMerge(request);
        });
    }

    // ========== 获取合并历史测试 ==========

    @Test
    @DisplayName("获取合并历史 - 成功")
    void testGetMergeHistory_Success() {
        Patient master = createPatient(1L, "P001", "张三", null, null);
        Patient merged = createPatient(2L, "P002", "李四", null, null);

        PatientMergeLog log = PatientMergeLog.builder()
                .id(100L)
                .masterPatientId(1L)
                .mergedPatientIdsJson("[2]")
                .mergeReason("测试合并")
                .mergeStrategy("MASTER_WINS")
                .mergedAt(LocalDateTime.now())
                .build();

        when(mergeLogRepository.findAllByOrderByMergedAtDesc(any(Pageable.class)))
                .thenReturn(Arrays.asList(log));
        when(patientRepository.findById(1L)).thenReturn(Optional.of(master));
        when(patientRepository.findAllById(Arrays.asList(2L))).thenReturn(Arrays.asList(merged));

        List<MergeHistoryDTO> result = mergeService.getMergeHistory(Pageable.unpaged());

        assertNotNull(result);
        assertEquals(1, result.size());
        MergeHistoryDTO dto = result.get(0);
        assertEquals(100L, dto.getId());
        assertEquals("张三", dto.getMasterPatientName());
        assertEquals(Arrays.asList("李四"), dto.getMergedPatientNames());
    }

    @Test
    @DisplayName("获取指定患者的合并历史 - 成功")
    void testGetMergeHistoryForPatient_Success() {
        Patient master = createPatient(1L, "P001", "张三", null, null);
        Patient merged = createPatient(2L, "P002", "李四", null, null);

        PatientMergeLog log = PatientMergeLog.builder()
                .id(100L)
                .masterPatientId(1L)
                .mergedPatientIdsJson("[2]")
                .mergeStrategy("MASTER_WINS")
                .mergedAt(LocalDateTime.now())
                .build();

        when(mergeLogRepository.findByMasterPatientIdOrderByMergedAtDesc(1L))
                .thenReturn(Arrays.asList(log));
        when(patientRepository.findById(1L)).thenReturn(Optional.of(master));
        when(patientRepository.findAllById(Arrays.asList(2L))).thenReturn(Arrays.asList(merged));

        List<MergeHistoryDTO> result = mergeService.getMergeHistoryForPatient(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    // ========== 辅助方法 ==========

    private Patient createPatient(Long id, String patientNo, String name, String idCard, String phone) {
        Patient patient = new Patient();
        patient.setId(id);
        patient.setPatientNo(patientNo);
        patient.setName(name);
        patient.setIdCard(idCard);
        patient.setPhone(phone);
        patient.setGender("男");
        patient.setStatus(Patient.PatientStatus.ACTIVE.getCode());
        patient.setCreatedAt(LocalDateTime.now());
        patient.setUpdatedAt(LocalDateTime.now());
        return patient;
    }
}
