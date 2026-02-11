package com.health.health.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.health.health.entity.DiseaseType;
import org.apache.ibatis.annotations.Mapper;

/**
 * 疾病类型数据访问接口
 */
@Mapper
public interface DiseaseTypeMapper extends BaseMapper<DiseaseType> {
}
