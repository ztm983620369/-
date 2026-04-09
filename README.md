# 输入框

这是一个基于 `AXEmojiView` 整理出来的完整源码仓库，包含表情面板、贴纸面板、弹窗输入、示例应用，以及针对当前环境做过的现代化构建迁移。

当前仓库特点：

- 已迁移到 `OpenJDK 17`
- 使用 `Gradle 8.11.1`
- 使用 `Android Gradle Plugin 8.9.2`
- 示例首页已做中文化调整
- 上传内容为完整源码，不包含本地构建产物

## 项目结构

- `app`
  示例应用，演示输入框、表情面板、贴纸面板、弹窗模式、深色主题等功能
- `AXEmojiView`
  核心表情组件库
- `AXEmojiView-Microsoft3DProvider`
  微软 3D 表情资源提供模块
- `AXEmojiView-GoogleProvider`
  Google 风格表情资源提供模块
- `AXEmojiView-iOSProvider`
  iOS 风格表情资源提供模块
- `AXEmojiView-AppleProvider`
  Apple 风格表情资源提供模块
- `AXEmojiView-FacebookProvider`
  Facebook 风格表情资源提供模块
- `AXEmojiView-WhatsAppProvider`
  WhatsApp 风格表情资源提供模块
- `AXEmojiView-EmojidexProvider`
  Emojidex 风格表情资源提供模块
- `AXEmojiView-TwitterProvider`
  Twitter 风格表情资源提供模块
- `AXEmojiView-SamsungProvider`
  Samsung 风格表情资源提供模块
- `gradle`
  公共构建脚本与 wrapper 配置

## 环境要求

- `JDK 17`
- Android SDK
- 推荐使用命令行或 Android Studio 最新稳定版打开

建议确认本机至少具备：

- `JAVA_HOME` 指向 JDK 17
- 已安装对应 Android SDK Platform / Build Tools

## 构建方式

在项目根目录执行：

```bash
./gradlew assembleDebug
```

生成的调试包路径：

```bash
app/build/outputs/apk/debug/app-debug.apk
```

如果需要安装到设备：

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## 这个仓库里做过什么调整

相对原始项目，这里已经做过一轮工程化整理，主要包括：

- 升级构建链到 `JDK 17 + Gradle 8.11.1 + AGP 8.9.2`
- 补齐 `namespace` 与新版 Android 构建要求
- 更新 wrapper 与公共发布脚本
- 调整示例首页为中文主界面
- 保留源码，排除本地缓存、构建目录和机器私有配置

## 说明

- 这是一个以传统 Android View 体系为主的项目，不是 Compose 项目
- 该仓库适合继续拆分为组件化输入能力模块，再接入你自己的原生 UI 宿主工程
- 当前仓库保留了大量资源文件，体积较大属于正常现象

## 上游来源

原始项目来源：

- https://github.com/Aghajari/AXEmojiView

