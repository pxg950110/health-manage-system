package com.health.questionnaire.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.health.questionnaire.entity.QuestionnaireTemplate;
import org.apache.ibatis.annotations.Mapper;

/**
 * 问卷模板数据访问接口
 */
@Mapper
public interface QuestionnaireTemplateMapper extends BaseMapper<QuestionnaireTemplate> {
}
