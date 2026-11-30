package com.example.txtreader

import android.app.Application
import com.example.txtreader.util.CrashHandler

/**
 * 简单读书 Application。
 *
 * 反编译自原版的 MyApplication：原版在 onCreate 中初始化
 * cat.ereza.customactivityoncrash 崩溃捕获库。Kotlin 重写版使用
 * 自实现的 [CrashHandler]，功能一致：捕获未处理异常、写日志、提供重启入口。
 */
class DushuApp : Application() {

    override fun onCreate() {
        super.onCreate()
        CrashHandler.install(this)
    }
}
