"""
速率限制和缓存优化服务
"""
import hashlib
import json
import time
import asyncio
from typing import Dict, Any, List, Optional, Tuple
from datetime import datetime, timedelta
from collections import deque, defaultdict
from dataclasses import dataclass, field
import logging

from app.config import settings

logger = logging.getLogger(__name__)


@dataclass
class CacheEntry:
    """缓存条目"""
    key: str
    value: Any
    created_at: float
    ttl: int  # seconds
    hit_count: int = 0

    @property
    def is_expired(self) -> bool:
        """检查是否过期"""
        return time.time() - self.created_at > self.ttl


@dataclass(order=True)
class PriorityRequest:
    """优先级请求"""
    priority: int  # 数字越小优先级越高
    timestamp: float
    request_id: str
    user_id: int
    request_type: str
    data: Dict[str, Any] = field(compare=False)


class RequestCache:
    """请求缓存"""

    def __init__(self, max_size: int = 1000, default_ttl: int = 3600):
        """初始化缓存"""
        self.max_size = max_size
        self.default_ttl = default_ttl
        self.cache: Dict[str, CacheEntry] = {}
        self.access_order: deque = deque(maxlen=max_size)

        # 统计
        self.hits = 0
        self.misses = 0

    def _generate_key(self, request_type: str, data: Dict[str, Any]) -> str:
        """生成缓存键"""
        # 对数据进行规范化排序
        normalized = json.dumps(data, sort_keys=True, ensure_ascii=False)
        content = f"{request_type}:{normalized}"
        return hashlib.sha256(content.encode()).hexdigest()

    def get(self, request_type: str, data: Dict[str, Any]) -> Optional[Any]:
        """获取缓存"""
        key = self._generate_key(request_type, data)

        if key in self.cache:
            entry = self.cache[key]
            if entry.is_expired:
                # 过期，删除
                del self.cache[key]
                self.misses += 1
                return None

            entry.hit_count += 1
            self.hits += 1
            logger.debug(f"Cache hit for key: {key[:16]}...")
            return entry.value

        self.misses += 1
        return None

    def set(self, request_type: str, data: Dict[str, Any],
            value: Any, ttl: Optional[int] = None) -> None:
        """设置缓存"""
        key = self._generate_key(request_type, data)
        ttl = ttl or self.default_ttl

        # 检查容量
        if len(self.cache) >= self.max_size:
            # 删除最旧的条目
            oldest_key = self.access_order.popleft()
            self.cache.pop(oldest_key, None)

        entry = CacheEntry(
            key=key,
            value=value,
            created_at=time.time(),
            ttl=ttl
        )

        self.cache[key] = entry
        self.access_order.append(key)
        logger.debug(f"Cache set for key: {key[:16]}...")

    def invalidate(self, request_type: str = None) -> None:
        """使缓存失效"""
        if request_type is None:
            # 清除所有缓存
            self.cache.clear()
            self.access_order.clear()
            logger.info("All cache invalidated")
        else:
            # 按类型清除
            keys_to_remove = [
                k for k in self.cache
                if k.startswith(request_type)
            ]
            for key in keys_to_remove:
                del self.cache[key]
            logger.info(f"Cache invalidated for type: {request_type}")

    def get_stats(self) -> Dict[str, Any]:
        """获取缓存统计"""
        total_requests = self.hits + self.misses
        hit_rate = self.hits / total_requests if total_requests > 0 else 0

        return {
            "size": len(self.cache),
            "maxSize": self.max_size,
            "hits": self.hits,
            "misses": self.misses,
            "hitRate": round(hit_rate * 100, 2),
            "totalRequests": total_requests
        }


