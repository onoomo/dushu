package com.example.txtreader.util

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 崩溃捕获（替代原版 cat.ereza.customactivityoncrash）。
 * 捕获未处理异常 -> 写入日志文件 -> 弹窗展示错误信息，可复制或重启应用。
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
            showCrashDialog(log)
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

    private fun showCrashDialog(log: String) {
        val ctx = appContext ?: return
        val intent = ctx.packageManager.getLaunchIntentForPackage(ctx.packageName)
        val msg = log.take(1200)
        AlertDialog.Builder(ctx)
            .setTitle("错误错误错误，方便的话请复制错误日志反馈给开发者，谢谢")
            .setMessage(msg)
            .setPositiveButton("重启应用") { _, _ ->
                intent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                ctx.startActivity(intent)
                Process.killProcess(Process.myPid())
            }
            .setNegativeButton("关闭应用") { _, _ -> Process.killProcess(Process.myPid()) }
            .setCancelable(false)
            .create()
            .apply {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) window?.setType(
                    android.view.WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                )
                show()
            }
    }
}
