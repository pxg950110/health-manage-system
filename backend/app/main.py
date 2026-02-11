from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from .core.config import settings
from .core.database import Base, engine
from .api import auth, questionnaires, health_records, ai_analysis

app = FastAPI(
    title=settings.PROJECT_NAME,
    version="1.0.0",
    description="AI-powered Health Management System"
)

# Configure CORS
app.add_middleware(
    CORSMiddleware,
    allow_origins=settings.BACKEND_CORS_ORIGINS,
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


@app.get("/")
async def root():
    return {
        "message": "Health Management System API",
        "version": "1.0.0",
        "docs": "/docs",
        "database": settings.DATABASE_URL
    }


@app.get("/health")
async def health_check():
    return {"status": "healthy"}


@app.on_event("startup")
async def startup_event():
    """Create database tables on startup."""
    try:
        Base.metadata.create_all(bind=engine)
        print("Database tables created successfully!")
    except Exception as e:
        print(f"Warning: Could not connect to database: {e}")
        print("Please ensure PostgreSQL is running and create 'health_db' database")


# Include routers
app.include_router(auth.router, prefix=f"{settings.API_V1_STR}/auth", tags=["Authentication"])
app.include_router(questionnaires.router, prefix=f"{settings.API_V1_STR}/questionnaires", tags=["Questionnaires"])
app.include_router(health_records.router, prefix=f"{settings.API_V1_STR}/health-records", tags=["Health Records"])
app.include_router(ai_analysis.router, prefix=f"{settings.API_V1_STR}/ai", tags=["AI Analysis"])
