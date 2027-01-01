package com.t03turbo

import android.app.Activity
import android.app.ActivityManager
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.io.File

class MainActivity : Activity() {

    private lateinit var info: TextView
    private val handler = Handler(Looper.getMainLooper())

    private fun readFile(path: String): String = try {
        File(path).readText().trim()
    } catch (_: Exception) {
        "暂不可读取"
    }

    private fun cpuFrequency(): String {
        val paths = listOf(
            "/sys/devices/system/cpu/cpu0/cpufreq/scaling_cur_freq",
            "/sys/devices/system/cpu/cpu0/cpufreq/cpuinfo_cur_freq"
        )

        for (path in paths) {
            val khz = readFile(path).toLongOrNull()
            if (khz != null) return "${khz / 1000} MHz"
        }
        return "暂不可读取"
    }

    private fun memoryInfo(): String {
        val manager =
            getSystemService(ACTIVITY_SERVICE) as ActivityManager
        val memory = ActivityManager.MemoryInfo()
        manager.getMemoryInfo(memory)

        val total = memory.totalMem / 1024 / 1024
        val available = memory.availMem / 1024 / 1024

        return "总内存：${total} MB\n可用内存：${available} MB"
    }

    private fun updateInfo() {
        val cpu = readFile("/proc/cpuinfo")
            .lineSequence()
            .firstOrNull {
                it.startsWith("Hardware") ||
                it.startsWith("model name")
            }
            ?.substringAfter(":")
            ?.trim() ?: "未知"

        info.text = """
            T03 TURBO
            PERFORMANCE MONITOR

            ━━━━━━━━━━━━━━━━━━━

            【CPU 性能监控】

            处理器：$cpu
            CPU 核心数：${Runtime.getRuntime().availableProcessors()}
            当前频率：${cpuFrequency()}

            ━━━━━━━━━━━━━━━━━━━

            【内存监控】

            ${memoryInfo()}

            ━━━━━━━━━━━━━━━━━━━

            【系统信息】

            Android：${android.os.Build.VERSION.RELEASE}
            系统版本：${android.os.Build.DISPLAY}
            设备型号：${android.os.Build.MODEL}

            ━━━━━━━━━━━━━━━━━━━

            当前模式：安全只读监测
            刷新间隔：3 秒

            不修改车辆控制参数
        """.trimIndent()
    }

    private val refreshTask = object : Runnable {
        override fun run() {
            updateInfo()
            handler.postDelayed(this, 3000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(8, 15, 28)
        window.navigationBarColor = Color.rgb(8, 15, 28)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(8, 15, 28))
            setPadding(24, 28, 24, 24)
        }

        val title = TextView(this).apply {
            text = "T03 TURBO"
            textSize = 28f
            setTextColor(Color.rgb(0, 220, 255))
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "PERFORMANCE MANAGEMENT"
            textSize = 12f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        info = TextView(this).apply {
            textSize = 16f
            setTextColor(Color.WHITE)
            setPadding(8, 24, 8, 24)
        }

        val scroll = ScrollView(this)
        scroll.addView(info)

        root.addView(title)
        root.addView(subtitle)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(root)
        updateInfo()
    }

    override fun onResume() {
        super.onResume()
        handler.removeCallbacks(refreshTask)
        handler.post(refreshTask)
    }

    override fun onPause() {
        handler.removeCallbacks(refreshTask)
        super.onPause()
    }
}
