package com.example.soundwavedemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SoundWaveDemoTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SoundWaveDemo()
                }
            }
        }
    }
}

@Composable
fun SoundWaveDemo() {
    var isRecording by remember { mutableStateOf(false) }
    val waveData = remember { mutableStateListOf<Float>() }
    var volume by remember { mutableStateOf(0.5f) }

    LaunchedEffect(isRecording) {
        while (isRecording) {
            val randomFactor = Random.nextFloat() * 0.4f - 0.2f
            val newVolume = (volume + randomFactor).coerceIn(0.1f, 1.0f)

            // 限制数据量，保持50个数据点
            if (waveData.size >= 50) {
                waveData.removeAt(0)
            }
            waveData.add(newVolume)

            delay(100) // 每100ms更新一次
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // 标题
        Text(
            text = "音波显示演示",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // 音波显示区域
        SoundWaveCompose(
            data = waveData,
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .padding(bottom = 32.dp)
        )

        // 控制按钮
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(
                onClick = { isRecording = true },
                enabled = !isRecording
            ) {
                Text("开始模拟")
            }

            Button(
                onClick = { isRecording = false },
                enabled = isRecording
            ) {
                Text("停止模拟")
            }
        }

        // 音量滑块
        Slider(
            value = volume,
            onValueChange = { volume = it },
            valueRange = 0.1f..1f,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 32.dp)
        )

        Text("音量调节: ${String.format("%.1f", volume)}")
    }
}

/**
 * 音波显示组件
 * 根据音量数据展示动态音波效果，类似iPhone语音备忘录
 * 
 * @param data 音量数据列表，范围0-1，最新的数据在列表末尾
 * @param modifier 修饰符
 */
@Composable
fun SoundWaveCompose(
    data: List<Float>,
    modifier: Modifier = Modifier
) {
    // 动画偏移量，用于实现从右往左的平滑滚动效果
    var animationOffset by remember { mutableFloatStateOf(0f) }
    
    // 持续动画，实现平滑的从右往左滚动
    LaunchedEffect(Unit) {
        while (true) {
            delay(16) // 约60fps，保证流畅动画
            animationOffset += 0.3f // 滚动速度，可根据需要调整
            // 当偏移量超过一个柱子的宽度时重置，实现循环效果
            if (animationOffset > 10f) {
                animationOffset = 0f
            }
        }
    }
    
    Box(
        modifier = modifier
            .background(Color.LightGray, RoundedCornerShape(8.dp))
    ) {
        // 绘制音波
        Canvas(modifier = Modifier.fillMaxSize()) {
            val barWidth = 4.dp.toPx() // 柱子宽度：4dp
            val spacing = 6.dp.toPx() // 柱子间距：6dp
            val totalWidth = barWidth + spacing // 每个柱子占用的总宽度
            val minHeight = 12.dp.toPx() // 最小高度：12dp
            val maxHeight = 58.dp.toPx() // 最大高度：58dp
            val centerY = size.height / 2f // 垂直居中位置

            // 从右向左绘制，最新的数据在右边（列表末尾）
            // 使用reversed()确保最新数据在右侧显示
            for (i in data.indices.reversed()) {
                val volume = data[i].coerceIn(0f, 1f)
                
                // 计算基础位置：从右侧开始排列
                // 最新的数据（索引最大）在最右边
                val baseX = size.width - (data.size - i) * totalWidth
                // 应用动画偏移，实现向左滚动效果
                val x = baseX - animationOffset

                // 边界检查：超出可视区域的数据不绘制
                if (x + barWidth < 0) continue // 超出左边界
                if (x > size.width) continue // 超出右边界

                // 计算高度：根据音量值在12dp-58dp之间映射
                val waveHeight = minHeight + volume * (maxHeight - minHeight)
                val top = centerY - waveHeight / 2 // 垂直居中

                // 绘制圆角矩形作为音波柱
                drawRoundRect(
                    color = androidx.compose.ui.graphics.Color(0xFF007AFF), // iOS蓝色
                    topLeft = androidx.compose.ui.geometry.Offset(x, top),
                    size = androidx.compose.ui.geometry.Size(barWidth, waveHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidth / 2) // 圆角半径等于宽度的一半，形成胶囊形状
                )
            }
        }
    }
}

@Composable
fun SoundWaveDemoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(primary = Color(0xFF007AFF)),
        content = content
    )
}