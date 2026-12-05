package com.example.ui.apps

import android.annotation.SuppressLint
import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.local.AllowedWebsiteEntity
import com.example.i18n.LocalStrings
import com.example.ui.components.KidyAppTopBar
import com.example.ui.components.KidyMascot
import com.example.ui.theme.KidyDeepSky
import com.example.ui.theme.KidyInkDark
import com.example.ui.theme.KidyMint
import com.example.ui.theme.KidyPureWhite
import com.example.ui.theme.KidySoftCloud
import com.example.ui.theme.KidySoftMint
import java.util.Locale

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun KidyBrowserScreen(
    allowedWebsites: List<AllowedWebsiteEntity>,
    onBack: () -> Unit
) {
    val strings = LocalStrings.current
    var activeUrl by remember { mutableStateOf<String?>(null) }
    var isBlocked by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val allowedHosts = remember(allowedWebsites) {
        allowedWebsites.mapNotNull { site ->
            Uri.parse(site.url).host?.lowercase(Locale.US)?.removePrefix("www.")
        }
    }

    fun isUrlAllowed(uri: Uri?): Boolean {
        if (uri == null) return false
        val scheme = uri.scheme?.lowercase(Locale.US) ?: return false
        if (scheme != "https" && scheme != "http") return false
        val host = uri.host?.lowercase(Locale.US)?.removePrefix("www.") ?: return false
        return allowedHosts.any { allowed ->
            host == allowed || host.endsWith(".$allowed")
        }
    }

    BackHandler(enabled = activeUrl != null || isBlocked) {
        val wv = webViewRef
        if (isBlocked) {
            isBlocked = false
            activeUrl = null
        } else if (wv != null && wv.canGoBack()) {
            wv.goBack()
        } else {
            activeUrl = null
        }
    }

    Scaffold(
        containerColor = KidySoftCloud,
        topBar = {
            KidyAppTopBar(
                title = strings.appBrowser,
                accentColor = Color(0xFF059669),
                onBack = {
                    if (activeUrl != null || isBlocked) {
                        activeUrl = null
                        isBlocked = false
                    } else {
                        onBack()
                    }
                },
                actions = {
                    if (activeUrl != null) {
                        Surface(
                            onClick = {
                                activeUrl = null
                                isBlocked = false
                            },
                            shape = CircleShape,
                            color = KidyPureWhite.copy(alpha = 0.92f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(44.dp)
                                .testTag("browser_home_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Home,
                                    contentDescription = strings.browserGoHome,
                                    tint = KidyInkDark
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
        ) {
            if (isBlocked) {
                // Kid-friendly Blocked Page
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = Color(0xFF059669),
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = strings.browserBlockedTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = KidyInkDark,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = strings.browserBlockedBody,
                        style = MaterialTheme.typography.bodyLarge,
                        color = KidyInkDark.copy(alpha = 0.75f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = {
                            isBlocked = false
                            activeUrl = null
                        },
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(strings.browserGoHome)
                    }
                }
            } else if (activeUrl == null) {
                // Safe Bookmarks Home
                if (allowedWebsites.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        KidyMascot(size = 124.dp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = strings.browserHomeTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = KidyInkDark,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = strings.browserNoSites,
                            style = MaterialTheme.typography.bodyLarge,
                            color = KidyInkDark.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Text(
                        text = strings.browserHomeTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = KidyInkDark,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
                    )
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 150.dp),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(allowedWebsites, key = { it.id }) { site ->
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = KidyPureWhite,
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(24.dp))
                                    .clickable {
                                        isBlocked = false
                                        activeUrl = site.url
                                    }
                                    .testTag("allowed_site_${site.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(KidySoftMint)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Public,
                                            contentDescription = site.title,
                                            tint = Color(0xFF059669),
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = site.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = KidyInkDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = Uri.parse(site.url).host ?: site.url,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = KidyDeepSky,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Active Kid-Safe WebView
                if (isLoading) {
                    LinearProgressIndicator(
                        color = KidyMint,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.allowFileAccess = false
                            settings.allowContentAccess = false
                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                            settings.setSupportMultipleWindows(false)
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean {
                                    val uri = request?.url
                                    return if (isUrlAllowed(uri)) {
                                        false
                                    } else {
                                        isBlocked = true
                                        true
                                    }
                                }

                                override fun onPageStarted(
                                    view: WebView?,
                                    url: String?,
                                    favicon: android.graphics.Bitmap?
                                ) {
                                    isLoading = true
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    isLoading = false
                                }
                            }
                            webViewRef = this
                            loadUrl(activeUrl!!)
                        }
                    },
                    update = { wv ->
                        if (wv.url != activeUrl && activeUrl != null && !isBlocked) {
                            wv.loadUrl(activeUrl!!)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )

                // Kid-friendly bottom browser controls
                Surface(
                    color = KidyPureWhite,
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = { webViewRef?.takeIf { it.canGoBack() }?.goBack() },
                            shape = CircleShape,
                            color = Color(0xFFF1F5F9),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back)
                            }
                        }

                        Surface(
                            onClick = { webViewRef?.takeIf { it.canGoForward() }?.goForward() },
                            shape = CircleShape,
                            color = Color(0xFFF1F5F9),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                            }
                        }

                        Surface(
                            onClick = { webViewRef?.reload() },
                            shape = CircleShape,
                            color = Color(0xFFF1F5F9),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null)
                            }
                        }
                    }
                }
            }
        }
    }
}