class RateLimiter:
    """速率限制器"""

    def __init__(self, default_limit: int = 100, default_window: int = 60):
        """初始化速率限制器"""
        self.default_limit = default_limit  # 请求次数
        self.default_window = default_window  # 时间窗口（秒）
        self.user_limits: Dict[int, Dict[str, Any]] = {}

    def check_limit(self, user_id: int,
                    limit: Optional[int] = None,
                    window: Optional[int] = None) -> Tuple[bool, Dict[str, Any]]:
        """
        检查速率限制

        Returns:
            (是否允许, 限制信息)
        """
        limit = limit or self.default_limit
        window = window or self.default_window
        now = time.time()

        if user_id not in self.user_limits:
            self.user_limits[user_id] = {
                "requests": [],
                "limit": limit,
                "window": window
            }

        user_data = self.user_limits[user_id]

        # 清理过期请求
        cutoff = now - window
        user_data["requests"] = [
            ts for ts in user_data["requests"]
            if ts > cutoff
        ]

        # 检查限制
        request_count = len(user_data["requests"])
        remaining = max(0, limit - request_count)
        reset_at = now + window

        if request_count >= limit:
            # 超出限制
            retry_after = int(user_data["requests"][0] + window - now)
            return False, {
                "limit": limit,
                "remaining": 0,
                "resetAt": datetime.fromtimestamp(reset_at).isoformat(),
                "retryAfter": retry_after
            }

        # 记录请求
        user_data["requests"].append(now)

        return True, {
            "limit": limit,
            "remaining": remaining - 1,
            "resetAt": datetime.fromtimestamp(reset_at).isoformat(),
            "retryAfter": 0
        }

    def get_user_stats(self, user_id: int) -> Dict[str, Any]:
        """获取用户统计"""
        if user_id not in self.user_limits:
            return {
                "userId": user_id,
                "requestCount": 0,
                "limit": self.default_limit
            }

        user_data = self.user_limits[user_id]
        window = user_data.get("window", self.default_window)
        now = time.time()
        cutoff = now - window

        valid_requests = [
            ts for ts in user_data["requests"]
            if ts > cutoff
        ]

        return {
            "userId": user_id,
            "requestCount": len(valid_requests),
            "limit": user_data.get("limit", self.default_limit),
            "window": window
        }


class PriorityRequestQueue:
    """优先级请求队列"""

    def __init__(self, max_size: int = 500):
        """初始化队列"""
        self.queue: List[PriorityRequest] = []
        self.max_size = max_size
        self.processing: Dict[str, PriorityRequest] = {}
        self.completed: Dict[str, Any] = {}

    def add_request(self, user_id: int, request_type: str,
                    data: Dict[str, Any], priority: int = 5) -> str:
        """
        添加请求到队列

        Args:
            user_id: 用户ID
            request_type: 请求类型
            data: 请求数据
            priority: 优先级 (1-10, 1最高)

        Returns:
            请求ID
        """
        request_id = f"{user_id}_{int(time.time() * 1000)}"

        request = PriorityRequest(
            priority=priority,
            timestamp=time.time(),
            request_id=request_id,
            user_id=user_id,
            request_type=request_type,
            data=data
        )

        self.queue.append(request)
        self.queue.sort()  # 按优先级排序

        logger.info(f"Request {request_id} added to queue with priority {priority}")

        return request_id

    def get_next(self) -> Optional[PriorityRequest]:
        """获取下一个待处理请求"""
        if not self.queue:
            return None

        return self.queue.pop(0)

    def start_processing(self, request_id: str) -> Optional[PriorityRequest]:
        """标记请求开始处理"""
        for i, req in enumerate(self.queue):
            if req.request_id == request_id:
                request = self.queue.pop(i)
                self.processing[request_id] = request
                return request
        return None

    def complete_request(self, request_id: str, result: Any) -> None:
        """标记请求完成"""
        if request_id in self.processing:
            del self.processing[request_id]
            self.completed[request_id] = {
                "result": result,
                "completedAt": time.time()
            }
            logger.info(f"Request {request_id} completed")

    def get_result(self, request_id: str) -> Optional[Any]:
        """获取请求结果"""
        if request_id in self.completed:
            return self.completed[request_id]["result"]
        return None

    def get_stats(self) -> Dict[str, Any]:
        """获取队列统计"""
        return {
            "queued": len(self.queue),
            "processing": len(self.processing),
            "completed": len(self.completed),
            "maxSize": self.max_size
        }


