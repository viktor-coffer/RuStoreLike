package com.viktor.rustorelike

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.viktor.rustorelike.presentation.navigation.NavigatedApp
import com.viktor.rustorelike.presentation.services.ApkInstallationService
import com.viktor.rustorelike.presentation.theme.RuStoreTheme
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current

            // Состояние для хранения appId, пока ждем ответа пользователя в диалоге
            var pendingAppId by remember { mutableStateOf<String?>(null) }

            val permissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission(),
            ) { isGranted ->
                if (isGranted) {
                    pendingAppId?.let { id ->
                        startApkInstallationService(id)
                    }
                } else {
                    // Разрешение не выдано.
                }
            }

            RuStoreTheme {
                Surface {
                    NavigatedApp(
                        onDownloadClick = { appId ->
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                val hasPermission = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS,
                                ) == PackageManager.PERMISSION_GRANTED

                                if (hasPermission) {
                                    startApkInstallationService(appId)
                                } else {
                                    pendingAppId = appId
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            } else {
                                startApkInstallationService(appId)
                            }
                        },
                        onOpenClick = { packageName ->
                            Log.d("A", "onOpenClick $packageName")
                            context.packageManager.getLaunchIntentForPackage(packageName)
                                .also {
                                    Log.d("AAA", "onOpenClick $it")
                                }
                                ?.let(context::startActivity)
                        },
                    )
                }
            }
        }
    }

    private fun startApkInstallationService(appId: String) {
        val intent = Intent(this, ApkInstallationService::class.java).apply {
            putExtra(ApkInstallationService.EXTRA_APP_ID, appId)
        }
        ContextCompat.startForegroundService(this, intent)
    }
}

