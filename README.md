# Android 音波显示组件

一个用于Android平台的音波动态显示组件，可以根据录音音量数据实时展示音波效果，动画效果参考iPhone语音备忘录。

## 项目简介

本项目实现了一个音波可视化组件，能够：
- 接收录音音量数据（0-1范围）
- 实时显示动态音波效果
- 音波从右往左滚动，新数据从右侧进入
- 高度在12dp-58dp之间动态变化
- 柱子间距为6dp，宽度为4dp
- 流畅的60fps动画效果

## 技术栈

- **语言**: Kotlin
- **UI框架**: Jetpack Compose
- **最低SDK**: Android 24 (Android 7.0)
- **目标SDK**: Android 36
- **编译SDK**: Android 36

## 项目结构

```
app/src/main/java/com/example/soundwavedemo/
├── MainActivity.kt          # 主Activity和音波组件实现
└── SoundWaveView.kt         # 传统View实现的音波组件（备用）
```

## 核心功能

### SoundWaveCompose 组件

这是主要的音波显示组件，使用Jetpack Compose实现。

#### 参数说明

- `data: List<Float>` - 音量数据列表
  - 范围：0.0 - 1.0
  - 最新的数据应该添加到列表末尾
  - 组件会自动处理数据量，建议保持50个左右的数据点

- `modifier: Modifier` - Compose修饰符，用于设置组件大小和样式

#### 使用示例

```kotlin
@Composable
fun MyScreen() {
    val waveData = remember { mutableStateListOf<Float>() }
    
    // 添加音量数据
    LaunchedEffect(Unit) {
        while (true) {
            val volume = getVolumeFromRecorder() // 从录音器获取音量
            if (waveData.size >= 50) {
                waveData.removeAt(0) // 保持数据量在合理范围
            }
            waveData.add(volume)
            delay(100) // 每100ms更新一次
        }
    }
    
    // 显示音波
    SoundWaveCompose(
        data = waveData,
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
    )
}
```

## 功能特性

### 1. 动态高度映射
- 音量值0.0对应高度12dp（最小）
- 音量值1.0对应高度58dp（最大）
- 线性映射，保证视觉效果平滑

### 2. 从右往左滚动动画
- 新数据从右侧进入
- 旧数据向左移动并消失
- 60fps流畅动画
- 类似iPhone语音备忘录的视觉效果

### 3. 视觉设计
- 柱子宽度：4dp
- 柱子间距：6dp
- 圆角设计：胶囊形状
- 颜色：iOS蓝色 (#007AFF)

### 4. 性能优化
- 自动限制数据量，防止内存溢出
- 边界检查，只绘制可见区域
- 高效的Canvas绘制

## 集成录音功能

要集成真实的录音功能，你需要：

1. **添加录音权限**（在AndroidManifest.xml中）：
```xml
<uses-permission android:name="android.permission.RECORD_AUDIO" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />
```

2. **使用AudioRecord或MediaRecorder**：
```kotlin
// 示例：使用AudioRecord获取音量
val audioRecord = AudioRecord(
    MediaRecorder.AudioSource.MIC,
    sampleRate,
    AudioFormat.CHANNEL_IN_MONO,
    AudioFormat.ENCODING_PCM_16BIT,
    bufferSize
)

// 计算音量
fun calculateVolume(buffer: ShortArray): Float {
    var sum = 0.0
    for (i in buffer.indices) {
        sum += Math.abs(buffer[i].toDouble())
    }
    val average = sum / buffer.size
    return (average / Short.MAX_VALUE).toFloat().coerceIn(0f, 1f)
}
```

3. **将音量数据传递给组件**：
```kotlin
val volume = calculateVolume(audioBuffer)
waveData.add(volume)
```

## 演示应用

项目包含一个完整的演示应用，展示如何使用音波组件：

- **开始模拟**：开始生成模拟音量数据
- **停止模拟**：停止数据生成
- **音量滑块**：调整模拟音量大小

运行应用后，点击"开始模拟"按钮即可看到音波效果。

## 构建和运行

### 前置要求

- Android Studio Hedgehog 或更高版本
- JDK 11 或更高版本
- Android SDK 36

### 构建步骤

1. 克隆或下载项目
2. 使用Android Studio打开项目
3. 等待Gradle同步完成
4. 连接Android设备或启动模拟器
5. 点击运行按钮

### 命令行构建

```bash
# Windows
gradlew.bat assembleDebug

# Linux/Mac
./gradlew assembleDebug
```

## 常见问题

### Q: 音波不显示？
A: 确保：
- 数据列表不为空
- 音量值在0-1范围内
- 组件有足够的高度（建议至少100dp）

### Q: 动画不流畅？
A: 检查：
- 数据更新频率不要太高（建议100ms）
- 数据量不要太大（建议50个左右）
- 确保设备性能足够

### Q: 如何自定义颜色？
A: 修改`SoundWaveCompose`函数中的颜色值：
```kotlin
color = androidx.compose.ui.graphics.Color(0xFF007AFF) // 改为你想要的颜色
```

### Q: 如何调整动画速度？
A: 修改`animationOffset`的增量值：
```kotlin
animationOffset += 0.3f // 增大此值可加快滚动速度
```

## 代码说明

### MainActivity.kt

包含三个主要组件：

1. **SoundWaveDemo**: 演示界面，包含控制按钮和音量滑块
2. **SoundWaveCompose**: 核心音波显示组件
3. **SoundWaveDemoTheme**: 应用主题配置

### SoundWaveView.kt

传统View实现的音波组件，可以作为备用方案。使用方式：

```kotlin
val soundWaveView = SoundWaveView(context)
soundWaveView.addVolumeData(0.5f) // 添加音量数据
```

## 项目改进建议

1. **性能优化**
   - 考虑使用RecyclerView的方式处理大量数据
   - 使用协程优化数据更新逻辑

2. **功能扩展**
   - 添加暂停/继续功能
   - 支持自定义颜色和样式
   - 添加峰值保持效果

3. **用户体验**
   - 添加平滑的进入/退出动画
   - 支持手势交互（缩放、滚动）

## 许可证

本项目仅供学习和参考使用。

## 更新日志

### v1.0.0 (2024)
- 初始版本
- 实现基础音波显示功能
- 支持从右往左滚动动画
- 完成演示应用

## 联系方式

如有问题或建议，欢迎提交Issue或Pull Request。