class UsageTracker:
    """使用追踪器"""

    def __init__(self):
        """初始化追踪器"""
        self.daily_usage: Dict[str, Dict[int, int]] = defaultdict(lambda: defaultdict(int))
        self.hourly_usage: Dict[str, Dict[int, int]] = defaultdict(lambda: defaultdict(int))

        # 按请求类型统计
        self.type_usage: Dict[str, int] = defaultdict(int)

        # 成本统计
        self.estimated_tokens: int = 0
        self.estimated_cost: float = 0.0

    def record_usage(self, user_id: int, request_type: str,
                     estimated_tokens: int = 0) -> None:
        """记录使用"""
        now = datetime.now()
        date_key = now.strftime("%Y-%m-%d")
        hour_key = now.strftime("%Y-%m-%d:%H")

        self.daily_usage[date_key][user_id] += 1
        self.hourly_usage[hour_key][user_id] += 1
        self.type_usage[request_type] += 1
        self.estimated_tokens += estimated_tokens

        # 估算成本（智谱AI约0.5元/1M tokens）
        self.estimated_cost = self.estimated_tokens * 0.5 / 1_000_000

    def get_daily_stats(self, date: Optional[str] = None) -> Dict[str, Any]:
        """获取每日统计"""
        if date is None:
            date = datetime.now().strftime("%Y-%m-%d")

        usage = self.daily_usage.get(date, {})

        return {
            "date": date,
            "totalRequests": sum(usage.values()),
            "uniqueUsers": len(usage),
            "topUsers": sorted(
                usage.items(),
                key=lambda x: x[1],
                reverse=True
            )[:10]
        }

    def get_hourly_stats(self, hours: int = 24) -> List[Dict[str, Any]]:
        """获取每小时统计"""
        now = datetime.now()
        stats = []

        for i in range(hours):
            hour_time = now - timedelta(hours=i)
            hour_key = hour_time.strftime("%Y-%m-%d:%H")
            usage = self.hourly_usage.get(hour_key, {})

            stats.append({
                "hour": hour_key,
                "totalRequests": sum(usage.values()),
                "uniqueUsers": len(usage)
            })

        return list(reversed(stats))

    def get_type_stats(self) -> Dict[str, int]:
        """获取类型统计"""
        return dict(self.type_usage)

    def get_cost_estimate(self) -> Dict[str, Any]:
        """获取成本估算"""
        return {
            "estimatedTokens": self.estimated_tokens,
            "estimatedCost": round(self.estimated_cost, 4),
            "currency": "CNY"
        }


class RateLimitOptimizer:
    """速率限制优化器"""

    def __init__(self):
        """初始化优化器"""
        self.cache = RequestCache(
            max_size=getattr(settings, 'CACHE_MAX_SIZE', 1000),
            default_ttl=getattr(settings, 'CACHE_DEFAULT_TTL', 3600)
        )
        self.rate_limiter = RateLimiter(
            default_limit=getattr(settings, 'RATE_LIMIT_DEFAULT', 100),
            default_window=getattr(settings, 'RATE_LIMIT_WINDOW', 60)
        )
        self.queue = PriorityRequestQueue(
            max_size=getattr(settings, 'QUEUE_MAX_SIZE', 500)
        )
        self.tracker = UsageTracker()

    async def process_request(self, user_id: int, request_type: str,
                              data: Dict[str, Any],
                              priority: int = 5,
                              use_cache: bool = True) -> Tuple[Optional[Any], Dict[str, Any]]:
        """
        处理请求（带缓存和速率限制）

        Returns:
            (结果, 元数据)
        """
        metadata = {
            "cached": False,
            "rateLimited": False,
            "queued": False
        }

        # 检查速率限制
        allowed, limit_info = self.rate_limiter.check_limit(user_id)
        if not allowed:
            metadata["rateLimited"] = True
            metadata["limitInfo"] = limit_info
            return None, metadata

        # 检查缓存
        if use_cache:
            cached_result = self.cache.get(request_type, data)
            if cached_result is not None:
                metadata["cached"] = True
                return cached_result, metadata

        # 添加到队列
        request_id = self.queue.add_request(user_id, request_type, data, priority)
        metadata["requestId"] = request_id
        metadata["queued"] = True

        # 返回None，表示需要异步处理
        return None, metadata

    def cache_result(self, request_type: str, data: Dict[str, Any],
                     result: Any, ttl: Optional[int] = None) -> None:
        """缓存结果"""
        self.cache.set(request_type, data, result, ttl)

    def record_usage(self, user_id: int, request_type: str,
                     estimated_tokens: int = 0) -> None:
        """记录使用"""
        self.tracker.record_usage(user_id, request_type, estimated_tokens)

    def get_stats(self) -> Dict[str, Any]:
        """获取优化统计"""
        return {
            "cache": self.cache.get_stats(),
            "queue": self.queue.get_stats(),
            "usage": {
                "daily": self.tracker.get_daily_stats(),
                "byType": self.tracker.get_type_stats(),
                "cost": self.tracker.get_cost_estimate()
            }
        }

    def cleanup(self) -> None:
        """清理过期数据"""
        # 清理过期缓存
        expired_keys = [
            k for k, v in self.cache.cache.items()
            if v.is_expired
        ]
        for key in expired_keys:
            del self.cache.cache[key]

        # 清理旧的完成记录（超过1小时）
        cutoff = time.time() - 3600
        expired_completed = [
            k for k, v in self.queue.completed.items()
            if v["completedAt"] < cutoff
        ]
        for key in expired_completed:
            del self.queue.completed[key]

        logger.info(f"Cleanup: removed {len(expired_keys)} cache entries, {len(expired_completed)} completed requests")


# 全局实例
rate_optimizer = RateLimitOptimizer()
