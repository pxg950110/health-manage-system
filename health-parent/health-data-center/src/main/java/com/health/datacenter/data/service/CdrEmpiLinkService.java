package com.health.datacenter.data.service;

import com.health.datacenter.data.dto.EmpiMatchResultDTO;
import com.health.datacenter.data.entity.CdrHealthProfileLink;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * CDR EMPI与健康档案关联服务接口
 * 提供患者身份匹配、关联关系管理、验证状态管理等功能
 */
public interface CdrEmpiLinkService {

    /**
     * 根据身份证号匹配患者
     *
     * @param idCard    身份证号
     * @param sourceSystem 来源系统
     * @return 匹配结果
     */
    EmpiMatchResultDTO matchPatientByIdCard(String idCard, String sourceSystem);

    /**
     * 根据手机号匹配患者
     *
     * @param phone        手机号
     * @param sourceSystem 来源系统
     * @return 匹配结果列表
     */
    List<EmpiMatchResultDTO> matchPatientByPhone(String phone, String sourceSystem);

    /**
     * 根据姓名和生日匹配患者
     *
     * @param name        姓名
     * @param birthDate   出生日期
     * @param sourceSystem 来源系统
     * @return 匹配结果列表
     */
    List<EmpiMatchResultDTO> matchPatientByNameAndBirthDate(String name, LocalDate birthDate, String sourceSystem);

    /**
     * 综合匹配患者（基于多个条件）
     *
     * @param name        姓名
     * @param idCard      身份证号
     * @param phone       手机号
     * @param birthDate   出生日期
     * @param gender      性别
     * @param sourceSystem 来源系统
     * @return 匹配结果
     */
    EmpiMatchResultDTO matchPatientComprehensive(String name, String idCard, String phone,
                                                  LocalDate birthDate, String gender, String sourceSystem);

    /**
     * 创建CDR患者与健康档案的关联
     *
     * @param patientId       CDR患者ID
     * @param healthProfileId 健康档案ID
     * @param linkType        关联类型
     * @param linkStatus      关联状态
     * @return 创建的关联记录
     */
    CdrHealthProfileLink createLink(String patientId, Long healthProfileId,
                                    String linkType, String linkStatus);

    /**
     * 更新关联关系
     *
     * @param linkId    关联ID
     * @param linkType  新的关联类型
     * @param linkStatus 新的关联状态
     * @return 更新后的关联记录
     */
    CdrHealthProfileLink updateLink(String linkId, String linkType, String linkStatus);

    /**
     * 删除关联关系
     *
     * @param linkId 关联ID
     */
    void deleteLink(String linkId);

    /**
     * 验证关联关系
     *
     * @param linkId 关联ID
     * @return 验证后的关联记录
     */
    CdrHealthProfileLink verifyLink(String linkId);

    /**
     * 取消关联验证
     *
     * @param linkId 关联ID
     * @return 更新后的关联记录
     */
    CdrHealthProfileLink unverifyLink(String linkId);

    /**
     * 根据患者ID查询关联的健康档案
     *
     * @param patientId CDR患者ID
     * @return 关联记录列表
     */
    List<CdrHealthProfileLink> getLinksByPatientId(String patientId);

    /**
     * 根据健康档案ID查询关联的CDR患者
     *
     * @param healthProfileId 健康档案ID
     * @return 关联记录列表
     */
    List<CdrHealthProfileLink> getLinksByHealthProfileId(Long healthProfileId);

    /**
     * 根据患者ID查询已验证的关联
     *
     * @param patientId CDR患者ID
     * @return 已验证的关联记录列表
     */
    List<CdrHealthProfileLink> getVerifiedLinksByPatientId(String patientId);

    /**
     * 根据EMPI查询关联的健康档案ID列表
     *
     * @param empi EMPI编号
     * @return 健康档案ID列表
     */
    List<Long> getHealthProfileIdsByEmpi(String empi);

    /**
     * 检查患者与健康档案的关联是否存在
     *
     * @param patientId       CDR患者ID
     * @param healthProfileId 健康档案ID
     * @return 是否存在关联
     */
    boolean existsLink(String patientId, Long healthProfileId);

    /**
     * 根据关联ID查询
     *
     * @param linkId 关联ID
     * @return 关联记录
     */
    Optional<CdrHealthProfileLink> getLinkByLinkId(String linkId);

    /**
     * 根据关联状态查询关联记录
     *
     * @param linkStatus 关联状态
     * @return 关联记录列表
     */
    List<CdrHealthProfileLink> getLinksByStatus(String linkStatus);

    /**
     * 统计患者的关联数量
     *
     * @param patientId CDR患者ID
     * @return 关联数量
     */
    long countLinksByPatientId(String patientId);

    /**
     * 统计健康档案的关联数量
     *
     * @param healthProfileId 健康档案ID
     * @return 关联数量
     */
    long countLinksByHealthProfileId(Long healthProfileId);
}
