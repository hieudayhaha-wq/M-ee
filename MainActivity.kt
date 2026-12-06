package com.cputuner.pro

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.BatteryManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.io.File
import java.util.Locale

class MainActivity : Activity() {
    private val bg = Color.rgb(13, 18, 32)
    private val panel = Color.rgb(27, 35, 55)
    private val accent = Color.rgb(139, 124, 255)
    private val muted = Color.rgb(169, 180, 203)
    private val white = Color.WHITE
    private lateinit var cpuValue: TextView
    private lateinit var coresValue: TextView
    private lateinit var ramValue: TextView
    private lateinit var batteryValue: TextView
    private lateinit var rootValue: TextView
    private lateinit var modeValue: TextView
    private lateinit var cpuBar: TextView
    private var previousCpu = readCpuCounters()
    private val handler = Handler(Looper.getMainLooper())
    private val refresh = object : Runnable {
        override fun run() {
            updateStats()
            handler.postDelayed(this, 2000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        buildUi()
        updateStats()
    }

    override fun onResume() { super.onResume(); handler.post(refresh) }
    override fun onPause() { handler.removeCallbacks(refresh); super.onPause() }

    private fun buildUi() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 24, 20, 24)
            setBackgroundColor(bg)
        }
        page.addView(text("CPU TUNER PRO", 25f, white, true))
        page.addView(text("Bảng điều khiển hiệu năng • OPPO / Android", 13f, muted).apply {
            setPadding(0, 5, 0, 20)
        })

        val status = card()
        status.addView(text("●  CHẾ ĐỘ KHÔNG ROOT", 14f, Color.rgb(91, 220, 160), true))
        status.addView(text("Ứng dụng chỉ giám sát thông tin hệ thống được Android cho phép. Không ép xung hoặc ghi giới hạn CPU.", 12f, muted).apply { setPadding(0, 8, 0, 0) })
        page.addView(status)

        page.addView(section("GIÁM SÁT TRỰC TIẾP"))
        val cpu = card()
        cpu.addView(text("XUNG NHỊP CPU", 12f, muted, true))
        cpuValue = text("Đang đọc…", 30f, white, true)
        cpu.addView(cpuValue)
        coresValue = text("Số lõi: —", 12f, muted)
        cpu.addView(coresValue)
        cpuBar = text("Mức tải CPU: Đang đo…", 13f, accent, true).apply { setPadding(0, 12, 0, 0) }
        cpu.addView(cpuBar)
        page.addView(cpu)

        val row1 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val ram = card().apply { layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { rightMargin = 6 } }
        ram.addView(text("RAM ĐANG DÙNG", 11f, muted, true))
        ramValue = text("—", 21f, white, true)
        ram.addView(ramValue)
        val battery = card().apply { layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { leftMargin = 6 } }
        battery.addView(text("PIN / NHIỆT ĐỘ", 11f, muted, true))
        batteryValue = text("—", 21f, white, true)
        battery.addView(batteryValue)
        row1.addView(ram); row1.addView(battery)
        page.addView(row1)

        page.addView(section("HỒ SƠ HIỆU NĂNG"))
        val modes = card()
        modeValue = text("Đang chọn: Cân bằng", 15f, white, true)
        modes.addView(modeValue)
        modes.addView(text("Các hồ sơ dưới đây là hướng dẫn sử dụng; Android/ColorOS vẫn tự quản lý governor và xung nhịp CPU.", 12f, muted).apply { setPadding(0, 6, 0, 12) })
        val modeRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        modeRow.addView(actionButton("Tiết kiệm") { setMode("Tiết kiệm pin", "Giảm độ sáng, đóng ứng dụng nền không cần thiết và bật Tiết kiệm pin trong Cài đặt.") }, LinearLayout.LayoutParams(0, 48, 1f).apply { rightMargin = 4 })
        modeRow.addView(actionButton("Cân bằng") { setMode("Cân bằng", "Giữ ColorOS tự động cân bằng hiệu năng và nhiệt độ.") }, LinearLayout.LayoutParams(0, 48, 1f).apply { leftMargin = 4; rightMargin = 4 })
        modeRow.addView(actionButton("Hiệu năng") { setMode("Hiệu năng", "Đóng ứng dụng nặng không dùng và giữ máy mát. Không thể khóa xung CPU khi chưa ROOT.") }, LinearLayout.LayoutParams(0, 48, 1f).apply { leftMargin = 4 })
        modes.addView(modeRow)
        page.addView(modes)

