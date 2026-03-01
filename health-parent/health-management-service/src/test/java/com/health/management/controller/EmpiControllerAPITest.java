package com.health.management.controller;

import com.health.management.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.management.dto.*;
import com.health.management.service.EmpiService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmpiController.class)
@ContextConfiguration(classes = TestConfig.class)
@TestPropertySource(properties = {
    "spring.cloud.nacos.config.import-check.enabled=false",
    "spring.cloud.nacos.discovery.enabled=false",
    "spring.cloud.nacos.config.enabled=false"
})
@DisplayName("EMPI控制器测试")
class EmpiControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EmpiService empiService;

    private EmpiMasterDTO mockEmpi;
    private CreateEmpiRequest createRequest;

    @BeforeEach
    void setUp() {
        mockEmpi = new EmpiMasterDTO();
        mockEmpi.setEmpiId("EMPI001");
        mockEmpi.setName("张三");
        mockEmpi.setIdCard("110101199001011234");

        createRequest = new CreateEmpiRequest();
        createRequest.setName("张三");
        createRequest.setIdCard("110101199001011234");
    }

    @Test
    @DisplayName("创建EMPI - 成功")
    void testCreateEmpi_Success() throws Exception {
        when(empiService.createEmpi(any(CreateEmpiRequest.class))).thenReturn(mockEmpi);

        mockMvc.perform(post("/api/empi")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.empiId").value("EMPI001"))
                .andExpect(jsonPath("$.name").value("张三"));

        verify(empiService).createEmpi(any(CreateEmpiRequest.class));
    }

    @Test
    @DisplayName("根据EMPI ID获取 - 成功")
    void testGetByEmpiId_Success() throws Exception {
        when(empiService.findByEmpiId("EMPI001")).thenReturn(Optional.of(mockEmpi));

        mockMvc.perform(get("/api/empi/EMPI001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.empiId").value("EMPI001"));

        verify(empiService).findByEmpiId("EMPI001");
    }

    @Test
    @DisplayName("根据EMPI ID获取 - 不存在")
    void testGetByEmpiId_NotFound() throws Exception {
        when(empiService.findByEmpiId("EMPI999")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/empi/EMPI999"))
                .andExpect(status().isNotFound());

        verify(empiService).findByEmpiId("EMPI999");
    }

    @Test
    @DisplayName("根据身份证号获取 - 成功")
    void testGetByIdCard_Success() throws Exception {
        when(empiService.findByIdCard("110101199001011234")).thenReturn(Optional.of(mockEmpi));

        mockMvc.perform(get("/api/empi/by-idcard")
                        .param("idCard", "110101199001011234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCard").value("110101199001011234"));

        verify(empiService).findByIdCard("110101199001011234");
    }

    @Test
    @DisplayName("根据身份证号获取 - 不存在")
    void testGetByIdCard_NotFound() throws Exception {
        when(empiService.findByIdCard("999999999999999999")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/empi/by-idcard")
                        .param("idCard", "999999999999999999"))
                .andExpect(status().isNotFound());

        verify(empiService).findByIdCard("999999999999999999");
    }

    @Test
    @DisplayName("根据手机号获取 - 成功")
    void testGetByPhone_Success() throws Exception {
        when(empiService.findByPhone("13800138000")).thenReturn(Optional.of(mockEmpi));

        mockMvc.perform(get("/api/empi/by-phone")
                        .param("phone", "13800138000"))
                .andExpect(status().isOk());

        verify(empiService).findByPhone("13800138000");
    }

    @Test
    @DisplayName("匹配或创建EMPI - 成功")
    void testMatchOrCreate_Success() throws Exception {
        MatchEmpiRequest request = new MatchEmpiRequest();
        request.setName("张三");
        request.setIdCard("110101199001011234");

        when(empiService.matchOrCreate(any(MatchEmpiRequest.class))).thenReturn(mockEmpi);

        mockMvc.perform(post("/api/empi/match")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.empiId").value("EMPI001"));

        verify(empiService).matchOrCreate(any(MatchEmpiRequest.class));
    }

    @Test
    @DisplayName("查找潜在匹配 - 成功")
    void testFindPotentialMatches_Success() throws Exception {
        MatchEmpiRequest request = new MatchEmpiRequest();
        request.setName("张三");

        List<EmpiMasterDTO> matches = List.of(mockEmpi);
        when(empiService.findPotentialMatches(any(MatchEmpiRequest.class))).thenReturn(matches);

        mockMvc.perform(post("/api/empi/find-matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].empiId").value("EMPI001"));

        verify(empiService).findPotentialMatches(any(MatchEmpiRequest.class));
    }

    @Test
    @DisplayName("合并EMPI记录 - 成功")
    void testMergeEmpiRecords_Success() throws Exception {
        MergeEmpiRequest request = new MergeEmpiRequest();
        request.setTargetEmpiId("EMPI001");
        request.setSourceEmpiIds(List.of("EMPI002", "EMPI003"));

        mockMvc.perform(post("/api/empi/merge")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))))
                .andExpect(status().isOk());

        verify(empiService).mergeEmpiRecords(any(MergeEmpiRequest.class));
    }

    @Test
    @DisplayName("回滚合并 - 成功")
    void testRollbackMerge_Success() throws Exception {
        mockMvc.perform(post("/api/empi/rollback/1"))
                .andExpect(status().isOk());

        verify(empiService).rollbackMerge(1L);
    }

    @Test
    @DisplayName("搜索EMPI - 成功")
    void testSearchEmpi_Success() throws Exception {
        List<EmpiMasterDTO> results = List.of(mockEmpi);
        when(empiService.searchEmpi("张三", 0, 20)).thenReturn(results);

        mockMvc.perform(get("/api/empi/search")
                        .param("keyword", "张三")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].name").value("张三"));

        verify(empiService).searchEmpi("张三", 0, 20);
    }

    @Test
    @DisplayName("获取EMPI详情 - 成功")
    void testGetEmpiDetail_Success() throws Exception {
        when(empiService.getEmpiDetail(1L)).thenReturn(mockEmpi);

        mockMvc.perform(get("/api/empi/detail/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.empiId").value("EMPI001"));

        verify(empiService).getEmpiDetail(1L);
    }
}
