package com.example.txtreader.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import com.example.txtreader.ui.CrashReportActivity
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 崩溃捕获（替代原版 cat.ereza.customactivityoncrash）。
 *
 * 捕获未处理异常 -> 写入日志文件 -> 启动 [CrashReportActivity] 展示错误堆栈。
 *
 * 注意：早期版本直接用 Application context 弹 SYSTEM_ALERT_WINDOW 悬浮窗，
 * 在 Android 8+ 无悬浮窗权限时会二次抛 BadTokenException，导致「闪退且看不到任何提示」。
 * 改用普通 Activity 展示，稳定可靠。
 */
object CrashHandler {

    private var appContext: Context? = null
    private val defaultHandler by lazy { Thread.getDefaultUncaughtExceptionHandler() }
    private val logDir: File? get() = appContext?.getExternalFilesDir("crash")

    fun install(context: Context) {
        appContext = context.applicationContext
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            val sw = StringWriter()
            throwable.printStackTrace(PrintWriter(sw))
            val log = buildLog(sw.toString())
            saveLog(log)
            showCrashReport(log)
            // 交给系统默认处理器结束进程；若无则主动结束
            defaultHandler?.uncaughtException(thread, throwable)
                ?: Process.killProcess(Process.myPid())
        }
    }

    private fun buildLog(stack: String): String {
        val ctx = appContext ?: return stack
        val version = try {
            ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName
        } catch (e: PackageManager.NameNotFoundException) { "unknown" }
        return buildString {
            append("时间: ").append(SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())).append('\n')
            append("版本: ").append(version).append('\n')
            append("机型: ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL).append('\n')
            append("系统: ").append(Build.VERSION.RELEASE).append(" (API ").append(Build.VERSION.SDK_INT).append(")\n\n")
            append(stack)
        }
    }

    private fun saveLog(log: String) {
        runCatching {
            logDir?.mkdirs()
            val f = File(logDir, "crash_${System.currentTimeMillis()}.log")
            f.writeText(log)
        }
    }

    private fun showCrashReport(log: String) {
        val ctx = appContext ?: return
        runCatching {
            val intent = Intent(ctx, CrashReportActivity::class.java).apply {
                putExtra(CrashReportActivity.EXTRA_LOG, log.take(4000))
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            }
            ctx.startActivity(intent)
        }
    }
}
