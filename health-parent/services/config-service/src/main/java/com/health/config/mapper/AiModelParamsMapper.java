package com.health.config.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.health.config.entity.AiModelParams;
import org.apache.ibatis.annotations.Mapper;

/**
 * AI模型参数Mapper接口
 */
@Mapper
public interface AiModelParamsMapper extends BaseMapper<AiModelParams> {
}
