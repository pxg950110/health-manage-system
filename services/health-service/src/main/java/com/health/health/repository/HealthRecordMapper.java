package com.health.health.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.health.health.entity.HealthRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 健康记录数据访问接口
 */
@Mapper
public interface HealthRecordMapper extends BaseMapper<HealthRecord> {
}