        page.addView(section("QUYỀN TRUY CẬP"))
        val access = card()
        rootValue = text("ROOT: Chưa cấp / không sử dụng", 14f, white, true)
        access.addView(rootValue)
        access.addView(text("Bản này không yêu cầu quyền ROOT, Accessibility hay quyền đặc biệt. Vì máy đang ở trạng thái chưa ROOT, chức năng chỉnh xung nhịp trực tiếp không khả dụng.", 12f, muted).apply { setPadding(0, 7, 0, 0) })
        page.addView(access)

        val settingsBtn = actionButton("MỞ CÀI ĐẶT PIN ANDROID") {
            try { startActivity(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS)) }
            catch (_: Exception) { startActivity(Intent(Settings.ACTION_SETTINGS)) }
        }
        page.addView(settingsBtn, LinearLayout.LayoutParams(-1, 50).apply { topMargin = 14 })
        page.addView(text("Lưu ý: Tần số CPU có thể bị ColorOS ẩn. Khi không đọc được, ứng dụng sẽ hiển thị 'Không khả dụng' thay vì tự đoán.", 11f, muted).apply { setPadding(2, 14, 2, 0) })

        val scroll = ScrollView(this).apply { addView(page) }
        setContentView(scroll)
    }

    private fun updateStats() {
        val freq = readFrequencyMhz()
        cpuValue.text = freq?.let { String.format(Locale.getDefault(), "%.0f MHz", it) } ?: "Không khả dụng"
        val cores = Runtime.getRuntime().availableProcessors()
        coresValue.text = "Số lõi logic: $cores"
        val now = readCpuCounters()
        val load = cpuLoad(previousCpu, now)
        previousCpu = now
        cpuBar.text = load?.let { "Mức tải CPU: ${it}%" } ?: "Mức tải CPU: Không khả dụng"

        val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        val usedMb = (info.totalMem - info.availMem) / (1024 * 1024)
        val totalMb = info.totalMem / (1024 * 1024)
        ramValue.text = String.format(Locale.getDefault(), "%d / %d MB", usedMb, totalMb)

        val battery = getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val level = battery.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        val intent = registerReceiver(null, android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED))
        val tempTenths = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
        val temp = if (tempTenths >= 0) String.format(Locale.getDefault(), "%.1f°C", tempTenths / 10f) else "N/A"
        batteryValue.text = if (level >= 0) "$level%  •  $temp" else "N/A  •  $temp"
    }

    private fun readFrequencyMhz(): Double? {
        val values = mutableListOf<Long>()
        val cpuDir = File("/sys/devices/system/cpu")
        cpuDir.listFiles()?.filter { it.name.matches(Regex("cpu[0-9]+")) }?.forEach { dir ->
            val candidates = listOf("cpufreq/scaling_cur_freq", "cpufreq/cpuinfo_cur_freq")
            for (relative in candidates) {
                val value = try { File(dir, relative).readText().trim().toLongOrNull() } catch (_: Exception) { null }
                if (value != null && value > 0) { values.add(value); break }
            }
        }
        return values.takeIf { it.isNotEmpty() }?.average()?.div(1000.0)
    }

    private fun readCpuCounters(): LongArray? = try {
        val parts = File("/proc/stat").bufferedReader().use { it.readLine() }.trim().split(Regex("\\s+"))
        if (parts.firstOrNull() != "cpu" || parts.size < 5) null else parts.drop(1).mapNotNull { it.toLongOrNull() }.toLongArray()
    } catch (_: Exception) { null }

    private fun cpuLoad(old: LongArray?, new: LongArray?): Int? {
        if (old == null || new == null || old.size < 4 || new.size < 4) return null
        val totalOld = old.sum(); val totalNew = new.sum()
        val idleOld = old[3] + (old.getOrNull(4) ?: 0L)
        val idleNew = new[3] + (new.getOrNull(4) ?: 0L)
        val total = totalNew - totalOld
        if (total <= 0) return null
        return (((total - (idleNew - idleOld)).toDouble() / total) * 100).toInt().coerceIn(0, 100)
    }

    private fun setMode(name: String, explanation: String) {
        modeValue.text = "Đang chọn: $name"
        android.widget.Toast.makeText(this, explanation, android.widget.Toast.LENGTH_LONG).show()
    }

    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(16, 15, 16, 15)
        setBackgroundColor(panel)
        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.bottomMargin = 10
        layoutParams = lp
    }
    private fun section(s: String) = text(s, 12f, muted, true).apply { setPadding(2, 16, 2, 9) }
    private fun text(s: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = s; textSize = size; setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }
    private fun actionButton(s: String, action: () -> Unit) = Button(this).apply {
        text = s; textSize = 11f; isAllCaps = false; setTextColor(white)
        setBackgroundColor(accent); setOnClickListener { action() }
    }
}
