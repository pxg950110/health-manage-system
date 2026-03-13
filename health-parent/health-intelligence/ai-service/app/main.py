"""
AI服务主应用
"""
import logging
import sys
from contextlib import asynccontextmanager
from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from pythonjsonlogger import jsonlogger

from app.config import settings
from app.api import analysis, conversation, prompt_optimize, rate_limit, smart_search, model_inference
from app.nacos_client import nacos_registry


# 配置日志
def setup_logging():
    """设置日志"""
    log_handler = logging.StreamHandler(sys.stdout)
    formatter = jsonlogger.JsonFormatter(
        '%(asctime)s %(name)s %(levelname)s %(message)s'
    )
    log_handler.setFormatter(formatter)

    root_logger = logging.getLogger()
    root_logger.setLevel(logging.INFO if not settings.DEBUG else logging.DEBUG)
    root_logger.addHandler(log_handler)


@asynccontextmanager
async def lifespan(app: FastAPI):
    """应用生命周期管理"""
    # 启动
    setup_logging()
    logging.info(f"Starting {settings.APP_NAME} v{settings.APP_VERSION}")
    
    # 注册到Nacos
    if settings.ENABLE_NACOS:
        await nacos_registry.register()
    
    yield
    
    # 关闭
    logging.info(f"Shutting down {settings.APP_NAME}")
    
    # 从Nacos注销
    if settings.ENABLE_NACOS:
        await nacos_registry.deregister()
        await nacos_registry.close()


# 创建FastAPI应用
app = FastAPI(
    title=settings.APP_NAME,
    version=settings.APP_VERSION,
    description="Health Management System AI Service",
    lifespan=lifespan
)

# CORS配置
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# 注册路由
app.include_router(analysis.router)
app.include_router(conversation.router)
app.include_router(prompt_optimize.router)
app.include_router(rate_limit.router)
app.include_router(rate_limit.user_router)
app.include_router(smart_search.router)
app.include_router(model_inference.router)


@app.get("/")
async def root():
    """根路径"""
    return {
        "service": settings.APP_NAME,
        "version": settings.APP_VERSION,
        "status": "running"
    }


@app.get("/health")
async def health():
    """健康检查"""
    return {
        "status": "healthy",
        "service": settings.APP_NAME,
        "version": settings.APP_VERSION
    }


if __name__ == "__main__":
    import uvicorn

    uvicorn.run(
        "app.main:app",
        host=settings.HOST,
        port=settings.PORT,
        reload=settings.DEBUG,
        log_config=None
    )
