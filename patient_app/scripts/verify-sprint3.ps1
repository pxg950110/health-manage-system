# Sprint 3 文件验证脚本

$baseDir = "E:\appData\health-manager-system\patient_app\lib"

$requiredFiles = @(
    # Models
    "features\appointment\models\hospital.dart",
    "features\appointment\models\department.dart",
    "features\appointment\models\doctor.dart",
    "features\appointment\models\doctor_schedule.dart",
    "features\appointment\models\appointment.dart",
    "features\appointment\models\create_appointment_request.dart",
    "features\appointment\models\appointment_state.dart",
    
    # APIs
    "core\network\api\hospital_api.dart",
    "core\network\api\department_api.dart",
    "core\network\api\doctor_api.dart",
    "core\network\api\appointment_api.dart",
    
    # Providers
    "features\appointment\providers\hospital_provider.dart",
    "features\appointment\providers\department_provider.dart",
    "features\appointment\providers\doctor_provider.dart",
    "features\appointment\providers\appointment_provider.dart",
    
    # Screens
    "features\appointment\screens\hospital_list_screen.dart",
    "features\appointment\screens\department_list_screen.dart",
    "features\appointment\screens\doctor_list_screen.dart",
    "features\appointment\screens\doctor_detail_screen.dart",
    "features\appointment\screens\appointment_confirm_screen.dart",
    "features\appointment\screens\appointment_list_screen.dart",
    
    # Widgets
    "shared\widgets\cards\hospital_card.dart",
    "shared\widgets\cards\department_card.dart",
    "shared\widgets\cards\doctor_card.dart",
    "shared\widgets\cards\appointment_card.dart",
    "shared\widgets\inputs\search_bar.dart",
    "features\appointment\widgets\schedule_calendar.dart",
    "features\appointment\widgets\time_slot_picker.dart",
    
    # Infrastructure
    "core\network\dio_client.dart"
)

$missingFiles = @()
$existingFiles = @()

foreach ($file in $requiredFiles) {
    $fullPath = Join-Path $baseDir $file
    if (Test-Path $fullPath) {
        $existingFiles += $file
        Write-Host "✅ $file" -ForegroundColor Green
    } else {
        $missingFiles += $file
        Write-Host "❌ $file" -ForegroundColor Red
    }
}

Write-Host "`n========== Verification Result ==========" -ForegroundColor Cyan
Write-Host "Files created: $($existingFiles.Count)/$($requiredFiles.Count)" -ForegroundColor Green

if ($missingFiles.Count -gt 0) {
    Write-Host "`nMissing files:" -ForegroundColor Red
    $missingFiles | ForEach-Object { Write-Host "  - $_" -ForegroundColor Red }
    exit 1
} else {
    Write-Host "`nAll files verified successfully!" -ForegroundColor Green
    exit 0
}
