package com.health.config.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.health.config.entity.CdrModel;
import org.apache.ibatis.annotations.Mapper;

/**
 * CDR模型Mapper接口
 */
@Mapper
public interface CdrModelMapper extends BaseMapper<CdrModel> {
}
