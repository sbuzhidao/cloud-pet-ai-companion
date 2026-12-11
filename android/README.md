# 云宠物 · Android 壳

两个模块：

- `app`：`pet`，桌面宠物（悬浮层 + 蛋）
- `keeper`：饲养员面板（加分、看状态、重置）

## 环境

- JDK 17：`C:\Program Files\Microsoft\jdk-17.0.21.21-hotspot`
- Android SDK：`C:\Users\Lenovo\AppData\Local\Android\Sdk`
- Gradle 8.9：`C:\gradle\gradle-8.9`
- platform 35 / build-tools 35.0.0
- AGP 8.7.3

## 构建

```powershell
$env:JAVA_HOME = 'C:\Program Files\Microsoft\jdk-17.0.21.21-hotspot'
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
cd android
C:\gradle\gradle-8.9\bin\gradle.bat assembleDebug --no-daemon
```

产物：

- `app/build/outputs/apk/debug/app-debug.apk`
- `keeper/build/outputs/apk/debug/keeper-debug.apk`

## 结构

```
android/
├── settings.gradle.kts
├── build.gradle.kts
├── local.properties
├── app/
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── assets/egg.png
│       ├── java/com/yunpet/pet/
│       │   ├── MainActivity.java
│       │   ├── PetService.java
│       │   └── EggView.java
│       └── res/drawable/ic_launcher.png
└── keeper/
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/com/yunpet/keeper/MainActivity.java
        └── res/drawable/ic_launcher.png
```

## 已知限制（阶段 0）

- `pet` 还没连服务器，只是本地显示
- `keeper` 直连 HTTP，仅测试用
- 没有开机自启、没有隐藏成小图标
- 用的是 debug 签名，正式版要换 release 签名
