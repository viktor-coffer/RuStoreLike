package com.viktor.rustorelike.data.installation

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import com.viktor.rustorelike.BuildConfig
import dagger.hilt.android.AndroidEntryPoint
import io.github.oshai.kotlinlogging.KotlinLogging
import javax.inject.Inject

@AndroidEntryPoint
class UninstallStatusReceiver : BroadcastReceiver() {

    @Inject
    internal lateinit var callback: UninstallStatusCallback

    override fun onReceive(context: Context, intent: Intent) {
        logger.debug { "onReceived $intent" }
        if (intent.action != ACTION) return

        val packageName = intent.getStringExtra(PackageInstaller.EXTRA_PACKAGE_NAME) ?: return
        val status =
            intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
        val message = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)
        val confirmIntent: Intent? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(Intent.EXTRA_INTENT)
        }

        callback.onUninstallStatus(packageName, status, message, confirmIntent)
    }

    companion object {
        const val ACTION = "${BuildConfig.APPLICATION_ID}.ACTION_UNINSTALL_STATUS"

        private val logger = KotlinLogging.logger { }
    }
}

interface UninstallStatusCallback {
    fun onUninstallStatus(packageName: String, status: Int, message: String?, confirmIntent: Intent?)
}