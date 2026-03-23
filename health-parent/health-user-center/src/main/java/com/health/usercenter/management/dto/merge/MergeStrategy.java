package com.health.usercenter.management.dto.merge;

/**
 * 合并策略枚举
 */
public enum MergeStrategy {
    /**
     * 主记录优先
     */
    MASTER_WINS,

    /**
     * 最新数据优先
     */
    NEWEST_WINS,

    /**
     * 最完整数据优先
     */
    MOST_COMPLETE
}
