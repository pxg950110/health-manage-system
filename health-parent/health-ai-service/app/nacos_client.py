"""
Nacos服务注册客户端（使用HTTP API）
"""
import logging
import asyncio
import aiohttp
from typing import Optional
from app.config import settings


logger = logging.getLogger(__name__)


class NacosServiceRegistry:
    """Nacos服务注册器（HTTP API版本）"""

    def __init__(self):
        self.nacos_url = f"http://{settings.NACOS_SERVER_ADDRESSES}/nacos"
        self.service_name = settings.APP_NAME
        self.service_ip = "127.0.0.1"
        self.service_port = settings.PORT
        self.namespace_id = settings.NACOS_NAMESPACE
        self.group_name = settings.NACOS_GROUP
        self.username = settings.NACOS_USERNAME
        self.password = settings.NACOS_PASSWORD
        self.session: Optional[aiohttp.ClientSession] = None
        self.access_token: Optional[str] = None

    async def _get_session(self):
        """获取HTTP会话"""
        if self.session is None or self.session.closed:
            self.session = aiohttp.ClientSession()
        return self.session

    async def _login(self):
        """登录获取accessToken"""
        try:
            session = await self._get_session()
            url = f"{self.nacos_url}/v1/auth/login"
            data = {
                "username": self.username,
                "password": self.password
            }

            async with session.post(url, data=data) as response:
                if response.status == 200:
                    result = await response.json()
                    self.access_token = result.get("accessToken")
                    logger.info("Nacos login successful")
                    return True
                else:
                    error_text = await response.text()
                    logger.error(f"Nacos login failed: {response.status} - {error_text}")
                    return False
        except Exception as e:
            logger.error(f"Nacos login error: {e}")
            return False

    async def register(self):
        """注册服务到Nacos"""
        try:
            # 先登录获取token
            if not await self._login():
                logger.error("Failed to login to Nacos, skipping registration")
                return False

            session = await self._get_session()
            url = f"{self.nacos_url}/v1/ns/instance"
            params = {
                "serviceName": self.service_name,
                "ip": self.service_ip,
                "port": self.service_port,
                "namespaceId": self.namespace_id,
                "groupName": self.group_name,
                "weight": 1.0,
                "ephemeral": "true",
                "healthy": "true",
                "accessToken": self.access_token
            }

            async with session.post(url, params=params) as response:
                if response.status == 200:
                    logger.info(
                        f"Service registered to Nacos: {self.service_name} "
                        f"at {self.service_ip}:{self.service_port} "
                        f"[namespace={self.namespace_id}, group={self.group_name}]"
                    )
                    return True
                else:
                    error_text = await response.text()
                    logger.error(f"Failed to register service: {response.status} - {error_text}")
                    return False
        except Exception as e:
            logger.error(f"Failed to register service to Nacos: {e}")
            return False

    async def deregister(self):
        """从Nacos注销服务"""
        try:
            session = await self._get_session()
            url = f"{self.nacos_url}/v1/ns/instance"
            params = {
                "serviceName": self.service_name,
                "ip": self.service_ip,
                "port": self.service_port,
                "namespaceId": self.namespace_id,
                "groupName": self.group_name,
                "accessToken": self.access_token
            }

            async with session.delete(url, params=params) as response:
                if response.status == 200:
                    logger.info(f"Service deregistered from Nacos: {self.service_name}")
                else:
                    error_text = await response.text()
                    logger.warning(f"Failed to deregister service: {response.status} - {error_text}")
        except Exception as e:
            logger.error(f"Failed to deregister service from Nacos: {e}")

    async def close(self):
        """关闭会话"""
        if self.session and not self.session.closed:
            await self.session.close()


nacos_registry = NacosServiceRegistry()
