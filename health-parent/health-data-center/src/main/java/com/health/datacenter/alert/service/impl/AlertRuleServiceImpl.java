package com.health.datacenter.alert.service.impl;

import com.health.datacenter.alert.dto.AlertRuleCreateRequest;
import com.health.datacenter.alert.entity.Alert;
import com.health.datacenter.alert.entity.AlertRuleEntity;
import com.health.datacenter.alert.exception.AlertRuleNotFoundException;
import com.health.datacenter.alert.exception.DuplicateRuleCodeException;
import com.health.datacenter.alert.repository.AlertRuleRepository;
import com.health.datacenter.alert.service.AlertRuleService;
import com.health.datacenter.alert.vo.AlertRuleVO;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 预警规则服务实现类
 *
 * @author Health System
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AlertRuleServiceImpl implements AlertRuleService {

    private static final Logger log = LoggerFactory.getLogger(AlertRuleServiceImpl.class);

    private final AlertRuleRepository ruleRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String RULE_CACHE_PREFIX = "alert:rule:";

    @Override
    @Transactional
    public AlertRuleEntity createRule(AlertRuleCreateRequest request) {
        // 检查规则代码是否存在
        if (ruleRepository.existsByRuleCode(request.getRuleCode())) {
            throw new DuplicateRuleCodeException(request.getRuleCode());
        }

        AlertRuleEntity rule = new AlertRuleEntity();
        rule.setName(request.getName());
        rule.setRuleCode(request.getRuleCode());
        rule.setRuleType(request.getRuleType());
        rule.setDescription(request.getDescription());
        rule.setConditions(request.getConditions());
        rule.setSeverity(request.getSeverity());
        rule.setIsActive(request.getIsActive());
        rule.setPriority(request.getPriority());
        rule.setCooldownSeconds(request.getCooldownSeconds());
        rule.setNotificationChannels(request.getNotificationChannels());
        rule.setCreatedBy(0L); // TODO: 从上下文获取当前用户ID

        AlertRuleEntity saved = ruleRepository.save(rule);
        // 清除缓存
        clearRuleCache();

        log.info("创建预警规则成功: id={}, code={}, type={}",
                saved.getId(), saved.getRuleCode(), saved.getRuleType());

        return saved;
    }

    @Override
    @Transactional
    public AlertRuleEntity updateRule(Long id, AlertRuleCreateRequest request) {
        AlertRuleEntity rule = ruleRepository.findById(id)
                .orElseThrow(() -> new AlertRuleNotFoundException(id));

        // 检查规则代码是否被其他规则使用
        if (!rule.getRuleCode().equals(request.getRuleCode())
                && ruleRepository.existsByRuleCodeAndIdNot(request.getRuleCode(), id)) {
            throw new DuplicateRuleCodeException(request.getRuleCode());
        }

        rule.setName(request.getName());
        rule.setRuleCode(request.getRuleCode());
        rule.setRuleType(request.getRuleType());
        rule.setDescription(request.getDescription());
        rule.setConditions(request.getConditions());
        rule.setSeverity(request.getSeverity());
        rule.setIsActive(request.getIsActive());
        rule.setPriority(request.getPriority());
        rule.setCooldownSeconds(request.getCooldownSeconds());
        rule.setNotificationChannels(request.getNotificationChannels());
        rule.setUpdatedBy(0L); // TODO: 从上下文获取当前用户ID

        AlertRuleEntity saved = ruleRepository.save(rule);
        clearRuleCache();
        redisTemplate.delete(RULE_CACHE_PREFIX + id);

        log.info("更新预警规则成功: id={}, code={}", saved.getId(), saved.getRuleCode());
        return saved;
    }

    @Override
    public AlertRuleVO getRuleById(Long id) {
        String cacheKey = RULE_CACHE_PREFIX + id;
        AlertRuleVO cached = (AlertRuleVO) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }

        AlertRuleEntity rule = ruleRepository.findById(id)
                .orElseThrow(() -> new AlertRuleNotFoundException(id));

        AlertRuleVO vo = toVO(rule);
        redisTemplate.opsForValue().set(cacheKey, vo, 30, TimeUnit.MINUTES);
        return vo;
    }

    @Override
    public AlertRuleEntity getRuleByCode(String ruleCode) {
        return ruleRepository.findByRuleCode(ruleCode)
                .orElse(null);
    }

    @Override
    public List<AlertRuleEntity> getActiveRules() {
        return ruleRepository.findByIsActiveTrueOrderByPriorityDesc();
    }

    @Override
    public List<AlertRuleEntity> getActiveRulesByType(Alert.AlertType alertType) {
        return ruleRepository.findByRuleTypeAndIsActiveTrue(alertType);
    }

    @Override
    @Transactional
    public void deleteRule(Long id) {
        if (!ruleRepository.existsById(id)) {
            throw new AlertRuleNotFoundException(id);
        }

        ruleRepository.deleteById(id);
        redisTemplate.delete(RULE_CACHE_PREFIX + id);
        clearRuleCache();

        log.info("删除预警规则成功: id={}", id);
    }

    @Override
    @Transactional
    public void toggleRuleStatus(Long id, Boolean isActive) {
        AlertRuleEntity rule = ruleRepository.findById(id)
                .orElseThrow(() -> new AlertRuleNotFoundException(id));

        rule.setIsActive(isActive);
        ruleRepository.save(rule);

        redisTemplate.delete(RULE_CACHE_PREFIX + id);
        clearRuleCache();

        log.info("切换规则状态: id={}, isActive={}", id, isActive);
    }

    @Override
    public Page<AlertRuleVO> queryRules(String keyword, Pageable pageable) {
        Specification<AlertRuleEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(keyword)) {
                String likeKeyword = "%" + keyword + "%";
                predicates.add(cb.or(
                        cb.like(root.get("name"), likeKeyword),
                        cb.like(root.get("ruleCode"), likeKeyword),
                        cb.like(root.get("description"), likeKeyword)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<AlertRuleEntity> page = ruleRepository.findAll(spec, pageable);
        return page.map(this::toVO);
    }

    @Override
    public AlertRuleVO toVO(AlertRuleEntity rule) {
        AlertRuleVO vo = new AlertRuleVO();
        vo.setId(rule.getId());
        vo.setName(rule.getName());
        vo.setRuleCode(rule.getRuleCode());
        vo.setRuleType(rule.getRuleType());
        vo.setRuleTypeName(rule.getRuleType() != null ? rule.getRuleType().name() : null);
        vo.setDescription(rule.getDescription());
        vo.setConditions(rule.getConditions());
        vo.setSeverity(rule.getSeverity());
        vo.setSeverityName(rule.getSeverity() != null ? rule.getSeverity().name() : null);
        vo.setIsActive(rule.getIsActive());
        vo.setPriority(rule.getPriority());
        vo.setCooldownSeconds(rule.getCooldownSeconds());
        vo.setNotificationChannels(rule.getNotificationChannels());
        vo.setCreatedBy(rule.getCreatedBy());
        vo.setUpdatedBy(rule.getUpdatedBy());
        vo.setCreatedAt(rule.getCreatedAt());
        vo.setUpdatedAt(rule.getUpdatedAt());
        return vo;
    }

    private void clearRuleCache() {
        redisTemplate.delete(redisTemplate.keys("alert:rules:*"));
    }
}
