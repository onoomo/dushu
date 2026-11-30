package com.example.txtreader.ui

import android.content.Intent
import android.os.Bundle
import android.os.Process
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.txtreader.R

/**
 * 崩溃报告页。
 *
 * 原版通过 cat.ereza.customactivityoncrash 弹出崩溃界面；Kotlin 重写版
 * 用本 Activity 展示错误堆栈，避免用 Application context 弹窗导致的二次崩溃。
 */
class CrashReportActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_crash)

        findViewById<TextView>(R.id.crashLog).text =
            intent.getStringExtra(EXTRA_LOG) ?: "未知错误"

        findViewById<Button>(R.id.crashRestart).setOnClickListener {
            val launchIntent = packageManager
                .getLaunchIntentForPackage(packageName)
                ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            startActivity(launchIntent)
            finish()
            Process.killProcess(Process.myPid())
            kotlin.system.exitProcess(1)
        }
    }

    companion object {
        const val EXTRA_LOG = "crash_log"
    }
}
