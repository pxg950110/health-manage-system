package com.health.config.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.health.config.entity.TableModel;
import org.apache.ibatis.annotations.Mapper;

/**
 * 表模型Mapper接口
 */
@Mapper
public interface TableModelMapper extends BaseMapper<TableModel> {
}
