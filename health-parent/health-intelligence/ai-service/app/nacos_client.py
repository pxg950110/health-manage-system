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
        self._heartbeat_task: Optional[asyncio.Task] = None
        self._running = False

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
                    # 启动心跳
                    await self._start_heartbeat()
                    return True
                else:
                    error_text = await response.text()
                    logger.error(f"Failed to register service: {response.status} - {error_text}")
                    return False
        except Exception as e:
            logger.error(f"Failed to register service to Nacos: {e}")
            return False

    async def _heartbeat(self):
        """发送心跳保持实例健康"""
        while self._running:
            try:
                await asyncio.sleep(5)  # 每5秒发送一次心跳

                if not self.access_token:
                    # token失效，重新登录
                    if not await self._login():
                        logger.warning("Failed to re-login to Nacos, stopping heartbeat")
                        break

                session = await self._get_session()
                url = f"{self.nacos_url}/v1/ns/instance/beat"
                params = {
                    "serviceName": self.service_name,
                    "ip": self.service_ip,
                    "port": self.service_port,
                    "namespaceId": self.namespace_id,
                    "groupName": self.group_name,
                    "ephemeral": "true",
                    "beat": '{"cluster":"DEFAULT","ip":"' + self.service_ip + '","port":' + str(self.service_port) + '","weight":1.0,"healthy":true,"instanceId":"' + self.service_ip + '#' + self.service_name + ':' + str(self.service_port) + '"}',
                    "accessToken": self.access_token
                }

                async with session.put(url, params=params) as response:
                    if response.status == 200:
                        result = await response.json()
                        logger.debug(f"Heartbeat sent to Nacos: {result}")
                    else:
                        logger.warning(f"Heartbeat failed: {response.status}")

            except asyncio.CancelledError:
                logger.info("Heartbeat task cancelled")
                break
            except Exception as e:
                logger.error(f"Heartbeat error: {e}")
                # 如果心跳失败，尝试重新注册
                try:
                    await self.register()
                except Exception:
                    pass

    async def _start_heartbeat(self):
        """启动心跳任务"""
        if self._heartbeat_task is None or self._heartbeat_task.done():
            self._running = True
            self._heartbeat_task = asyncio.create_task(self._heartbeat())
            logger.info("Heartbeat task started")

    async def _stop_heartbeat(self):
        """停止心跳任务"""
        self._running = False
        if self._heartbeat_task and not self._heartbeat_task.done():
            self._heartbeat_task.cancel()
            try:
                await self._heartbeat_task
            except asyncio.CancelledError:
                pass
            logger.info("Heartbeat task stopped")

    async def deregister(self):
        """从Nacos注销服务"""
        # 先停止心跳
        await self._stop_heartbeat()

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
