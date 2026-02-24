package com.health.health.service;

import com.health.health.dto.DiseaseTypeDTO;
import com.health.health.entity.DiseaseType;
import com.health.health.repository.DiseaseTypeMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Disease Type Service Unit Tests
 */
@ExtendWith(MockitoExtension.class)
public class DiseaseTypeServiceTest {

    @Mock
    private DiseaseTypeMapper diseaseTypeMapper;

    @InjectMocks
    private DiseaseTypeService diseaseTypeService;

    @Test
    @DisplayName("Get all disease types - success")
    void getAllDiseaseTypes_Success() {
        // Given
        when(diseaseTypeMapper.selectList(any())).thenReturn(new ArrayList<>());

        // When
        List<DiseaseTypeDTO> result = diseaseTypeService.getAllDiseaseTypes();

        // Then
        assertThat(result).isNotNull();
        verify(diseaseTypeMapper, times(1)).selectList(any());
    }
}
