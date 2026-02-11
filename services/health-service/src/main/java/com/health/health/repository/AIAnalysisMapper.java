package com.health.health.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.health.health.entity.AIAnalysis;
import org.apache.ibatis.annotations.Mapper;

/**
 * AI分析记录数据访问接口
 */
@Mapper
public interface AIAnalysisMapper extends BaseMapper<AIAnalysis> {
}
