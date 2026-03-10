# PatientApp 打包安装测试任务计划

**创建时间**: 2026-03-10 22:20
**负责人**: 主指挥官
**优先级**: P0 (最高)

---

## 📋 环境检查结果

### ✅ 已就绪
- Flutter SDK 3.19.6 (C:\flutter)
- Chrome 浏览器 (可用于 Web 构建)
- IntelliJ IDEA Ultimate 2023.2
- Windows 10+

### ❌ 需要配置
- **Android SDK** - 未找到 (构建 Android APK 必需)
- **Android Studio** - 未安装 (推荐安装，包含 SDK)
- **Flutter/Dart PATH** - 未添加到环境变量
- **Visual Studio** - 安装不完整 (仅 Windows 桌面应用需要)
- **网络问题** - 访问 maven.google.com 超时 (可能需要代理)

---

## 🎯 任务分解

### 阶段一：环境配置 (预计 2-4 小时)

#### 任务 1.1：安装 Android Studio 和 Android SDK
**优先级**: P0
**预计时间**: 1-2 小时

**步骤**:
1. 下载 Android Studio: https://developer.android.com/studio
2. 安装 Android Studio (选择标准安装)
3. 首次启动时，安装 Android SDK、Android SDK Platform-Tools、Android SDK Build-Tools
4. 配置 ANDROID_HOME 环境变量
5. 验证: `flutter doctor --android-licenses`

**验收标准**:
- Android Studio 正常启动
- `flutter doctor` 显示 Android toolchain ✅

---

#### 任务 1.2：配置 Flutter/Dart 环境变量
**优先级**: P1
**预计时间**: 5 分钟

**步骤**:
```powershell
# 添加到系统 PATH (需要管理员权限)
[Environment]::SetEnvironmentVariable(
    "Path",
    [Environment]::GetEnvironmentVariable("Path", "User") + ";C:\flutter\bin",
    "User"
)
```

**验收标准**:
- 重启终端后 `flutter --version` 正常显示

---

#### 任务 1.3：配置网络代理 (如需要)
**优先级**: P2
**预计时间**: 10 分钟

**步骤**:
```powershell
# 设置 Flutter 代理
flutter config --http-proxy http://your-proxy:port
flutter config --https-proxy http://your-proxy:port
```

**验收标准**:
- `flutter pub get` 可以正常下载依赖
- `flutter doctor` 无网络错误

---

### 阶段二：项目构建 (预计 1-2 小时)

#### 任务 2.1：获取项目依赖
**优先级**: P0
**预计时间**: 10-15 分钟

**步骤**:
```bash
cd E:\appData\health-manager-system\patient_app
flutter clean
flutter pub get
```

**验收标准**:
- 所有依赖下载成功
- 无版本冲突错误

---

#### 任务 2.2：生成代码 (可选)
**优先级**: P1
**预计时间**: 5-10 分钟

**步骤**:
```bash
flutter pub run build_runner build --delete-conflicting-outputs
```

**验收标准**:
- 生成的代码文件无错误
- (项目当前可能不需要此步骤)

---

#### 任务 2.3：运行单元测试
**优先级**: P1
**预计时间**: 5-10 分钟

**步骤**:
```bash
flutter test --coverage
```

**验收标准**:
- 所有测试通过
- 生成 coverage 报告

---

#### 任务 2.4：构建 Android APK (Release)
**优先级**: P0
**预计时间**: 10-20 分钟 (首次构建较慢)

**步骤**:
```bash
flutter build apk --release --target-platform android-arm64
```

**验收标准**:
- 生成 `build/app/outputs/flutter-apk/app-release.apk`
- APK 大小合理 (< 50MB)

---

#### 任务 2.5：构建 Android App Bundle (可选，用于 Play Store)
**优先级**: P2
**预计时间**: 10-20 分钟

**步骤**:
```bash
flutter build appbundle --release --target-platform android-arm64
```

**验收标准**:
- 生成 `build/app/outputs/bundle/release/app-release.aab`

---

#### 任务 2.6：构建 Web 版本 (备选方案)
**优先级**: P1 (如果 Android 环境无法配置)
**预计时间**: 5-10 分钟

**步骤**:
```bash
flutter build web --release
```

**验收标准**:
- 生成 `build/web/` 目录
- 可部署到任意 HTTP 服务器

---

### 阶段三：安装测试 (预计 1-2 小时)

#### 任务 3.1：准备测试设备
**优先级**: P0
**预计时间**: 10-30 分钟

**选项 A - 真机测试**:
1. 准备 Android 手机 (Android 5.0+)
2. 开启开发者模式和 USB 调试
3. 连接电脑，授权调试
4. 验证: `flutter devices` 显示设备

**选项 B - 模拟器测试**:
1. 在 Android Studio 中创建 AVD (Android Virtual Device)
2. 启动模拟器
3. 验证: `flutter devices` 显示模拟器

---

#### 任务 3.2：安装 APK 到设备
**优先级**: P0
**预计时间**: 5-10 分钟

