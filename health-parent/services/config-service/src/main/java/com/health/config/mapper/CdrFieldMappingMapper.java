package com.health.config.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.health.config.entity.CdrFieldMapping;
import org.apache.ibatis.annotations.Mapper;

/**
 * CDR字段映射Mapper接口
 */
@Mapper
public interface CdrFieldMappingMapper extends BaseMapper<CdrFieldMapping> {
}
