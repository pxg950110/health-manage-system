# 前端测试报告

**测试时间:** 2026/3/4 23:45:59  
**测试地址:** http://localhost:3004  
**测试账号:** admin  
**发现问题:** 60 个

---

## 📊 问题统计

| 严重程度 | 数量 |
|---------|------|
| 🔴 Critical | 3 |
| 🟠 High | 47 |
| 🟡 Medium | 10 |
| 🟢 Low | 0 |

---

## 🔴 Critical 问题 (3)

### 1. HTTP 304: Not Modified
- **页面:** Login-登录页
- **类别:** network
- **时间:** 2026-03-04T15:44:59.071Z

### 2. 访问失败: page.waitForTimeout is not a function
- **页面:** Login-登录页
- **类别:** navigation
- **时间:** 2026-03-04T15:45:00.128Z

### 3. 访问失败: page.waitForTimeout is not a function
- **页面:** Register-注册页
- **类别:** navigation
- **时间:** 2026-03-04T15:45:04.310Z

---

## 🟠 High 问题 (47)

### 1. Console error: Failed to load resource: the server responded with a status of 404 (Not Found)
- **页面:** http://localhost:3004/login
- **类别:** console

### 2. Console error: Failed to load resource: the server responded with a status of 503 (Service Unavailable)
- **页面:** http://localhost:3004/
- **类别:** console

### 3. Console error: Failed to load resource: the server responded with a status of 503 (Service Unavailable)
- **页面:** http://localhost:3004/
- **类别:** console

### 4. Console error: Failed to load resource: the server responded with a status of 503 (Service Unavailable)
- **页面:** http://localhost:3004/
- **类别:** console

### 5. Console error: Failed to load resource: the server responded with a status of 503 (Service Unavailable)
- **页面:** http://localhost:3004/
- **类别:** console

### 6. Console error: Failed to load resource: the server responded with a status of 503 (Service Unavailable)
- **页面:** http://localhost:3004/patient
- **类别:** console

### 7. Console error: [TRACE 03fe3af17cc21000] Error: GET /management/patients/search [object Object]
- **页面:** http://localhost:3004/patient
- **类别:** console

### 8. Console error: Failed to load patients: AxiosError: Request failed with status code 503
- **页面:** http://localhost:3004/patient
- **类别:** console

### 9. Console error: Failed to load resource: the server responded with a status of 503 (Service Unavailable)
- **页面:** http://localhost:3004/patient
- **类别:** console

### 10. Console error: [TRACE 03fe3af17d021000] Error: GET /management/patients/statistics [object Object]
- **页面:** http://localhost:3004/patient
- **类别:** console

### 11. Console error: Failed to load statistics: AxiosError: Request failed with status code 503
- **页面:** http://localhost:3004/patient
- **类别:** console

### 12. Console error: Failed to load resource: the server responded with a status of 503 (Service Unavailable)
- **页面:** http://localhost:3004/chronic
- **类别:** console

### 13. Console error: Failed to load chronic diseases: AxiosError: Request failed with status code 503
- **页面:** http://localhost:3004/chronic
- **类别:** console

### 14. Console error: Failed to load resource: the server responded with a status of 503 (Service Unavailable)
- **页面:** http://localhost:3004/chronic
- **类别:** console

### 15. Console error: Failed to load statistics: AxiosError: Request failed with status code 503
- **页面:** http://localhost:3004/chronic
- **类别:** console

### 16. Console error: Failed to load resource: the server responded with a status of 503 (Service Unavailable)
- **页面:** http://localhost:3004/chronic
- **类别:** console

### 17. Console error: Failed to load categories: AxiosError: Request failed with status code 503
- **页面:** http://localhost:3004/chronic
- **类别:** console

### 18. Console error: Failed to load resource: the server responded with a status of 503 (Service Unavailable)
- **页面:** http://localhost:3004/chronic
- **类别:** console

### 19. Console error: Failed to load disease types: AxiosError: Request failed with status code 503
- **页面:** http://localhost:3004/chronic
- **类别:** console

### 20. Console error: Failed to load resource: the server responded with a status of 503 (Service Unavailable)
- **页面:** http://localhost:3004/followup
- **类别:** console

### 21. Console error: Failed to load follow-ups: AxiosError: Request failed with status code 503
- **页面:** http://localhost:3004/followup
- **类别:** console

