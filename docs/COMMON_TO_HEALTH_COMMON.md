# Common 模块重命名为 Health-Common 迁移指南

## 变更概述

为了更好地组织项目结构和命名规范，将 `common` 模块重命名为 `health-common`，包名从 `com.health.common` 更改为 `com.health.health.common`。

## 已完成的更改

### 1. Maven POM 更新

```xml
<!-- 修改前 -->
<artifactId>common</artifactId>

<!-- 修改后 -->
<artifactId>health-common</artifactId>
```

### 2. 包名变更

| 旧包名 | 新包名 |
|--------|---------|
| com.health.common.util | com.health.health.common.util |
| com.health.common.context | com.health.health.common.context |
| com.health.common.dto | com.health.health.common.dto |
| com.health.common.exception | com.health.health.common.exception |
| com.health.common.constants | com.health.health.common.constants |
| com.health.common.annotation | com.health.health.common.annotation |

## 迁移步骤

### 方式一：使用 IDE 重构（推荐）

#### IntelliJ IDEA

1. **重命名包**
   - 右键点击 `com.health.common` 包
   - 选择 Refactor -> Rename
   - 输入新名称：`com.health.health.common`
   - 点击 Refactor

2. **更新所有引用**
   - 按 `Ctrl+Shift+R` 全局替换旧包名
   - 替换：`com.health.common` -> `com.health.health.common`

3. **验证**
   - Build Project 重新编译
   - 检查是否有编译错误

#### Eclipse / STS

1. 使用重构功能：
   - 右键点击包 -> Refactor -> Rename
   - 输入新名称：`com.health.health.common`

2. 更新引用：
   - Search -> File Search
   - 搜索：`com.health.common`
   - Replace 为：`com.health.health.common`

### 方式二：手动重命名（如 IDE 重构失败）

如果上述方法失败，可以手动重命名目录：

**Windows PowerShell:**
```powershell
# 进入 Java 源目录
cd services\common\src\main\java

# 重命名包目录
Rename-Item -Path "com\health\common" -NewName "com\health\health\common" -Force
```

**Windows CMD:**
```cmd
cd services\common\src\main\java
ren "com\health\common" "com\health\health\common"
```

## 需要更新的服务

以下服务需要更新 pom.xml 中的依赖：

### 需要更新依赖的服务

- ✅ `auth-service` - 已正确引用 `com.health.common:...`
- ✅ `user-service` - 需要更新
- ✅ `health-service` - 需要更新
- ✅ `questionnaire-service` - 需要更新
- ✅ `api-gateway` - 需要更新

### 更新依赖的方法

#### 方法一：IDE 全局替换（推荐）

1. 打开所有服务项目
2. `Ctrl+Shift+R` 打开全局替换对话框
3. 搜索：`com.health.common`
4. 替换为：`com.health.health.common`
5. 保存所有文件

#### 方法二：批量更新（自动化）

创建并运行以下 PowerShell 脚本：

```powershell
# 更新所有服务的 import 语句
$services = @("auth-service", "user-service", "health-service", "questionnaire-service")

foreach ($service in $services) {
    $servicePath = "services\$service\src\main\java"

    # 查找所有 Java 文件
    $javaFiles = Get-ChildItem -Path $servicePath -Recurse -File -Include "*.java"

    foreach ($file in $javaFiles) {
        # 获取文件内容
        $content = Get-Content $file.FullName -Raw -Encoding UTF8

        # 替换包名
        $newContent = $content -replace 'com\.health\.common', 'com\.health\.health\.common'

        # 写回文件
        Set-Content -Path $file.FullName -Value $newContent -Encoding UTF8
    }

    Write-Host "已更新: $service" -ForegroundColor Green
}

Write-Host ""
Write-Host "所有 Java 文件的 import 语句已更新" -ForegroundColor Cyan
Write-Host ""
Write-Host "下一步："
Write-Host "1. 使用 IDE 打开任意服务项目"
Write-Host "2. 重新编译项目（mvn clean compile）"
Write-Host "3. 运行服务验证功能"
```

## 向后兼容方案（可选）

如果需要保持向后兼容，可以在 `com.health.common` 包中创建废弃类：

```java
package com.health.common;

/**
 * @deprecated 使用 com.health.health.common 代替
 * 此类仅用于向后兼容，将在后续版本移除
 */
@Deprecated
public class DeprecatedUtil {

    public static <T> T redirectToNew(T obj) {
        // 临时重定向到新的包
        return obj;
    }
}
```

然后在旧代码中使用：

```java
import com.health.common.DeprecatedUtil;
// 使用 DeprecatedUtil.redirectToNew(newObject);
```

## 验证步骤

完成迁移后，验证以下内容：

### 1. 编译检查
```bash
cd services/common
mvn clean compile
```

### 2. 包名检查
确保所有新类在 `com.health.health.common` 包下

### 3. 单元测试
运行单元测试确保没有破坏功能

## 注意事项

1. **Git 提交**: 重命名后记得提交新代码
   ```bash
   git add .
   git commit -m "refactor: rename common module to health-common"
   ```

2. **版本控制**: 考虑创建新的 Git 分支进行重构

3. **数据库**: 无需修改数据库，只涉及代码重构

4. **配置文件**: 已通过脚本更新 pom.xml

## 需要帮助？

如果遇到问题，请检查：
1. IDE 是否有缓存，尝试 Invalidate Caches
2. 是否有多个 Java 文件被打开，关闭其他项目
3. 是否有权限问题（特别是在 Windows 上）
