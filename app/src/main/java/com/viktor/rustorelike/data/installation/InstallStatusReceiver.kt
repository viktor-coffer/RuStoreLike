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
class InstallStatusReceiver : BroadcastReceiver() {

    @Inject
    internal lateinit var callback: InstallStatusCallback

    override fun onReceive(context: Context, intent: Intent) {
        logger.debug { "onReceived $intent" }
        if (intent.action != ACTION) return

        val sessionId = intent.getIntExtra(EXTRA_SESSION_ID, -1).takeIf { it != -1 } ?: return
        val status =
            intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
        val message = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)
        val confirmIntent: Intent? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(Intent.EXTRA_INTENT)
        }

        callback.onInstallStatus(sessionId, status, message, confirmIntent)
    }

    companion object {
        const val ACTION = "${BuildConfig.APPLICATION_ID}.ACTION_INSTALL_STATUS"
        const val EXTRA_SESSION_ID = "extra_session_id"

        private val logger = KotlinLogging.logger { }
    }
}

/** Внутренний контракт: BroadcastReceiver → Repository. */
internal interface InstallStatusCallback {
    fun onInstallStatus(
        sessionId: Int,
        status: Int,
        message: String?,
        confirmIntent: Intent?,
    )
}