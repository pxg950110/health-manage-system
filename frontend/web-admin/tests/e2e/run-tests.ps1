# E2E测试快速运行脚本
# 使用方法: .\run-tests.ps1 [test-type]

param(
    [string]$TestType = "all"
)

Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "    E2E测试运行脚本" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host ""

switch ($TestType) {
    "smoke" {
        Write-Host "运行冒烟测试..." -ForegroundColor Yellow
        npx playwright test tests/e2e/smoke
    }
    "auth" {
        Write-Host "运行认证测试..." -ForegroundColor Yellow
        npx playwright test tests/e2e/auth
    }
    "chronic" {
        Write-Host "运行慢性病测试..." -ForegroundColor Yellow
        npx playwright test tests/e2e/chronic-disease
    }
    "forms" {
        Write-Host "运行表单验证测试..." -ForegroundColor Yellow
        npx playwright test tests/e2e/forms
    }
    "navigation" {
        Write-Host "运行导航测试..." -ForegroundColor Yellow
        npx playwright test tests/e2e/navigation
    }
    "report" {
        Write-Host "打开测试报告..." -ForegroundColor Yellow
        npx playwright show-report
    }
    default {
        Write-Host "运行所有E2E测试..." -ForegroundColor Yellow
        npx playwright test tests/e2e
    }
}

Write-Host ""
Write-Host "=====================================" -ForegroundColor Green
Write-Host "    测试完成" -ForegroundColor Green
Write-Host "=====================================" -ForegroundColor Green