### 22. Console error: Failed to load resource: the server responded with a status of 503 (Service Unavailable)
- **页面:** http://localhost:3004/followup
- **类别:** console

### 23. Console error: Failed to load statistics: AxiosError: Request failed with status code 503
- **页面:** http://localhost:3004/followup
- **类别:** console

### 24. Console error: Failed to load disease types: [object Object]
- **页面:** http://localhost:3004/questionnaire
- **类别:** console

### 25. Console error: Failed to load resource: the server responded with a status of 404 (Not Found)
- **页面:** http://localhost:3004/questionnaire
- **类别:** console

### 26. Console error: Failed to load fills: AxiosError: Request failed with status code 404
- **页面:** http://localhost:3004/questionnaire
- **类别:** console

### 27. Console error: Failed to load resource: the server responded with a status of 500 (Internal Server Error)
- **页面:** http://localhost:3004/questionnaire
- **类别:** console

### 28. Console error: Failed to load categories: AxiosError: Request failed with status code 500
- **页面:** http://localhost:3004/questionnaire
- **类别:** console

### 29. Console error: Failed to load resource: the server responded with a status of 500 (Internal Server Error)
- **页面:** http://localhost:3004/questionnaire
- **类别:** console

### 30. Console error: Failed to load templates: AxiosError: Request failed with status code 500
- **页面:** http://localhost:3004/questionnaire
- **类别:** console

### 31. Console error: Failed to load resource: the server responded with a status of 500 (Internal Server Error)
- **页面:** http://localhost:3004/questionnaire
- **类别:** console

### 32. Console error: Failed to load statistics: AxiosError: Request failed with status code 500
- **页面:** http://localhost:3004/questionnaire
- **类别:** console

### 33. Console error: Failed to load resource: the server responded with a status of 404 (Not Found)
- **页面:** http://localhost:3004/gamification
- **类别:** console

### 34. Console error: [TRACE 03fe3afed8421000] Error: GET /gamification/points [object Object]
- **页面:** http://localhost:3004/gamification
- **类别:** console

### 35. Console error: Failed to load user data: AxiosError: Request failed with status code 404
- **页面:** http://localhost:3004/gamification
- **类别:** console

### 36. Console error: Failed to load resource: the server responded with a status of 404 (Not Found)
- **页面:** http://localhost:3004/cdr
- **类别:** console

### 37. Console error: Failed to load resource: the server responded with a status of 503 (Service Unavailable)
- **页面:** http://localhost:3004/settings/terminology
- **类别:** console

### 38. Console error: Failed to load resource: the server responded with a status of 503 (Service Unavailable)
- **页面:** http://localhost:3004/settings/terminology
- **类别:** console

### 39. Console error: Failed to load resource: the server responded with a status of 404 (Not Found)
- **页面:** http://localhost:3004/settings/tag-management
- **类别:** console

### 40. Console error: Failed to load resource: the server responded with a status of 404 (Not Found)
- **页面:** http://localhost:3004/settings/tag-management
- **类别:** console

### 41. Console error: Failed to load resource: the server responded with a status of 404 (Not Found)
- **页面:** http://localhost:3004/settings/department-management
- **类别:** console

### 42. Console error: Failed to load resource: the server responded with a status of 404 (Not Found)
- **页面:** http://localhost:3004/settings/staff-management
- **类别:** console

### 43. Console error: Failed to load resource: the server responded with a status of 404 (Not Found)
- **页面:** http://localhost:3004/settings/staff-management
- **类别:** console

### 44. Console error: Failed to load resource: the server responded with a status of 404 (Not Found)
- **页面:** http://localhost:3004/settings/diagnosis-dictionary
- **类别:** console

### 45. Console error: Failed to load resource: the server responded with a status of 404 (Not Found)
- **页面:** http://localhost:3004/settings/operation-dictionary
- **类别:** console

### 46. Console error: Failed to load resource: the server responded with a status of 404 (Not Found)
- **页面:** http://localhost:3004/settings/empi-management
- **类别:** console

### 47. Console error: Failed to load resource: the server responded with a status of 404 (Not Found)
- **页面:** http://localhost:3004/settings/statistics
- **类别:** console

---

## 🟡 Medium 问题 (10)

