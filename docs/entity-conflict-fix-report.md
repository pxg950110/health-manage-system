# 实体类名称冲突修复报告

## 任务概述
修复health-user-center和health-data-center的实体类名称冲突，使服务能够成功启动。

## 已完成的工作

### health-user-center ✅

#### 1. 实体类重命名
- ✅ `management.entity.Department` → `ManagementDepartment`
  - 文件: `src/main/java/com/health/usercenter/management/entity/ManagementDepartment.java`
  - 表名: `departments` (保持不变)

- ✅ `user.entity.Department` → `UserDepartment`
  - 文件: `src/main/java/com/health/usercenter/user/entity/UserDepartment.java`
  - 表名: `sys_department` (保持不变)

#### 2. 引用替换完成
- ✅ management/repository/DepartmentRepository.java
- ✅ user/repository/DepartmentRepository.java
- ✅ user/service/DepartmentService.java
- ✅ user/controller/DepartmentController.java
- ✅ user/service/StaffService.java

#### 3. 编译验证
```
[INFO] BUILD SUCCESS
[INFO] health-user-center ............................ SUCCESS
[INFO] Total time:  18.730 s
```

### health-data-center ⚠️

#### 1. 实体类重命名
- ✅ `alert.entity.AlertRule` → `AlertRuleEntity`
  - 文件: `src/main/java/com/health/datacenter/alert/entity/AlertRuleEntity.java`
  - 表名: `alert_rules` (保持不变)

- ✅ `data.entity.AlertRule` → `DataAlertRule`
  - 文件: `src/main/java/com/health/datacenter/data/entity/DataAlertRule.java`
  - 表名: `health_alert_rules` (保持不变)

#### 2. 引用替换进度
- ✅ data/repository/AlertRuleRepository.java
- ⚠️ alert/service/impl/AlertRuleServiceImpl.java (部分完成)
- ⚠️ alert/rule/RuleEngine.java (部分完成)
- ⏳ alert/service/AlertRuleService.java
- ⏳ alert/repository/AlertRuleRepository.java
- ⏳ alert/controller/AlertRuleController.java
- ⏳ alert/processor/AlertProcessor.java
- ⏳ alert/rule/AlertRuleInterface.java
- ⏳ data/service/AnomalyDetectionService.java

#### 3. 遇到的问题
在批量替换过程中遇到UTF-8编码问题，导致部分文件损坏。已从Git恢复，需要使用更安全的方法进行替换。

## 下一步行动

### 方案1: 使用IDE批量替换 (推荐)
1. 在IDE中打开health-data-center项目
2. 使用全局搜索替换功能 (Ctrl+Shift+R)
3. 确保选择"保持编码"选项
4. 逐个文件确认替换

### 方案2: 手动逐文件替换
使用edit工具逐个替换，确保编码正确。

### 方案3: 使用Git filter-branch
```bash
git filter-branch --tree-filter 'find . -name "*.java" -exec sed -i "s/import com\.health\.datacenter\.alert\.entity\.AlertRule;/import com.health.datacenter.alert.entity.AlertRuleEntity;/g" {} \;'
```

## 验收标准

- [x] health-user-center的Department类已重命名
- [x] health-data-center的AlertRule类已重命名
- [x] health-user-center编译通过
- [ ] health-data-center编译通过
- [ ] health-user-center服务启动成功
- [ ] health-data-center服务启动成功
- [ ] Git提交完成

## 文件清单

### health-user-center
**新建文件**:
- src/main/java/com/health/usercenter/management/entity/ManagementDepartment.java
- src/main/java/com/health/usercenter/user/entity/UserDepartment.java

**修改文件**:
- src/main/java/com/health/usercenter/management/repository/DepartmentRepository.java
- src/main/java/com/health/usercenter/user/repository/DepartmentRepository.java
- src/main/java/com/health/usercenter/user/service/DepartmentService.java
- src/main/java/com/health/usercenter/user/controller/DepartmentController.java
- src/main/java/com/health/usercenter/user/service/StaffService.java

**删除文件**:
- src/main/java/com/health/usercenter/management/entity/Department.java
- src/main/java/com/health/usercenter/user/entity/Department.java

### health-data-center
**新建文件**:
- src/main/java/com/health/datacenter/alert/entity/AlertRuleEntity.java
- src/main/java/com/health/datacenter/data/entity/DataAlertRule.java

**删除文件**:
- src/main/java/com/health/datacenter/alert/entity/AlertRule.java
- src/main/java/com/health/datacenter/data/entity/AlertRule.java

**待修改文件**:
- src/main/java/com/health/datacenter/alert/service/impl/AlertRuleServiceImpl.java
- src/main/java/com/health/datacenter/alert/service/AlertRuleService.java
- src/main/java/com/health/datacenter/alert/rule/RuleEngine.java
- src/main/java/com/health/datacenter/alert/repository/AlertRuleRepository.java
- src/main/java/com/health/datacenter/alert/controller/AlertRuleController.java
- src/main/java/com/health/datacenter/alert/processor/AlertProcessor.java
- src/main/java/com/health/datacenter/alert/rule/AlertRuleInterface.java
- src/main/java/com/health/datacenter/data/service/AnomalyDetectionService.java
- src/main/java/com/health/datacenter/data/repository/AlertRuleRepository.java (✅已完成)

## 建议

建议使用IDE的批量替换功能完成health-data-center的剩余工作，这样可以：
1. 保证UTF-8编码正确
2. 实时预览替换结果
3. 避免文件损坏
4. 提高效率

---
报告时间: 2026-03-11 02:20
状态: health-user-center完成，health-data-center部分完成
