package com.health.datacenter.data.service.impl;

import com.health.common.exception.BusinessException;
import com.health.datacenter.data.dto.EmpiMatchResultDTO;
import com.health.datacenter.data.entity.CdrHealthProfileLink;
import com.health.datacenter.data.entity.CdrPatientMaster;
import com.health.datacenter.data.repository.CdrHealthProfileLinkRepository;
import com.health.datacenter.data.repository.CdrPatientMasterRepository;
import com.health.datacenter.data.service.CdrEmpiLinkService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * CDR EMPI与健康档案关联服务实现类
 * 提供患者身份匹配、关联关系管理、验证状态管理等功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CdrEmpiLinkServiceImpl implements CdrEmpiLinkService {

    private final CdrPatientMasterRepository cdrPatientMasterRepository;
    private final CdrHealthProfileLinkRepository cdrHealthProfileLinkRepository;

    private static final BigDecimal EXACT_MATCH_THRESHOLD = new BigDecimal("100");
    private static final BigDecimal PROBABLE_MATCH_THRESHOLD = new BigDecimal("80");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Override
    public EmpiMatchResultDTO matchPatientByIdCard(String idCard, String sourceSystem) {
        log.info("根据身份证号匹配患者, idCard: {}, sourceSystem: {}", maskSensitiveData(idCard), sourceSystem);

        if (idCard == null || idCard.isEmpty()) {
            return EmpiMatchResultDTO.noMatch("身份证号不能为空");
        }

        Optional<CdrPatientMaster> patientOpt = cdrPatientMasterRepository.findByIdCard(idCard);

        if (patientOpt.isEmpty()) {
            log.info("未找到匹配的患者记录");
            return EmpiMatchResultDTO.noMatch("未找到匹配的患者记录");
        }

        CdrPatientMaster patient = patientOpt.get();
        EmpiMatchResultDTO result = EmpiMatchResultDTO.exactMatch(
            patient.getEmpi(),
            patient.getPatientId(),
            EXACT_MATCH_THRESHOLD
        );
        populateMatchResult(result, patient);
        return result;
    }

    @Override
    public List<EmpiMatchResultDTO> matchPatientByPhone(String phone, String sourceSystem) {
        log.info("根据手机号匹配患者, phone: {}, sourceSystem: {}", maskSensitiveData(phone), sourceSystem);

        if (phone == null || phone.isEmpty()) {
            return List.of(EmpiMatchResultDTO.noMatch("手机号不能为空"));
        }

        List<CdrPatientMaster> patients = cdrPatientMasterRepository.findByPhone(phone);

        return patients.stream()
            .map(patient -> {
                EmpiMatchResultDTO result = EmpiMatchResultDTO.probableMatch(
                    patient.getEmpi(),
                    patient.getPatientId(),
                    new BigDecimal("60"),
                    "基于手机号的模糊匹配"
                );
                populateMatchResult(result, patient);
                return result;
            })
            .collect(Collectors.toList());
    }

    @Override
    public List<EmpiMatchResultDTO> matchPatientByNameAndBirthDate(String name, LocalDate birthDate, String sourceSystem) {
        log.info("根据姓名和生日匹配患者, name: {}, birthDate: {}, sourceSystem: {}", name, birthDate, sourceSystem);

        if (name == null || name.isEmpty() || birthDate == null) {
            return List.of(EmpiMatchResultDTO.noMatch("姓名和生日不能为空"));
        }

        List<CdrPatientMaster> patients = cdrPatientMasterRepository.findByPatientNameContaining(name);

        return patients.stream()
            .filter(patient -> birthDate.equals(patient.getBirthDate()))
            .map(patient -> {
                EmpiMatchResultDTO result = EmpiMatchResultDTO.probableMatch(
                    patient.getEmpi(),
                    patient.getPatientId(),
                    new BigDecimal("70"),
                    "基于姓名和生日的匹配"
                );
                populateMatchResult(result, patient);
                return result;
            })
            .collect(Collectors.toList());
    }

    @Override
    public EmpiMatchResultDTO matchPatientComprehensive(String name, String idCard, String phone,
                                                         LocalDate birthDate, String gender, String sourceSystem) {
        log.info("综合匹配患者, name: {}, idCard: {}, phone: {}, birthDate: {}, gender: {}, sourceSystem: {}",
            name, maskSensitiveData(idCard), maskSensitiveData(phone), birthDate, gender, sourceSystem);

        BigDecimal totalScore = BigDecimal.ZERO;
        int matchCount = 0;
        CdrPatientMaster bestMatch = null;
        BigDecimal bestScore = BigDecimal.ZERO;

        // 优先按身份证匹配（最高权重）
        if (idCard != null && !idCard.isEmpty()) {
            Optional<CdrPatientMaster> patientOpt = cdrPatientMasterRepository.findByIdCard(idCard);
            if (patientOpt.isPresent()) {
                totalScore = totalScore.add(new BigDecimal("100"));
                matchCount++;
                bestMatch = patientOpt.get();
                bestScore = new BigDecimal("100");
            }
        }

        // 如果没有精确匹配，尝试手机号
        if (bestMatch == null && phone != null && !phone.isEmpty()) {
            List<CdrPatientMaster> patients = cdrPatientMasterRepository.findByPhone(phone);
            if (!patients.isEmpty()) {
                totalScore = totalScore.add(new BigDecimal("30"));
                matchCount++;
                if (bestScore.compareTo(new BigDecimal("30")) < 0) {
                    bestMatch = patients.get(0);
                    bestScore = new BigDecimal("30");
                }
            }
        }

        // 尝试姓名+生日+性别
        if (name != null && !name.isEmpty() && birthDate != null) {
            List<CdrPatientMaster> patients = cdrPatientMasterRepository.findByPatientNameContaining(name);
            for (CdrPatientMaster patient : patients) {
                if (birthDate.equals(patient.getBirthDate()) &&
                    (gender == null || gender.equals(patient.getGender()))) {
                    totalScore = totalScore.add(new BigDecimal("50"));
                    matchCount++;
                    if (bestScore.compareTo(new BigDecimal("50")) < 0) {
                        bestMatch = patient;
                        bestScore = new BigDecimal("50");
                    }
                    break;
                }
            }
        }

        if (bestMatch == null) {
            return EmpiMatchResultDTO.noMatch("未找到匹配的患者记录");
        }

        EmpiMatchResultDTO result;
        if (bestScore.compareTo(EXACT_MATCH_THRESHOLD) >= 0) {
            result = EmpiMatchResultDTO.exactMatch(
                bestMatch.getEmpi(),
                bestMatch.getPatientId(),
                bestScore
            );
        } else {
            result = EmpiMatchResultDTO.probableMatch(
                bestMatch.getEmpi(),
                bestMatch.getPatientId(),
                bestScore,
                String.format("综合匹配（匹配项数: %d）", matchCount)
            );
        }

        populateMatchResult(result, bestMatch);
        return result;
    }

    @Override
    @Transactional
    public CdrHealthProfileLink createLink(String patientId, Long healthProfileId,
                                           String linkType, String linkStatus) {
        log.info("创建关联关系, patientId: {}, healthProfileId: {}, linkType: {}, linkStatus: {}",
            patientId, healthProfileId, linkType, linkStatus);

        // 检查是否已存在关联
        if (cdrHealthProfileLinkRepository.existsByPatientIdAndHealthProfileId(patientId, healthProfileId)) {
            throw new BusinessException("该患者与健康档案的关联关系已存在");
        }

        // 检查患者是否存在
        if (!cdrPatientMasterRepository.existsByPatientId(patientId)) {
            throw new BusinessException("CDR患者不存在: " + patientId);
        }

        CdrHealthProfileLink link = new CdrHealthProfileLink();
        link.setLinkId(generateLinkId());
        link.setPatientId(patientId);
        link.setHealthProfileId(healthProfileId);
        link.setLinkType(linkType != null ? linkType : "AUTO");
        link.setLinkStatus(linkStatus != null ? linkStatus : "ACTIVE");
        link.setVerified(false);

        CdrHealthProfileLink savedLink = cdrHealthProfileLinkRepository.save(link);
        log.info("关联关系创建成功, linkId: {}", savedLink.getLinkId());

        return savedLink;
    }

    @Override
    @Transactional
    public CdrHealthProfileLink updateLink(String linkId, String linkType, String linkStatus) {
        log.info("更新关联关系, linkId: {}, linkType: {}, linkStatus: {}", linkId, linkType, linkStatus);

        CdrHealthProfileLink link = cdrHealthProfileLinkRepository.findByLinkId(linkId)
            .orElseThrow(() -> new BusinessException("关联关系不存在: " + linkId));

        if (linkType != null) {
            link.setLinkType(linkType);
        }
        if (linkStatus != null) {
            link.setLinkStatus(linkStatus);
        }

        CdrHealthProfileLink updatedLink = cdrHealthProfileLinkRepository.save(link);
        log.info("关联关系更新成功, linkId: {}", linkId);

        return updatedLink;
    }

    @Override
    @Transactional
    public void deleteLink(String linkId) {
        log.info("删除关联关系, linkId: {}", linkId);

        CdrHealthProfileLink link = cdrHealthProfileLinkRepository.findByLinkId(linkId)
            .orElseThrow(() -> new BusinessException("关联关系不存在: " + linkId));

        cdrHealthProfileLinkRepository.delete(link);
        log.info("关联关系删除成功, linkId: {}", linkId);
    }

    @Override
    @Transactional
    public CdrHealthProfileLink verifyLink(String linkId) {
        log.info("验证关联关系, linkId: {}", linkId);

        CdrHealthProfileLink link = cdrHealthProfileLinkRepository.findByLinkId(linkId)
            .orElseThrow(() -> new BusinessException("关联关系不存在: " + linkId));

        link.setVerified(true);
        link.setVerifiedAt(LocalDateTime.now());

        CdrHealthProfileLink verifiedLink = cdrHealthProfileLinkRepository.save(link);
        log.info("关联关系验证成功, linkId: {}", linkId);

        return verifiedLink;
    }

    @Override
    @Transactional
    public CdrHealthProfileLink unverifyLink(String linkId) {
        log.info("取消关联验证, linkId: {}", linkId);

        CdrHealthProfileLink link = cdrHealthProfileLinkRepository.findByLinkId(linkId)
            .orElseThrow(() -> new BusinessException("关联关系不存在: " + linkId));

        link.setVerified(false);
        link.setVerifiedAt(null);

        CdrHealthProfileLink updatedLink = cdrHealthProfileLinkRepository.save(link);
        log.info("关联验证已取消, linkId: {}", linkId);

        return updatedLink;
    }

    @Override
    public List<CdrHealthProfileLink> getLinksByPatientId(String patientId) {
        return cdrHealthProfileLinkRepository.findByPatientId(patientId);
    }

    @Override
    public List<CdrHealthProfileLink> getLinksByHealthProfileId(Long healthProfileId) {
        return cdrHealthProfileLinkRepository.findByHealthProfileId(healthProfileId);
    }

    @Override
    public List<CdrHealthProfileLink> getVerifiedLinksByPatientId(String patientId) {
        return cdrHealthProfileLinkRepository.findByPatientIdAndVerified(patientId, true);
    }

    @Override
    public List<Long> getHealthProfileIdsByEmpi(String empi) {
        Optional<CdrPatientMaster> patientOpt = cdrPatientMasterRepository.findByEmpi(empi);
        if (patientOpt.isEmpty()) {
            return List.of();
        }

        List<CdrHealthProfileLink> links = cdrHealthProfileLinkRepository
            .findByPatientIdAndVerified(patientOpt.get().getPatientId(), true);

        return links.stream()
            .map(CdrHealthProfileLink::getHealthProfileId)
            .collect(Collectors.toList());
    }

    @Override
    public boolean existsLink(String patientId, Long healthProfileId) {
        return cdrHealthProfileLinkRepository.existsByPatientIdAndHealthProfileId(patientId, healthProfileId);
    }

    @Override
    public Optional<CdrHealthProfileLink> getLinkByLinkId(String linkId) {
        return cdrHealthProfileLinkRepository.findByLinkId(linkId);
    }

    @Override
    public List<CdrHealthProfileLink> getLinksByStatus(String linkStatus) {
        return cdrHealthProfileLinkRepository.findByLinkStatus(linkStatus);
    }

    @Override
    public long countLinksByPatientId(String patientId) {
        return cdrHealthProfileLinkRepository.countByPatientId(patientId);
    }

    @Override
    public long countLinksByHealthProfileId(Long healthProfileId) {
        return cdrHealthProfileLinkRepository.countByHealthProfileId(healthProfileId);
    }

    /**
     * 填充匹配结果的基本信息
     */
    private void populateMatchResult(EmpiMatchResultDTO result, CdrPatientMaster patient) {
        result.setPatientName(patient.getPatientName());
        result.setGender(patient.getGender());
        result.setIdCard(maskSensitiveData(patient.getIdCard()));
        result.setPhone(maskSensitiveData(patient.getPhone()));
        result.setSourceSystem(patient.getSourceSystem());

        if (patient.getBirthDate() != null) {
            result.setBirthDate(patient.getBirthDate().format(DATE_FORMATTER));
        }

        // 检查是否已关联健康档案
        List<CdrHealthProfileLink> links = cdrHealthProfileLinkRepository
            .findByPatientIdAndVerified(patient.getPatientId(), true);
        result.setLinked(!links.isEmpty());
        if (!links.isEmpty()) {
            result.setHealthProfileId(links.get(0).getHealthProfileId());
        }
    }

    /**
     * 生成关联ID
     */
    private String generateLinkId() {
        return "LINK-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }

    /**
     * 敏感数据脱敏
     */
    private String maskSensitiveData(String data) {
        if (data == null || data.isEmpty()) {
            return data;
        }

        // 手机号脱敏
        if (data.length() == 11 && data.matches("\\d+")) {
            return data.substring(0, 3) + "****" + data.substring(7);
        }

        // 身份证号脱敏
        if (data.length() == 18) {
            return data.substring(0, 6) + "********" + data.substring(14);
        }

        return data;
    }
}
