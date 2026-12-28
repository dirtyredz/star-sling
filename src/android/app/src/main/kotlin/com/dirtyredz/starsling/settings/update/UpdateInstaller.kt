package com.dirtyredz.starsling.settings.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.dirtyredz.starsling.session.GameViewModel
import com.dirtyredz.starsling.session.StarSlingApplication
import java.io.File

private class UpdateInstaller(
    private val context: Context,
    private val permission: (Intent) -> Unit,
    private val open: (Intent) -> Unit
) : Installer {
    override fun allowed() = context.packageManager.canRequestPackageInstalls()

    override fun requestPermission() {
        permission(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}")))
    }

    override fun install(file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.updates", file)
        open(Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
    }
}

@Composable
internal fun PhoneUpdates(model: GameViewModel, canInstall: Boolean) {
    val flow = model.getApplication<StarSlingApplication>().updates
    DisposableEffect(model) {
        onDispose {
            if (!model.settings.covered) flow.close(model)
        }
    }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    fun eligible() = model.settings.canInstall(model.screen) && lifecycle.currentState == Lifecycle.State.RESUMED
    val viewer = rememberLauncherForActivityResult(StartActivityForResult()) { flow.installerReturned() }
    val context = LocalContext.current
    val permission = rememberLauncherForActivityResult(StartActivityForResult()) {
        if (lifecycle.currentState == Lifecycle.State.RESUMED) {
            flow.permissionReturned(UpdateInstaller(context, {}, viewer::launch), eligible())
        }
    }
    val installer = UpdateInstaller(context, permission::launch, viewer::launch)
    LifecycleResumeEffect(flow) {
        flow.permissionReturned(installer, eligible())
        onPauseOrDispose { }
    }
    UpdatePanel(flow, model, canInstall) { if (eligible()) flow.install(installer) }
}
