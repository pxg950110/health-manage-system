@echo off
cd /d F:\python\health-management-system

echo Starting Docker services...
docker-compose up -d

echo.
echo Services are starting...
echo.
echo Service URLs:
echo   Frontend:        http://localhost
echo   API Gateway:     http://localhost:8080
echo   Nacos Console:   http://127.0.0.1:30848/nacos
echo.
echo To view logs: docker-compose logs -f
echo To stop services: docker-compose down
echo.
pause
