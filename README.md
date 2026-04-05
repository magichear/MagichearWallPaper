# WallPaper 项目 — 开发 / 构建 / 测试 指南

## 零、使用方法

首次运行需授予存储权限（全程离线、无后台），随后长按图标设置目标文件夹（将在其中随机选择后缀符合要求的壁纸切换），之后点击应用图标或`shortcut`即可随机切换

## 一、问题修复日志

导致“设置后未生效”的根因
- FolderSetupActivity 在 `AndroidManifest.xml` 中曾设置 `android:noHistory="true"`，这会在启动系统文件选择器后让 Activity 被系统销毁，导致回调丢失、未能持久化用户选择。
- 选择结果写入使用了 `SharedPreferences.apply()`（异步），而在短生命周期 Activity 中可能尚未落盘即被回收，出现“已选但读取为空”。
- 之前在主入口遇到 `INVALID_FOLDER` 时有立即清空偏好的逻辑，会把少数错误路径误判为“未设置”。

已采取的修复：
- 移除 `noHistory`，保证选择流程中 Activity 不会被系统提前销毁。
- 将保存改为 `SharedPreferences.commit()`（同步），确保立即可读。
- 按返回 Intent 的 flags 调用 `takePersistableUriPermission`，并在保存后回读校验；增加 ClipData 兜底提取 URI。
- 不再在出现一次 `INVALID_FOLDER` 时立即清空偏好。

## 二、常用命令（Windows PowerShell）
- 清理构建产物：
```powershell
.\gradlew.bat clean
```
- 检查 AAR 元数据（用于发现 compileSdk 冲突）：
```powershell
.\gradlew.bat checkDebugAarMetadata
```
- 仅编译 Java（你要求的命令）：
```powershell
.\gradlew.bat compileDebugJavaWithJavac --warning-mode all
```
- 运行单元测试（模块层）：
```powershell
.\gradlew.bat testDebugUnitTest --rerun-tasks
```
- 一次性运行元数据检查、编译、单测与打包：
```powershell
.\gradlew.bat checkDebugAarMetadata compileDebugJavaWithJavac testDebugUnitTest assembleRelease --warning-mode all
```
- 构建 Debug / Release APK：
```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat assembleRelease
```
- 安装到设备（若装的是 debug）：
```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```
- 安装 release unsigned 仅作验收（建议使用签名后安装）：
```powershell
adb install -r app\build\outputs\apk\release\app-release-unsigned.apk
```
- 如遇长按 shortcut 不显示或旧 shortcut 行为异常，建议从桌面移除旧快捷并重新长按创建；若怀疑偏好未生效，可清除应用数据：
```powershell
adb uninstall com.magichear.wallpaper
adb shell pm clear com.magichear.wallpaper
```

## 三、构建 / 打包注意事项
- 为解决 androidx 依赖的最低 compileSdk 要求，当前 `app/build.gradle` 将 `compileSdk` 设为 36，且保留 `targetSdk=31`（遵循 PRD）。
- 因 PRD 要求保留 `targetSdk=31`，release 构建中已在 `app/build.gradle` 的 `lint` 配置里禁用 `ExpiredTargetSdkVersion` 检查以避免 assembly 被 lint 阻断，代码中保留说明，后续上 Play 时请根据要求调整 `targetSdk`。

## 四、验证步骤（手把手复测）
1. 安装新 APK。首次安装后：
2. 长按应用图标 → 选择“设置图片文件夹” → 使用系统文件选择器选择目标图片目录 → 点击“使用此文件夹/允许”。
3. 如提示“文件夹已保存”，即可再点击应用图标或使用“随机切换壁纸”快捷直接切换壁纸。
4. 如出现“请长按应用图标并选择‘设置图片文件夹’”提示：清除应用数据并重新设置，或移除并重建桌面 shortcut，再重复 2-3 步。

## 五、重要代码位置
- `app/src/main/AndroidManifest.xml`：shortcut meta-data 必须放在带 LAUNCHER 的 Activity 下（本项目已修复）。
- `app/src/main/java/com/magichear/wallpaper/FolderSetupActivity.java`：系统文件选择器的结果处理与持久化逻辑。
- `app/src/main/java/com/magichear/wallpaper/FolderPreferenceStore.java`：偏好读写（已改用 commit）。
- `app/src/main/java/com/magichear/wallpaper/MainActivity.java`：点击图标直接触发切换逻辑。
- `app/build.gradle`：compileSdk/targetSdk 与 lint 设置。

## 六、应用数据存储位置

### 数据存储路径
| 存储类型 | 名称/路径 | 说明 |
|---|---|---|
| **SharedPreferences** | `/data/data/com.magichear.wallpaper/shared_prefs/wallpaper_preferences.xml` | 存储用户选择的图片文件夹URI |
| **SharedPreferences Key** | `folder_uri` | 存储文件夹URI的键名 |
| **SAF持久化权限** | 系统管理 | 通过Storage Access Framework授予的文件夹访问权限，由Android系统管理 |

### 代码位置
- `app/src/main/java/com/magichear/wallpaper/FolderPreferenceStore.java`：偏好读写实现，使用`wallpaper_preferences`文件名和`folder_uri`键名
- `app/src/main/java/com/magichear/wallpaper/FolderSetupActivity.java`：SAF权限持久化处理

### 注意事项
- 应用未使用SQLite数据库
- 应用不写入任何内部/外部存储文件
- 备份已禁用（`android:allowBackup="false"`）

## 七、修改安装后的应用名

### 应用名定义位置
**主定义文件：** `app/src/main/res/values/strings.xml`
```xml
<string name="app_name">壁纸切换</string>
```

### 修改步骤
1. 打开 `app/src/main/res/values/strings.xml`
2. 修改 `app_name` 字符串的值为你想要的应用名称
3. 重新构建APK：`.\gradlew.bat assembleRelease`
4. 安装新APK即可看到新名称

### 相关配置
- **Application ID / 包名：** `com.magichear.wallpaper`（定义在 `app/build.gradle` 第10行）
- **项目名称：** `WallPaper`（定义在 `settings.gradle` 第25行）

## 八、自定义 Release APK 输出文件名

### 配置位置
**`gradle.properties`** （项目根目录）
```properties
apk.name.prefix=WallPaper
```

### 输出格式
打包后生成的 release APK 文件名格式为：`{前缀}_v{versionName}.apk`

例如当前配置下生成：`WallPaper_v1.0.apk`

### 修改步骤
1. 打开 `gradle.properties`
2. 修改 `apk.name.prefix` 的值为你想要的前缀
3. 重新构建：`.\gradlew.bat assembleRelease`

### 版本号修改
版本号定义在 `app/build.gradle` 的 `defaultConfig` 中：
```groovy
versionCode = 1
versionName = "1.0"
```
修改 `versionName` 后，APK 文件名会自动跟随变化。

### 实现原理
在 `app/build.gradle` 中使用 AGP 的 `androidComponents` API 实现：
```groovy
androidComponents {
    onVariants(selector().withBuildType("release")) { variant ->
        def vName = project.android.defaultConfig.versionName
        variant.outputs.forEach { output ->
            output.outputFileName.set("${project.findProperty('apk.name.prefix')}_v${vName}.apk")
        }
    }
}
```