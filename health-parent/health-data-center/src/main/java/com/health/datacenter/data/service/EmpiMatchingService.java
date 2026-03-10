package com.health.datacenter.data.service;

import com.health.common.exception.BusinessException;
import com.health.datacenter.data.entity.CdrHealthProfileLink;
import com.health.datacenter.data.entity.CdrPatientMaster;
import com.health.datacenter.data.repository.CdrHealthProfileLinkRepository;
import com.health.datacenter.data.repository.CdrPatientMasterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * EMPI患者匹配服务
 * 基于身份证/手机号/姓名进行患者匹配
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmpiMatchingService {

    private final CdrPatientMasterRepository cdrPatientMasterRepository;
    private final CdrHealthProfileLinkRepository cdrHealthProfileLinkRepository;

    /**
     * 匹配CDR患者
     *
     * @param idCard   身份证号
     * @param phone    手机号
     * @param name     姓名
     * @param birthDate 出生日期
     * @return 匹配到的患者ID
     */
    public String matchCdrPatient(String idCard, String phone, String name, String birthDate) {
        // 优先使用身份证精确匹配
        if (idCard != null && !idCard.isEmpty()) {
            Optional<CdrPatientMaster> patient = cdrPatientMasterRepository.findByIdCard(idCard);
            if (patient.isPresent()) {
                log.info("通过身份证匹配到CDR患者: idCard={}, patientId={}",
                        idCard, patient.get().getPatientId());
                return patient.get().getPatientId();
            }
        }

        // 使用手机号匹配
        if (phone != null && !phone.isEmpty()) {
            List<CdrPatientMaster> patients = cdrPatientMasterRepository.findByPhone(phone);
            if (!patients.isEmpty()) {
                // 如果有多个，进一步用姓名筛选
                if (patients.size() == 1) {
                    log.info("通过手机号匹配到CDR患者: phone={}, patientId={}",
                            phone, patients.get(0).getPatientId());
                    return patients.get(0).getPatientId();
                }

                if (name != null) {
                    for (CdrPatientMaster p : patients) {
                        if (name.equals(p.getPatientName())) {
                            log.info("通过手机号和姓名匹配到CDR患者: phone={}, name={}, patientId={}",
                                    phone, name, p.getPatientId());
                            return p.getPatientId();
                        }
                    }
                }
            }
        }

        log.debug("未匹配到CDR患者: idCard={}, phone={}, name={}", idCard, phone, name);
        return null;
    }

    /**
     * 计算患者相似度
     *
     * @param patient1 患者1
     * @param patient2 患者2
     * @return 相似度分数 (0-100)
     */
    public int calculateSimilarity(CdrPatientMaster patient1, CdrPatientMaster patient2) {
        int score = 0;

        // 身份证完全匹配（已标准化）
        if (patient1.getIdCard() != null && patient1.getIdCard().equals(patient2.getIdCard())) {
            score += 50;
        }

        // 手机号匹配
        if (patient1.getPhone() != null && patient1.getPhone().equals(patient2.getPhone())) {
            score += 30;
        }

        // 姓名匹配
        if (patient1.getPatientName() != null && patient1.getPatientName().equals(patient2.getPatientName())) {
            score += 15;
        }

        // 出生日期匹配
        if (patient1.getBirthDate() != null && patient1.getBirthDate().equals(patient2.getBirthDate())) {
            score += 5;
        }

        return score;
    }

    /**
     * 查找潜在的重复患者
     *
     * @param threshold 相似度阈值
     * @return 潜在重复患者列表
     */
    public List<PotentialDuplicate> findPotentialDuplicates(int threshold) {
        List<CdrPatientMaster> allPatients = cdrPatientMasterRepository.findAll();
        List<PotentialDuplicate> duplicates = new java.util.ArrayList<>();

        for (int i = 0; i < allPatients.size(); i++) {
            for (int j = i + 1; j < allPatients.size(); j++) {
                CdrPatientMaster p1 = allPatients.get(i);
                CdrPatientMaster p2 = allPatients.get(j);

                int similarity = calculateSimilarity(p1, p2);
                if (similarity >= threshold) {
                    PotentialDuplicate duplicate = new PotentialDuplicate();
                    duplicate.setPatientId1(p1.getPatientId());
                    duplicate.setPatientId2(p2.getPatientId());
                    duplicate.setSimilarity(similarity);
                    duplicate.setMatchReason(getMatchReason(p1, p2));
                    duplicates.add(duplicate);
                }
            }
        }

        return duplicates;
    }

    /**
     * 获取匹配原因
     */
    private String getMatchReason(CdrPatientMaster p1, CdrPatientMaster p2) {
        java.util.List<String> reasons = new java.util.ArrayList<>();

        if (p1.getIdCard() != null && p1.getIdCard().equals(p2.getIdCard())) {
            reasons.add("身份证");
        }
        if (p1.getPhone() != null && p1.getPhone().equals(p2.getPhone())) {
            reasons.add("手机号");
        }
        if (p1.getPatientName() != null && p1.getPatientName().equals(p2.getPatientName())) {
            reasons.add("姓名");
        }

        return String.join(", ", reasons);
    }

    /**
     * 潜在重复患者
     */
    public static class PotentialDuplicate {
        private String patientId1;
        private String patientId2;
        private int similarity;
        private String matchReason;

        // Getters and Setters
        public String getPatientId1() {
            return patientId1;
        }

        public void setPatientId1(String patientId1) {
            this.patientId1 = patientId1;
        }

        public String getPatientId2() {
            return patientId2;
        }

        public void setPatientId2(String patientId2) {
            this.patientId2 = patientId2;
        }

        public int getSimilarity() {
            return similarity;
        }

        public void setSimilarity(int similarity) {
            this.similarity = similarity;
        }

        public String getMatchReason() {
            return matchReason;
        }

        public void setMatchReason(String matchReason) {
            this.matchReason = matchReason;
        }
    }
}
