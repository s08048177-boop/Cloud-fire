package com.example.ui.screens

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.Message
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.AppStrings
import com.example.data.MemoryMonitor
import com.example.data.NetworkState
import com.example.data.PreferencesRepository
import com.example.ui.theme.AlertAmber
import com.example.ui.theme.ShieldEmerald
import com.example.ui.theme.TacticalCyan

private const val DESKTOP_USER_AGENT =
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Safari/537.36"

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun CloudBrowserScreen(
    title: String,
    url: String,
    strings: AppStrings,
    networkState: NetworkState,
    cacheBytes: Long,
    defaultDesktopMode: Boolean,
    defaultLandscape: Boolean,
    onClearCache: () -> Unit,
    onExit: () -> Unit,
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    var progress by remember { mutableIntStateOf(0) }
    var desktopMode by remember { mutableStateOf(defaultDesktopMode) }
    var isLandscape by remember { mutableStateOf(defaultLandscape) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showSignInTip by remember { mutableStateOf(!url.startsWith("https://www.google.com")) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var defaultUa by remember { mutableStateOf<String?>(null) }

    val openCurrentExternally = {
        val currentUrl = webViewRef?.url ?: url
        if (PreferencesRepository.isValidHttpsUrl(currentUrl)) {
            runCatching {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse(currentUrl)).apply {
                        addCategory(Intent.CATEGORY_BROWSABLE)
                    },
                )
            }
        }
    }

    // Apply orientation while playing in cloud browser and restore on exit
    DisposableEffect(isLandscape) {
        activity?.requestedOrientation = if (isLandscape) {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
        onDispose { }
    }

    DisposableEffect(Unit) {
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            webViewRef?.apply {
                stopLoading()
                destroy()
            }
            webViewRef = null
        }
    }

    BackHandler {
        val wv = webViewRef
        if (wv != null && wv.canGoBack()) {
            wv.goBack()
        } else {
            onExit()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        // Spacious single-row toolbar so the title never truncates to "..."
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onExit,
                    modifier = Modifier.testTag("browser_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.desc_back),
                    )
                }
                Column(modifier = Modifier.weight(1f).padding(end = 4.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = buildString {
                            append(strings.browserCacheLabel(MemoryMonitor.formatBytes(cacheBytes)))
                            if (desktopMode) {
                                append(" • ")
                                append(strings.browserDesktopOn)
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = TacticalCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = { isLandscape = !isLandscape },
                    modifier = Modifier.testTag("browser_rotate_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ScreenRotation,
                        contentDescription = stringResource(R.string.desc_rotate_screen),
                        tint = if (isLandscape) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    )
                }
                IconButton(
                    onClick = openCurrentExternally,
                    modifier = Modifier.testTag("browser_external_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = stringResource(R.string.desc_open_external),
                        tint = ShieldEmerald,
                    )
                }
                Box {
                    IconButton(
                        onClick = { showMoreMenu = true },
                        modifier = Modifier.testTag("browser_more_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "More browser actions",
                        )
                    }
                    DropdownMenu(
                        expanded = showMoreMenu,
                        onDismissRequest = { showMoreMenu = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text("Open Google") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Public, contentDescription = null, tint = ShieldEmerald)
                            },
                            onClick = {
                                showMoreMenu = false
                                webViewRef?.loadUrl(PreferencesRepository.GOOGLE_HOME_URL)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(if (desktopMode) "Switch to Mobile View" else "Switch to Desktop Mode") },
                            leadingIcon = {
                                Icon(
                                    if (desktopMode) Icons.Rounded.PhoneAndroid else Icons.Rounded.DesktopWindows,
                                    contentDescription = null,
                                    tint = TacticalCyan,
                                )
                            },
                            onClick = {
                                showMoreMenu = false
                                desktopMode = !desktopMode
                                webViewRef?.let { wv ->
                                    wv.settings.userAgentString = if (desktopMode) DESKTOP_USER_AGENT else defaultUa
                                    wv.reload()
                                }
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Reload Page") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Refresh, contentDescription = null)
                            },
                            onClick = {
                                showMoreMenu = false
                                webViewRef?.reload()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Clear Temp Cache") },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.CleaningServices,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            },
                            onClick = {
                                showMoreMenu = false
                                webViewRef?.clearCache(true)
                                onClearCache()
                            },
                        )
                    }
                }
            }
        }

        // Helpful Sign-In / Captcha tip for third-party sites like EasyFun.gg
        AnimatedVisibility(visible = showSignInTip && networkState != NetworkState.OFFLINE) {
            Surface(
                color = AlertAmber.copy(alpha = 0.14f),
                border = BorderStroke(0.5.dp, AlertAmber.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = AlertAmber,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Sign-in or Captcha issue? Open in Chrome for easy 1-tap login.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Button(
                        onClick = openCurrentExternally,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ShieldEmerald,
                            contentColor = Color(0xFF002112),
                        ),
                        modifier = Modifier.testTag("tip_open_chrome_button"),
                    ) {
                        Text(
                            text = "Chrome",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    IconButton(
                        onClick = { showSignInTip = false },
                        modifier = Modifier.testTag("dismiss_signin_tip_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Dismiss tip",
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        if (progress in 1..99) {
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
        }

        if (networkState == NetworkState.OFFLINE) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(28.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WifiOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(48.dp),
                    )
                    Text(
                        text = strings.browserOfflineMsg,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Button(
                        onClick = onExit,
                        modifier = Modifier.testTag("offline_back_home_button"),
                    ) {
                        Text(strings.backToHomeBtn)
                    }
                }
            }
        } else {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        webViewRef = this
                        defaultUa = settings.userAgentString
                        CookieManager.getInstance().setAcceptCookie(true)
                        CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.cacheMode = WebSettings.LOAD_DEFAULT
                        settings.allowFileAccess = false
                        settings.allowContentAccess = false
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                        settings.useWideViewPort = true
                        settings.loadWithOverviewMode = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        settings.setSupportZoom(true)
                        settings.builtInZoomControls = true
                        settings.displayZoomControls = false
                        settings.setSupportMultipleWindows(true)
                        settings.javaScriptCanOpenWindowsAutomatically = true
                        if (desktopMode) {
                            settings.userAgentString = DESKTOP_USER_AGENT
                        }

                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                progress = newProgress
                            }

                            override fun onCreateWindow(
                                view: WebView?,
                                isDialog: Boolean,
                                isUserGesture: Boolean,
                                resultMsg: Message?,
                            ): Boolean {
                                // Hand popup OAuth/Sign-in tabs off cleanly to the system browser
                                val hitUrl = view?.hitTestResult?.extra
                                if (hitUrl != null && PreferencesRepository.isValidHttpsUrl(hitUrl)) {
                                    runCatching {
                                        ctx.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse(hitUrl)).apply {
                                                addCategory(Intent.CATEGORY_BROWSABLE)
                                            },
                                        )
                                    }
                                    return false
                                }
                                val transport = resultMsg?.obj as? WebView.WebViewTransport ?: return false
                                val tempView = WebView(ctx)
                                tempView.webViewClient = object : WebViewClient() {
                                    override fun shouldOverrideUrlLoading(
                                        v: WebView?,
                                        req: WebResourceRequest?,
                                    ): Boolean {
                                        val target = req?.url?.toString().orEmpty()
                                        if (PreferencesRepository.isValidHttpsUrl(target)) {
                                            runCatching {
                                                ctx.startActivity(
                                                    Intent(Intent.ACTION_VIEW, Uri.parse(target)).apply {
                                                        addCategory(Intent.CATEGORY_BROWSABLE)
                                                    },
                                                )
                                            }
                                        }
                                        tempView.destroy()
                                        return true
                                    }
                                }
                                transport.webView = tempView
                                resultMsg.sendToTarget()
                                return true
                            }
                        }
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?,
                            ): Boolean {
                                val target = request?.url?.toString().orEmpty()
                                // Google blocks OAuth login inside embedded WebViews; open in Chrome instead
                                if (target.startsWith("https://accounts.google.com/", ignoreCase = true)) {
                                    runCatching {
                                        ctx.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse(target)).apply {
                                                addCategory(Intent.CATEGORY_BROWSABLE)
                                            },
                                        )
                                    }
                                    return true
                                }
                                return !target.startsWith("https://", ignoreCase = true)
                            }
                        }
                        if (PreferencesRepository.isValidHttpsUrl(url)) {
                            loadUrl(url)
                        }
                    }
                },
            )
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