**方式 1 - 通过 ADB**:
```bash
adb install build/app/outputs/flutter-apk/app-release.apk
```

**方式 2 - 通过 Flutter**:
```bash
flutter install
```

**方式 3 - 手动复制**:
- 将 APK 复制到手机
- 在手机上打开安装

**验收标准**:
- APP 成功安装
- 图标显示正常

---

#### 任务 3.3：功能测试
**优先级**: P0
**预计时间**: 30-60 分钟

**测试清单**:
- [ ] APP 正常启动
- [ ] 登录功能
- [ ] 主页面加载
- [ ] 健康数据展示
- [ ] 预约功能
- [ ] 支付功能
- [ ] 个人中心
- [ ] 网络请求
- [ ] 本地存储
- [ ] 退出登录

**验收标准**:
- 所有核心功能正常
- 无崩溃
- 无明显性能问题

---

#### 任务 3.4：性能测试
**优先级**: P1
**预计时间**: 15-30 分钟

**测试项**:
- [ ] 启动时间 (< 3秒)
- [ ] 内存占用 (< 200MB)
- [ ] 页面切换流畅度
- [ ] 网络请求响应时间

**工具**:
```bash
# 性能分析
flutter run --profile
# 然后按 P 打开性能面板
```

---

### 阶段四：发布准备 (可选)

#### 任务 4.1：签名配置
**优先级**: P2
**预计时间**: 30 分钟

**步骤**:
1. 生成签名密钥
2. 配置 android/key.properties
3. 修改 build.gradle 签名配置
4. 重新构建 Release APK

---

#### 任务 4.2：应用图标和启动屏
**优先级**: P2
**预计时间**: 30 分钟

**步骤**:
1. 准备应用图标 (1024x1024)
2. 使用 flutter_launcher_icons 配置
3. 准备启动屏资源
4. 使用 flutter_native_splash 配置

---

#### 任务 4.3：生成发布说明
**优先级**: P2
**预计时间**: 15 分钟

**内容**:
- 版本号和构建号
- 更新内容
- 已知问题
- 安装要求

---

## 📊 执行时间线

| 阶段 | 任务 | 预计时间 | 依赖 |
|------|------|----------|------|
| 1.1 | 安装 Android Studio | 1-2h | - |
| 1.2 | 配置环境变量 | 5min | - |
| 1.3 | 配置代理 | 10min | - |
| 2.1 | 获取依赖 | 10-15min | 阶段1完成 |
| 2.2 | 生成代码 | 5-10min | 2.1 |
| 2.3 | 运行测试 | 5-10min | 2.1 |
| 2.4 | 构建 APK | 10-20min | 2.1 |
| 3.1 | 准备设备 | 10-30min | - |
| 3.2 | 安装 APK | 5-10min | 2.4, 3.1 |
| 3.3 | 功能测试 | 30-60min | 3.2 |
| 3.4 | 性能测试 | 15-30min | 3.2 |

**总预计时间**: 4-8 小时 (首次配置)
**后续构建时间**: 30-60 分钟

---

## 🚨 风险和应对

### 风险 1：网络问题导致依赖下载失败
**应对**:
- 配置国内镜像源
- 使用代理
- 离线依赖包

### 风险 2：Android Studio 安装失败
**应对**:
- 使用命令行工具 (sdkmanager)
- 手动下载 SDK
- 改为构建 Web 版本

### 风险 3：真机无法连接
**应对**:
- 检查 USB 线和驱动
- 使用无线调试
- 使用模拟器测试

### 风险 4：APP 在设备上崩溃
**应对**:
- 查看 logcat 日志
- 使用 debug 模式测试
- 检查权限配置

---

## ✅ 验收标准

### 最低可接受标准 (MVP)
- [ ] Android Studio 安装成功
- [ ] Flutter doctor 无错误
- [ ] Release APK 构建成功
- [ ] APK 可安装到设备
- [ ] APP 可正常启动
- [ ] 核心功能可用

### 完整验收标准
- [ ] 所有测试通过
- [ ] 功能测试 100% 通过
- [ ] 性能达标
- [ ] 签名配置完成
- [ ] 发布文档完备

---

## 📝 备注

1. **如果无法配置 Android 环境**:
   - 优先构建 Web 版本 (无需额外工具)
   - Web 版本可在浏览器中测试核心功能
   - 后续再配置 Android 环境

2. **并行任务**:
   - 阶段1和阶段3.1可以并行
   - 多人协作时可以分工

3. **持续集成**:
   - 建议配置 CI/CD 流水线
   - 自动化构建和测试

---

## 📞 需要决策

1. **是否现在安装 Android Studio？** (约 2GB，需要时间)
2. **测试设备选择**：真机还是模拟器？
3. **是否需要 Web 版本作为备选？**
4. **网络代理配置**：是否需要设置代理？

---

**下一步行动**: 等待确认后，开始执行任务 1.1 (安装 Android Studio)
