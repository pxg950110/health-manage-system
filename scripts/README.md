# Scripts Directory

This directory contains automation scripts for the health-manager-system project.

## 📋 Available Scripts

### Git Auto Push

Automatically check and push code changes to Git repository every 3 hours.

**Quick Start**:
```powershell
.\setup-git-auto-push-task.ps1
```

**Documentation**: [README-GIT-AUTO-PUSH.md](README-GIT-AUTO-PUSH.md)

**Files**:
- `git-auto-push.js` - Core script
- `setup-git-auto-push-task.ps1` - Create scheduled task
- `run-git-push-manual.ps1` - Manual run
- `manage-git-push-task.ps1` - Manage task
- `test-git-push-task.ps1` - Test task

---

## 🚀 Usage

### 1. Setup Git Auto Push
```powershell
.\setup-git-auto-push-task.ps1
```

### 2. Test the Task
```powershell
.\test-git-push-task.ps1
```

### 3. Manual Run
```powershell
.\run-git-push-manual.ps1
```

### 4. Manage Task
```powershell
.\manage-git-push-task.ps1
```

---

## 📁 File Structure

```
scripts/
├── git-auto-push.js           # Core script
├── setup-git-auto-push-task.ps1    # Setup
├── run-git-push-manual.ps1    # Manual run
├── manage-git-push-task.ps1   # Management
├── test-git-push-task.ps1     # Testing
├── README-GIT-AUTO-PUSH.md    # Documentation
├── QUICK-REFERENCE.md         # Quick reference
├── DEPLOYMENT-REPORT.md       # Deployment report
└── README.md                  # This file
```

---

## 📊 Status

- **Git Auto Push**: ✅ Running (Every 3 hours)
- **Next Run**: 2026-03-01 21:15:38
- **Logs**: `E:\appData\health-manager-system\logs\git-auto-push.log`

---

## 🔗 Related

- [Project Documentation](../docs/)
- [Task Progress](../docs/tasks/)
- [Deployment Guide](../docs/DEPLOYMENT.md)

---

*Last Updated: 2026-03-01*
