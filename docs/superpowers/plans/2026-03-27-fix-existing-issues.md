# 项目现有问题修复计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 修复项目中预先存在的 TypeScript 类型错误和后端编译问题

**Architecture:** 前端修复 Vue Composition API 导入问题，后端通过 Maven 清理重编译解决 Lombok 注解处理器问题

**Tech Stack:** Vue 3 + TypeScript, Spring Boot + Lombok

---

## 问题清单

### 前端 TypeScript 错误
1. `src/api/aiChat.ts` - 重复的 `sendMessage` 方法
2. `src/components/alert/AlertCard.vue` - 缺少 `computed` 导入
3. `src/components/alert/RiskScore.vue` - 缺少 `computed` 导入
4. `src/components/alert/AlertNotificationCenter.vue` - 缺少 `onMounted` 导入

### 后端编译错误
1. `health-support` 模块 Lombok 注解处理器问题

---

## Task 1: 修复 aiChat.ts 重复方法名

**Files:**
- Modify: `frontend/web-admin/src/api/aiChat.ts:93`

**Problem:** 第78行和第93行都有 `sendMessage` 方法，导致重复标识符错误

- [ ] **Step 1: 重命名第二个 sendMessage 方法**

将第93行的 `sendMessage` 重命名为 `sendSessionMessage`：

```typescript
// 修改前（第93行）
async sendMessage(sessionId: string, message: string): Promise<ChatSession> {

// 修改后
async sendSessionMessage(sessionId: string, message: string): Promise<ChatSession> {
```

- [ ] **Step 2: 验证修改**

Run: `cd frontend/web-admin && npm run type-check 2>&1 | grep aiChat`
Expected: 无 aiChat.ts 相关错误

- [ ] **Step 3: Commit**

```bash
git add frontend/web-admin/src/api/aiChat.ts
git commit -m "fix: rename duplicate sendMessage method to sendSessionMessage in aiChat.ts"
```

---

## Task 2: 修复 AlertCard.vue 缺少 computed 导入

**Files:**
- Modify: `frontend/web-admin/src/components/alert/AlertCard.vue:42`

- [ ] **Step 1: 添加 computed 导入**

```typescript
// 修改前（第42行）
import { Warning, WarningFilled, InfoFilled } from '@element-plus/icons-vue'

// 修改后 - 在文件顶部的 script 部分添加 computed 导入
import { computed } from 'vue'
import { Warning, WarningFilled, InfoFilled } from '@element-plus/icons-vue'
```

- [ ] **Step 2: 验证修改**

Run: `cd frontend/web-admin && npm run type-check 2>&1 | grep AlertCard`
Expected: 无 AlertCard.vue 相关错误

- [ ] **Step 3: Commit**

```bash
git add frontend/web-admin/src/components/alert/AlertCard.vue
git commit -m "fix: add missing computed import in AlertCard.vue"
```

---

## Task 3: 修复 RiskScore.vue 缺少 computed 导入

**Files:**
- Modify: `frontend/web-admin/src/components/alert/RiskScore.vue:47`

- [ ] **Step 1: 添加 computed 导入**

```typescript
// 修改前（第47行）
import { ref, onMounted, onUnmounted, watch } from 'vue'

// 修改后
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
```

- [ ] **Step 2: 验证修改**

Run: `cd frontend/web-admin && npm run type-check 2>&1 | grep RiskScore`
Expected: 无 RiskScore.vue 相关错误

- [ ] **Step 3: Commit**

```bash
git add frontend/web-admin/src/components/alert/RiskScore.vue
git commit -m "fix: add missing computed import in RiskScore.vue"
```

---

## Task 4: 修复 AlertNotificationCenter.vue 缺少 onMounted 导入

**Files:**
- Modify: `frontend/web-admin/src/components/alert/AlertNotificationCenter.vue:19`

- [ ] **Step 1: 添加 onMounted 导入**

```typescript
// 修改前（第19行）
import { ref } from 'vue'

// 修改后
import { ref, onMounted } from 'vue'
```

- [ ] **Step 2: 验证修改**

Run: `cd frontend/web-admin && npm run type-check 2>&1 | grep AlertNotificationCenter`
Expected: 无 AlertNotificationCenter.vue 相关错误

- [ ] **Step 3: Commit**

```bash
git add frontend/web-admin/src/components/alert/AlertNotificationCenter.vue
git commit -m "fix: add missing onMounted import in AlertNotificationCenter.vue"
```

---

## Task 5: 修复后端 Lombok 编译问题

**Files:**
- None (清理缓存)

**Problem:** Maven 编译时 Lombok 注解处理器没有正确工作，导致找不到 getter/setter 方法和 log 变量

- [ ] **Step 1: 清理 Maven 缓存并重新编译**

```bash
cd health-parent
mvn clean compile -pl health-support -am
```

Expected: BUILD SUCCESS

- [ ] **Step 2: 验证编译结果**

Run: `cd health-parent && mvn compile -pl health-support -q`
Expected: 无编译错误

- [ ] **Step 3: 如果仍有问题，检查父 pom.xml 的 maven-compiler-plugin 配置**

父 pom.xml 已有正确的 annotationProcessorPaths 配置（第268-274行）。

---

## Task 6: 最终验证

- [ ] **Step 1: 运行完整的前端类型检查**

```bash
cd frontend/web-admin && npm run type-check
```

Expected: 无严重错误（警告可以忽略）

- [ ] **Step 2: 运行完整的后端编译**

```bash
cd health-parent && mvn compile -pl health-support -am
```

Expected: BUILD SUCCESS

- [ ] **Step 3: 最终 Commit（如有遗漏修改）**

```bash
git status
git add -A
git commit -m "fix: resolve existing TypeScript and compilation issues"
```

---

## 验证命令汇总

```bash
# 前端类型检查
cd frontend/web-admin && npm run type-check

# 后端编译
cd health-parent && mvn compile -pl health-support -am

# 检查修复的文件
git diff --name-only
```

## 注意事项

1. 部分类型检查警告（如未使用的变量）可以暂时忽略
2. chronic-disease 模块的重复导出问题可能需要更深入的重构
3. 后端编译问题如果清理缓存后仍存在，可能需要检查 IDE 的 Lombok 插件配置
