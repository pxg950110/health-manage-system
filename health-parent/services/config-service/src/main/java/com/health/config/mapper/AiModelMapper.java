package com.health.config.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.health.config.entity.AiModel;
import org.apache.ibatis.annotations.Mapper;

/**
 * AI模型Mapper接口
 */
@Mapper
public interface AiModelMapper extends BaseMapper<AiModel> {
}
