package com.health.auth.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.health.auth.entity.RefreshToken;
import org.apache.ibatis.annotations.Mapper;

/**
 * 刷新令牌数据访问接口
 */
@Mapper
public interface RefreshTokenMapper extends BaseMapper<RefreshToken> {
}
