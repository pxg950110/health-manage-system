package com.health.usercenter.management.service;

import com.health.usercenter.management.dto.CreateEmpiRequest;
import com.health.usercenter.management.dto.EmpiMasterDTO;
import com.health.usercenter.management.dto.MatchEmpiRequest;
import com.health.usercenter.management.dto.MergeEmpiRequest;
import com.health.usercenter.management.entity.EmpiMaster;

import java.util.List;
import java.util.Optional;

public interface EmpiService {
    
    EmpiMasterDTO createEmpi(CreateEmpiRequest request);
    
    Optional<EmpiMasterDTO> findByEmpiId(String empiId);
    
    Optional<EmpiMasterDTO> findByIdCard(String idCard);
    
    Optional<EmpiMasterDTO> findByPhone(String phone);
    
    EmpiMasterDTO matchOrCreate(MatchEmpiRequest request);
    
    List<EmpiMasterDTO> findPotentialMatches(MatchEmpiRequest request);
    
    void mergeEmpiRecords(MergeEmpiRequest request);
    
    void rollbackMerge(Long mergeLogId);
    
    List<EmpiMasterDTO> searchEmpi(String keyword, int page, int size);
    
    EmpiMasterDTO getEmpiDetail(Long empiId);
}

