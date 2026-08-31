# CDSKP Dashboard TV - GeckoView v2（修复版）

## 修复内容

- 版本号从硬编码 `120.0.20240101` 改为 `154.0.+` 通配符，自动匹配 Mozilla Maven 最新版
- 简化 MainActivity，减少 GeckoView API 不兼容风险
- 使用通用依赖 `geckoview:154.0.+`（自动包含所有 CPU 架构）

## 使用步骤

### 1. 修改网址

打开 `app/src/main/java/com/example/tvdashboard/MainActivity.kt`：

```kotlin
private val DASHBOARD_URL = "http://192.168.1.100:8080/store-dashboard-v2.0.html"
```

### 2. Push 到 GitHub

```bash
git init
git add .
git commit -m "gecko-v2"
git branch -M main
git remote add origin https://github.com/你的用户名/你的仓库名.git
git push -u origin main
```

### 3. 等编译

- 打开仓库 → `Actions` 标签
- 编译时间约 5-10 分钟（GeckoView 库很大）
- 状态变绿 ✅ 后下载 APK

### 4. 安装

```bash
adb install app-debug.apk
```

## 如果还是编译失败

如果 `154.0.+` 也找不到，可能是 Mozilla 仓库结构变了。尝试在 `app/build.gradle` 中改为：

```gradle
implementation 'org.mozilla.geckoview:geckoview:+'
```

或查看 https://maven.mozilla.org/maven2/org/mozilla/geckoview/geckoview/ 获取当前最新版本号。
