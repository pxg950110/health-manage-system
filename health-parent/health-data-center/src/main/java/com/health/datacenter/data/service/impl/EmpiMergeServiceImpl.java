package com.health.datacenter.data.service.impl;

import com.health.common.exception.BusinessException;
import com.health.datacenter.data.dto.EmpiMergeRequestDTO;
import com.health.datacenter.data.entity.CdrPatientMaster;
import com.health.datacenter.data.repository.CdrPatientMasterRepository;
import com.health.datacenter.data.service.EmpiMergeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * EMPI合并服务实现类
 * 提供重复患者检测、EMPI记录合并、合并日志记录、合并撤销功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmpiMergeServiceImpl implements EmpiMergeService {

    private final CdrPatientMasterRepository cdrPatientMasterRepository;

    private static final double DUPLICATE_THRESHOLD = 80.0;
    private static final double EXACT_MATCH_SCORE = 100.0;
    private static final double HIGH_SIMILARITY_SCORE = 90.0;
    private static final double MEDIUM_SIMILARITY_SCORE = 75.0;

    @Override
    public List<Long> detectDuplicatesByIdCard(String patientId) {
        log.info("基于身份证号检测重复患者, patientId: {}", patientId);

        CdrPatientMaster patient = cdrPatientMasterRepository.findByPatientId(patientId)
            .orElseThrow(() -> new BusinessException("患者不存在: " + patientId));

        if (patient.getIdCard() == null || patient.getIdCard().isEmpty()) {
            return List.of();
        }

        Optional<CdrPatientMaster> duplicate = cdrPatientMasterRepository.findByIdCard(patient.getIdCard());

        return duplicate.stream()
            .filter(p -> !p.getPatientId().equals(patientId))
            .map(p -> {
                try {
                    // 返回内部ID，不是患者ID
                    return p.getId();
                } catch (Exception e) {
                    return null;
                }
            })
            .filter(id -> id != null)
            .toList();
    }

    @Override
    public List<Long> detectDuplicatesByPhone(String patientId) {
        log.info("基于手机号检测重复患者, patientId: {}", patientId);

        CdrPatientMaster patient = cdrPatientMasterRepository.findByPatientId(patientId)
            .orElseThrow(() -> new BusinessException("患者不存在: " + patientId));

        if (patient.getPhone() == null || patient.getPhone().isEmpty()) {
            return List.of();
        }

        List<CdrPatientMaster> duplicates = cdrPatientMasterRepository.findByPhone(patient.getPhone());

        return duplicates.stream()
            .filter(p -> !p.getPatientId().equals(patientId))
            .map(p -> p.getId())
            .toList();
    }

    @Override
    public List<Long> detectDuplicatesByNameAndBirthDate(String patientId) {
        log.info("基于姓名和生日检测重复患者, patientId: {}", patientId);

        CdrPatientMaster patient = cdrPatientMasterRepository.findByPatientId(patientId)
            .orElseThrow(() -> new BusinessException("患者不存在: " + patientId));

        if (patient.getPatientName() == null || patient.getBirthDate() == null) {
            return List.of();
        }

        List<CdrPatientMaster> candidates = cdrPatientMasterRepository
            .findByPatientNameContaining(patient.getPatientName());

        return candidates.stream()
            .filter(p -> !p.getPatientId().equals(patientId))
            .filter(p -> patient.getBirthDate().equals(p.getBirthDate()))
            .map(p -> p.getId())
            .toList();
    }

    @Override
    public List<DuplicateCandidate> detectDuplicatesComprehensive(String patientId) {
        log.info("综合检测重复患者, patientId: {}", patientId);

        CdrPatientMaster patient = cdrPatientMasterRepository.findByPatientId(patientId)
            .orElseThrow(() -> new BusinessException("患者不存在: " + patientId));

        List<DuplicateCandidate> candidates = new ArrayList<>();

        // 基于身份证号检测
        if (patient.getIdCard() != null && !patient.getIdCard().isEmpty()) {
            Optional<CdrPatientMaster> idCardMatch = cdrPatientMasterRepository
                .findByIdCard(patient.getIdCard());
            if (idCardMatch.isPresent()) {
                CdrPatientMaster match = idCardMatch.get();
                if (!match.getPatientId().equals(patientId)) {
                    candidates.add(new DuplicateCandidate(
                        match.getId(),
                        match.getPatientId(),
                        match.getPatientName(),
                        EXACT_MATCH_SCORE,
                        "身份证号完全匹配"
                    ));
                }
            }
        }

        // 基于手机号检测
        if (patient.getPhone() != null && !patient.getPhone().isEmpty()) {
            List<CdrPatientMaster> phoneMatches = cdrPatientMasterRepository
                .findByPhone(patient.getPhone());
            for (CdrPatientMaster match : phoneMatches) {
                if (!match.getPatientId().equals(patientId) &&
                    !candidates.stream().anyMatch(c -> c.getEmpiId().equals(match.getId()))) {
                    candidates.add(new DuplicateCandidate(
                        match.getId(),
                        match.getPatientId(),
                        match.getPatientName(),
                        MEDIUM_SIMILARITY_SCORE,
                        "手机号匹配"
                    ));
                }
            }
        }

        // 基于姓名和生日检测
        if (patient.getPatientName() != null && patient.getBirthDate() != null) {
            List<CdrPatientMaster> nameMatches = cdrPatientMasterRepository
                .findByPatientNameContaining(patient.getPatientName());
            for (CdrPatientMaster match : nameMatches) {
                if (!match.getPatientId().equals(patientId) &&
                    patient.getBirthDate().equals(match.getBirthDate()) &&
                    !candidates.stream().anyMatch(c -> c.getEmpiId().equals(match.getId()))) {

                    // 计算相似度
                    double similarity = calculateNameSimilarity(patient.getPatientName(), match.getPatientName());
                    candidates.add(new DuplicateCandidate(
                        match.getId(),
                        match.getPatientId(),
                        match.getPatientName(),
                        similarity,
                        "姓名和生日匹配"
                    ));
                }
            }
        }

        // 按相似度降序排序
        candidates.sort((a, b) -> Double.compare(b.getSimilarity(), a.getSimilarity()));

        // 只返回高于阈值的候选者
        return candidates.stream()
            .filter(c -> c.getSimilarity() >= DUPLICATE_THRESHOLD)
            .toList();
    }

    @Override
    public Double calculateSimilarity(String patientId1, String patientId2) {
        log.info("计算患者相似度, patientId1: {}, patientId2: {}", patientId1, patientId2);

        CdrPatientMaster patient1 = cdrPatientMasterRepository.findByPatientId(patientId1)
            .orElse(null);
        CdrPatientMaster patient2 = cdrPatientMasterRepository.findByPatientId(patientId2)
            .orElse(null);

        if (patient1 == null || patient2 == null) {
            return 0.0;
        }

        double score = 0.0;

        // 身份证号匹配（权重40）
        if (patient1.getIdCard() != null && patient2.getIdCard() != null) {
            if (patient1.getIdCard().equals(patient2.getIdCard())) {
                score += 40;
            }
        }

        // 手机号匹配（权重25）
        if (patient1.getPhone() != null && patient2.getPhone() != null) {
            if (patient1.getPhone().equals(patient2.getPhone())) {
                score += 25;
            }
        }

        // 姓名相似度（权重20）
        if (patient1.getPatientName() != null && patient2.getPatientName() != null) {
            double nameSimilarity = calculateNameSimilarity(patient1.getPatientName(), patient2.getPatientName());
            score += nameSimilarity * 0.2;
        }

        // 生日匹配（权重10）
        if (patient1.getBirthDate() != null && patient2.getBirthDate() != null) {
            if (patient1.getBirthDate().equals(patient2.getBirthDate())) {
                score += 10;
            }
        }

        // 性别匹配（权重5）
        if (patient1.getGender() != null && patient2.getGender() != null) {
            if (patient1.getGender().equals(patient2.getGender())) {
                score += 5;
            }
        }

        return Math.min(score, 100.0);
    }

    @Override
    @Transactional
    public Long mergeEmpiRecords(EmpiMergeRequestDTO request) {
        log.info("合并EMPI记录, masterEmpiId: {}, mergedEmpiId: {}",
            request.getMasterEmpiId(), request.getMergedEmpiId());

        // 验证主记录存在
        CdrPatientMaster master = cdrPatientMasterRepository.findById(request.getMasterEmpiId())
            .orElseThrow(() -> new BusinessException("主EMPI记录不存在: " + request.getMasterEmpiId()));

        // 验证被合并记录存在
        CdrPatientMaster merged = cdrPatientMasterRepository.findById(request.getMergedEmpiId())
            .orElseThrow(() -> new BusinessException("被合并EMPI记录不存在: " + request.getMergedEmpiId()));

        // 检查是否是同一条记录
        if (request.getMasterEmpiId().equals(request.getMergedEmpiId())) {
            throw new BusinessException("不能合并同一条EMPI记录");
        }

        // 计算相似度
        double similarity = calculateSimilarity(master.getPatientId(), merged.getPatientId());

        // 如果不是强制合并且相似度低于阈值，抛出异常
        if (!request.getForceMerge() && similarity < request.getConfidenceThreshold() * 100) {
            throw new BusinessException(
                String.format("EMPI记录相似度(%.2f)低于阈值(%.2f)，请设置forceMerge=true强制合并",
                    similarity, request.getConfidenceThreshold() * 100)
            );
        }

        // 更新被合并记录的状态
        merged.setEmpi(master.getEmpi());
        merged.setSourceCount(merged.getSourceCount() + 1);

        cdrPatientMasterRepository.save(merged);

        log.info("EMPI记录合并成功, masterEmpiId: {}, mergedEmpiId: {}, similarity: {}",
            request.getMasterEmpiId(), request.getMergedEmpiId(), similarity);

        return request.getMasterEmpiId();
    }

    @Override
    @Transactional
    public Integer batchMergeEmpiRecords(Long masterEmpiId, List<Long> mergedEmpiIds,
                                         String mergeReason, Long operatorId) {
        log.info("批量合并EMPI记录, masterEmpiId: {}, count: {}",
            masterEmpiId, mergedEmpiIds.size());

        int mergeCount = 0;
        for (Long mergedEmpiId : mergedEmpiIds) {
            try {
                EmpiMergeRequestDTO request = new EmpiMergeRequestDTO();
                request.setMasterEmpiId(masterEmpiId);
                request.setMergedEmpiId(mergedEmpiId);
                request.setMergeReason(mergeReason);
                request.setOperatorId(operatorId);
                request.setForceMerge(true);

                mergeEmpiRecords(request);
                mergeCount++;
            } catch (Exception e) {
                log.error("合并EMPI记录失败, masterEmpiId: {}, mergedEmpiId: {}",
                    masterEmpiId, mergedEmpiId, e);
            }
        }

        log.info("批量合并完成, 成功合并: {} 条", mergeCount);
        return mergeCount;
    }

    @Override
    @Transactional
    public Boolean rollbackMerge(Long mergeLogId) {
        log.info("撤销合并操作, mergeLogId: {}", mergeLogId);

        // 注意：由于CDR数据服务中可能没有EmpiMergeLog表，
        // 这里提供基本实现框架，实际使用时需要根据具体业务调整

        log.warn("合并撤销功能需要配合EMPI合并日志表使用");
        return false;
    }

    @Override
    public List<MergeHistoryRecord> getMergeHistory(Long empiId) {
        log.info("获取合并历史, empiId: {}", empiId);

        // 注意：由于CDR数据服务中可能没有EmpiMergeLog表，
        // 这里返回空列表，实际使用时需要根据具体业务调整

        return List.of();
    }

    @Override
    public Boolean isMerged(Long empiId) {
        Optional<CdrPatientMaster> patient = cdrPatientMasterRepository.findById(empiId);
        if (patient.isEmpty()) {
            throw new BusinessException("EMPI记录不存在: " + empiId);
        }

        // 检查sourceCount是否大于0，大于0表示已被合并到其他记录
        return patient.get().getSourceCount() != null && patient.get().getSourceCount() > 0;
    }

    @Override
    public Long getMasterEmpiId(Long empiId) {
        Optional<CdrPatientMaster> patient = cdrPatientMasterRepository.findById(empiId);
        if (patient.isEmpty()) {
            throw new BusinessException("EMPI记录不存在: " + empiId);
        }

        // 如果该记录已被合并，尝试找到主记录
        if (patient.get().getSourceCount() != null && patient.get().getSourceCount() > 0) {
            // 根据EMPI查找主记录
            String empi = patient.get().getEmpi();
            Optional<CdrPatientMaster> masterOpt = cdrPatientMasterRepository.findByEmpi(empi);
            if (masterOpt.isPresent()) {
                CdrPatientMaster master = masterOpt.get();
                if (master.getSourceCount() == null || master.getSourceCount() == 0) {
                    return master.getId();
                }
            }
        }

        return empiId;
    }

    @Override
    public List<Long> getMergedEmpiIds(Long masterEmpiId) {
        Optional<CdrPatientMaster> master = cdrPatientMasterRepository.findById(masterEmpiId);
        if (master.isEmpty()) {
            throw new BusinessException("EMPI记录不存在: " + masterEmpiId);
        }

        String empi = master.get().getEmpi();
        // EMPI应该是唯一的，所以通过empi字段查询所有相关记录
        List<CdrPatientMaster> allRecords = new ArrayList<>();
        cdrPatientMasterRepository.findByEmpi(empi).ifPresent(allRecords::add);

        return allRecords.stream()
            .filter(p -> !p.getId().equals(masterEmpiId))
            .filter(p -> p.getSourceCount() != null && p.getSourceCount() > 0)
            .map(CdrPatientMaster::getId)
            .toList();
    }

    /**
     * 计算姓名相似度（简单实现）
     * 实际项目中可使用更复杂的算法如Levenshtein距离
     */
    private double calculateNameSimilarity(String name1, String name2) {
        if (name1 == null || name2 == null) {
            return 0.0;
        }

        if (name1.equals(name2)) {
            return 100.0;
        }

        // 简单的包含关系检查
        if (name1.contains(name2) || name2.contains(name1)) {
            return 80.0;
        }

        // 计算编辑距离
        int maxLen = Math.max(name1.length(), name2.length());
        if (maxLen == 0) {
            return 100.0;
        }

        int distance = levenshteinDistance(name1, name2);
        return (1.0 - (double) distance / maxLen) * 100;
    }

    /**
     * 计算Levenshtein距离
     */
    private int levenshteinDistance(String s1, String s2) {
        int len1 = s1.length();
        int len2 = s2.length();

        int[][] dp = new int[len1 + 1][len2 + 1];

        for (int i = 0; i <= len1; i++) {
            dp[i][0] = i;
        }

        for (int j = 0; j <= len2; j++) {
            dp[0][j] = j;
        }

        for (int i = 1; i <= len1; i++) {
            for (int j = 1; j <= len2; j++) {
                int cost = s1.charAt(i - 1) == s2.charAt(j - 1) ? 0 : 1;
                dp[i][j] = Math.min(
                    Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost
                );
            }
        }

        return dp[len1][len2];
    }
}
