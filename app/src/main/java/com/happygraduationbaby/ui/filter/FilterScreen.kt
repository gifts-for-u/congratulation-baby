package com.happygraduationbaby.ui.filter

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.accompanist.systemuicontroller.SystemUiController
import com.happygraduationbaby.R
import com.happygraduationbaby.ui.theme.Surface
import com.happygraduationbaby.ui.theme.OnSurface
import com.happygraduationbaby.ui.theme.Primary
import com.happygraduationbaby.ui.theme.Secondary
import kotlinx.coroutines.launch

private const val TIKTOK_URL = "https://www.tiktok.com/@your_username/ar-filter-placeholder"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterScreen(
    onNavigateUp: () -> Unit,
    systemUiController: SystemUiController,
    onFilterLaunched: (Boolean) -> Unit = {}
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var launchAttempts by remember { mutableStateOf(0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        systemUiController.setStatusBarColor(Surface, darkIcons = true)
        systemUiController.setNavigationBarColor(Surface, darkIcons = true)
    }

    LaunchedEffect(launchAttempts) {
        val result = launchTikTokIntent(context, onFilterLaunched)
        if (result is LaunchResult.Error) {
            errorMessage = result.message
            scope.launch { snackbarHostState.showSnackbar(result.message) }
        } else {
            errorMessage = null
        }
    }

    Scaffold(
        containerColor = Surface,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "Filter AR") },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowBack,
                            contentDescription = stringResource(id = R.string.content_description_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Surface,
                    navigationIconContentColor = OnSurface,
                    titleContentColor = OnSurface
                )
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
                .background(Surface),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.filter_cover),
                contentDescription = stringResource(id = R.string.filter_cover_description),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Kamu akan diarahkan ke TikTok untuk mencoba filter spesial kelulusan. Jika TikTok tidak terbuka otomatis, tap tombol di bawah ini.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = OnSurface
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = TIKTOK_URL,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                color = Primary,
                textAlign = TextAlign.Center
            )
            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = errorMessage ?: "",
                    color = Secondary,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            OutlinedButton(
                onClick = { launchAttempts++ },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Secondary)
            ) {
                Text(text = "Coba lagi", style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

private sealed interface LaunchResult {
    data object Success : LaunchResult
    data class Error(val message: String) : LaunchResult
}

private fun launchTikTokIntent(
    context: Context,
    onFilterLaunched: (Boolean) -> Unit
): LaunchResult {
    val uri = Uri.parse(TIKTOK_URL)
    val baseIntent = Intent(Intent.ACTION_VIEW, uri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
    }

    val resolvedIntent = resolveTikTokIntent(context.packageManager, baseIntent)

    return try {
        context.startActivity(resolvedIntent)
        onFilterLaunched(true)
        LaunchResult.Success
    } catch (exception: ActivityNotFoundException) {
        onFilterLaunched(false)
        LaunchResult.Error("Tidak dapat membuka TikTok. Pastikan aplikasinya terpasang atau coba browser.")
    } catch (exception: Exception) {
        onFilterLaunched(false)
        LaunchResult.Error(exception.message ?: "Terjadi kesalahan saat membuka filter.")
    }
}

private fun resolveTikTokIntent(packageManager: PackageManager, intent: Intent): Intent {
    val activities = packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
    val preferred = activities.firstOrNull { it.activityInfo.packageName.contains("tiktok", ignoreCase = true) }

    return if (preferred != null) {
        Intent(intent).setClassName(preferred.activityInfo.packageName, preferred.activityInfo.name)
    } else {
        intent
    }
}