1. **Patient-患者管理**: 错误提示: Unable to find instance for health-management-service
2. **Patient-患者管理**: 错误提示: Unable to find instance for health-management-service
3. **Gamification-激励系统**: 错误提示: 请求的资源不存在
4. **Settings-TagManagement**: 错误提示: common.loadFailed
5. **Settings-Department**: 错误提示: common.loadFailed
6. **Settings-Staff**: 错误提示: common.loadFailed
7. **Settings-Diagnosis**: 错误提示: common.loadFailed
8. **Settings-Operation**: 错误提示: common.loadFailed
9. **Settings-EMPI**: 错误提示: common.loadFailed
10. **Settings-Statistics**: 错误提示: common.loadFailed


---

## 📝 待解决问题清单

- [ ] [HIGH] http://localhost:3004/login: Console error: Failed to load resource: the server responded with a status of 404 (Not Found)
- [ ] [HIGH] http://localhost:3004/: Console error: Failed to load resource: the server responded with a status of 503 (Service Unavailable)
- [ ] [HIGH] http://localhost:3004/: Console error: Failed to load resource: the server responded with a status of 503 (Service Unavailable)
- [ ] [CRITICAL] Login-登录页: HTTP 304: Not Modified
- [ ] [CRITICAL] Login-登录页: 访问失败: page.waitForTimeout is not a function
- [ ] [HIGH] http://localhost:3004/: Console error: Failed to load resource: the server responded with a status of 503 (Service Unavailable)
- [ ] [CRITICAL] Register-注册页: 访问失败: page.waitForTimeout is not a function
- [ ] [HIGH] http://localhost:3004/: Console error: Failed to load resource: the server responded with a status of 503 (Service Unavailable)
- [ ] [HIGH] http://localhost:3004/patient: Console error: Failed to load resource: the server responded with a status of 503 (Service Unavailable)
- [ ] [HIGH] http://localhost:3004/patient: Console error: [TRACE 03fe3af17cc21000] Error: GET /management/patients/search [object Object]
- [ ] [HIGH] http://localhost:3004/patient: Console error: Failed to load patients: AxiosError: Request failed with status code 503
- [ ] [HIGH] http://localhost:3004/patient: Console error: Failed to load resource: the server responded with a status of 503 (Service Unavailable)
- [ ] [HIGH] http://localhost:3004/patient: Console error: [TRACE 03fe3af17d021000] Error: GET /management/patients/statistics [object Object]
- [ ] [HIGH] http://localhost:3004/patient: Console error: Failed to load statistics: AxiosError: Request failed with status code 503
- [ ] [MEDIUM] Patient-患者管理: 错误提示: Unable to find instance for health-management-service
- [ ] [MEDIUM] Patient-患者管理: 错误提示: Unable to find instance for health-management-service
- [ ] [HIGH] http://localhost:3004/chronic: Console error: Failed to load resource: the server responded with a status of 503 (Service Unavailable)
- [ ] [HIGH] http://localhost:3004/chronic: Console error: Failed to load chronic diseases: AxiosError: Request failed with status code 503
- [ ] [HIGH] http://localhost:3004/chronic: Console error: Failed to load resource: the server responded with a status of 503 (Service Unavailable)
- [ ] [HIGH] http://localhost:3004/chronic: Console error: Failed to load statistics: AxiosError: Request failed with status code 503
- [ ] [HIGH] http://localhost:3004/chronic: Console error: Failed to load resource: the server responded with a status of 503 (Service Unavailable)
- [ ] [HIGH] http://localhost:3004/chronic: Console error: Failed to load categories: AxiosError: Request failed with status code 503
- [ ] [HIGH] http://localhost:3004/chronic: Console error: Failed to load resource: the server responded with a status of 503 (Service Unavailable)
- [ ] [HIGH] http://localhost:3004/chronic: Console error: Failed to load disease types: AxiosError: Request failed with status code 503
- [ ] [HIGH] http://localhost:3004/followup: Console error: Failed to load resource: the server responded with a status of 503 (Service Unavailable)
- [ ] [HIGH] http://localhost:3004/followup: Console error: Failed to load follow-ups: AxiosError: Request failed with status code 503
- [ ] [HIGH] http://localhost:3004/followup: Console error: Failed to load resource: the server responded with a status of 503 (Service Unavailable)
- [ ] [HIGH] http://localhost:3004/followup: Console error: Failed to load statistics: AxiosError: Request failed with status code 503
- [ ] [HIGH] http://localhost:3004/questionnaire: Console error: Failed to load disease types: [object Object]
- [ ] [HIGH] http://localhost:3004/questionnaire: Console error: Failed to load resource: the server responded with a status of 404 (Not Found)
- [ ] [HIGH] http://localhost:3004/questionnaire: Console error: Failed to load fills: AxiosError: Request failed with status code 404
- [ ] [HIGH] http://localhost:3004/questionnaire: Console error: Failed to load resource: the server responded with a status of 500 (Internal Server Error)
- [ ] [HIGH] http://localhost:3004/questionnaire: Console error: Failed to load categories: AxiosError: Request failed with status code 500
- [ ] [HIGH] http://localhost:3004/questionnaire: Console error: Failed to load resource: the server responded with a status of 500 (Internal Server Error)
- [ ] [HIGH] http://localhost:3004/questionnaire: Console error: Failed to load templates: AxiosError: Request failed with status code 500
- [ ] [HIGH] http://localhost:3004/questionnaire: Console error: Failed to load resource: the server responded with a status of 500 (Internal Server Error)
- [ ] [HIGH] http://localhost:3004/questionnaire: Console error: Failed to load statistics: AxiosError: Request failed with status code 500
- [ ] [HIGH] http://localhost:3004/gamification: Console error: Failed to load resource: the server responded with a status of 404 (Not Found)
- [ ] [HIGH] http://localhost:3004/gamification: Console error: [TRACE 03fe3afed8421000] Error: GET /gamification/points [object Object]
- [ ] [HIGH] http://localhost:3004/gamification: Console error: Failed to load user data: AxiosError: Request failed with status code 404
- [ ] [MEDIUM] Gamification-激励系统: 错误提示: 请求的资源不存在
- [ ] [HIGH] http://localhost:3004/cdr: Console error: Failed to load resource: the server responded with a status of 404 (Not Found)
- [ ] [HIGH] http://localhost:3004/settings/terminology: Console error: Failed to load resource: the server responded with a status of 503 (Service Unavailable)
- [ ] [HIGH] http://localhost:3004/settings/terminology: Console error: Failed to load resource: the server responded with a status of 503 (Service Unavailable)
- [ ] [HIGH] http://localhost:3004/settings/tag-management: Console error: Failed to load resource: the server responded with a status of 404 (Not Found)
- [ ] [HIGH] http://localhost:3004/settings/tag-management: Console error: Failed to load resource: the server responded with a status of 404 (Not Found)
- [ ] [MEDIUM] Settings-TagManagement: 错误提示: common.loadFailed
- [ ] [HIGH] http://localhost:3004/settings/department-management: Console error: Failed to load resource: the server responded with a status of 404 (Not Found)
- [ ] [MEDIUM] Settings-Department: 错误提示: common.loadFailed
- [ ] [HIGH] http://localhost:3004/settings/staff-management: Console error: Failed to load resource: the server responded with a status of 404 (Not Found)
- [ ] [HIGH] http://localhost:3004/settings/staff-management: Console error: Failed to load resource: the server responded with a status of 404 (Not Found)
- [ ] [MEDIUM] Settings-Staff: 错误提示: common.loadFailed
- [ ] [HIGH] http://localhost:3004/settings/diagnosis-dictionary: Console error: Failed to load resource: the server responded with a status of 404 (Not Found)
- [ ] [MEDIUM] Settings-Diagnosis: 错误提示: common.loadFailed
- [ ] [HIGH] http://localhost:3004/settings/operation-dictionary: Console error: Failed to load resource: the server responded with a status of 404 (Not Found)
- [ ] [MEDIUM] Settings-Operation: 错误提示: common.loadFailed
- [ ] [HIGH] http://localhost:3004/settings/empi-management: Console error: Failed to load resource: the server responded with a status of 404 (Not Found)
- [ ] [MEDIUM] Settings-EMPI: 错误提示: common.loadFailed
- [ ] [HIGH] http://localhost:3004/settings/statistics: Console error: Failed to load resource: the server responded with a status of 404 (Not Found)
- [ ] [MEDIUM] Settings-Statistics: 错误提示: common.loadFailed


---

*报告由自动化测试脚本生成*
