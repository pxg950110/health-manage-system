package com.health.questionnaire.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.health.questionnaire.entity.UserQuestionnaire;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户问卷数据访问接口
 */
@Mapper
public interface UserQuestionnaireMapper extends BaseMapper<UserQuestionnaire> {
}
