# 阶段3集成测试 - 需要修复的问题清单

**生成时间**: 2026-03-11 01:46  
**优先级**: P0 (必须立即修复)

---

## 🔴 实体类名称冲突

### 问题1: health-user-center - Department 实体冲突

**冲突文件**:
1. `E:\appData\health-manager-system\health-parent\health-user-center\src\main\java\com\health\usercenter\management\entity\Department.java`
2. `E:\appData\health-manager-system\health-parent\health-user-center\src\main\java\com\health\usercenter\user\entity\Department.java`

**错误信息**:
```
Entity classes [com.health.usercenter.management.entity.Department] 
and [com.health.usercenter.user.entity.Department] share the entity 
name 'Department' (entity names must be distinct)
```

**修复方案**:

#### 方案1: 重命名实体类（推荐）
- 将 `management.entity.Department` 重命名为 `ManagementDepartment`
- 将 `user.entity.Department` 重命名为 `UserDepartment`
- 更新所有引用这些类的代码

#### 方案2: 显式指定实体名称
```java
// management.entity.Department
@Entity(name = "management_department")
@Table(name = "management_departments")
public class Department {
    // ...
}

// user.entity.Department
@Entity(name = "user_department")
@Table(name = "user_departments")
public class Department {
    // ...
}
```

**影响范围**: 
- 所有使用 Department 类的 Service、Controller、Repository
- 需要全局搜索和替换

---

### 问题2: health-data-center - AlertRule 实体冲突

**冲突文件**:
1. `E:\appData\health-manager-system\health-parent\health-data-center\src\main\java\com\health\datacenter\alert\entity\AlertRule.java`
2. （需要确认第二个文件位置）

**建议**: 使用与问题1相同的修复方案

---

## 📝 修复步骤

### 步骤1: 备份代码
```bash
cd E:\appData\health-manager-system\health-parent
git add .
git commit -m "备份：修复实体类冲突前"
```

### 步骤2: 修复 health-user-center
```bash
# 方案1: 重命名文件
cd health-user-center/src/main/java/com/health/usercenter

# 重命名 management.entity.Department
mv management/entity/Department.java management/entity/ManagementDepartment.java
# 更新类名和所有引用

# 重命名 user.entity.Department
mv user/entity/Department.java user/entity/UserDepartment.java
# 更新类名和所有引用
```

### 步骤3: 修复 health-data-center
```bash
# 检查并修复 AlertRule 冲突
cd health-data-center/src/main/java/com/health/datacenter

# 根据实际情况重命名或添加 @Entity(name="...")
```

### 步骤4: 重新编译
```bash
cd E:\appData\health-manager-system\health-parent
mvn clean compile -pl health-user-center,health-data-center
```

### 步骤5: 测试启动
```bash
# 逐个启动服务测试
cd health-user-center
mvn spring-boot:run
```

---

## ⚠️ 注意事项

1. **全局搜索引用**: 修复后需要搜索整个项目中的所有引用
2. **数据库表名**: 如果使用了 @Table 注解，确保表名正确
3. **JPQL/HQL查询**: 检查所有JPQL查询是否使用了实体类名
4. **测试**: 修复后必须重新运行单元测试和服务启动测试

---

## 📊 修复优先级

| 问题 | 服务 | 优先级 | 预计时间 | 负责人 |
|------|------|--------|----------|--------|
| Department 冲突 | health-user-center | P0 | 1小时 | 待分配 |
| AlertRule 冲突 | health-data-center | P0 | 0.5小时 | 待分配 |

**总计**: 1.5小时

---

## ✅ 验收标准

- [ ] 所有实体类名称唯一
- [ ] 重新编译成功
- [ ] 服务启动成功
- [ ] Nacos注册成功
- [ ] 数据库连接正常

---

**创建时间**: 2026-03-11 01:46  
**更新时间**: 待更新  
**状态**: 🔴 待修复
