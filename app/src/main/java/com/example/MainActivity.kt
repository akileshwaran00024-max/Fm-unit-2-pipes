package com.example

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import com.example.ui.theme.HydroBlue
import com.example.ui.theme.HydroCyanSoft
import com.example.ui.theme.MyApplicationTheme
import java.io.File

private const val ASSET_NAME = "ce25c12_unit2.html"
private const val ASSET_URL = "file:///android_asset/$ASSET_NAME"
private const val EXPORT_FILE_NAME = "CE25C12_Unit2_Fluid_Kinematics_Dynamics.html"

private data class StudySection(val label: String, val tabId: String)

private val STUDY_SECTIONS = listOf(
    StudySection("1. Formula Cheat Sheet", "tab-cheatsheet"),
    StudySection("2. Concepts & Tables", "tab-concepts"),
    StudySection("3. SVG Diagrams", "tab-diagrams"),
    StudySection("4. Flow Simulator", "tab-simulator"),
    StudySection("5. Derivations & Numericals", "tab-derivations"),
    StudySection("6. Interactive Calculators", "tab-calculators"),
    StudySection("7. Practical & Activity", "tab-practical"),
    StudySection("8. Exam Q&A Bank", "tab-questions"),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                FluidGuideApp()
            }
        }
    }
}

private class StudyGuideBridge(
    private val onPrintRequested: () -> Unit,
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun printPage() {
        mainHandler.post { onPrintRequested() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FluidGuideApp() {
    val context = LocalContext.current
    var loadProgress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    var showSectionMenu by remember { mutableStateOf(false) }

    val webViewRef = remember { mutableStateOf<WebView?>(null) }

    val triggerPrint: () -> Unit = {
        val webView = webViewRef.value
        if (webView != null) {
            printWebViewAsA4(context, webView)
        }
    }

    val exportHtmlFile: () -> Unit = {
        shareStandaloneHtml(context)
    }

    val jumpToTab: (String) -> Unit = { tabId ->
        webViewRef.value?.evaluateJavascript(
            "if (window.switchStudyTab) { window.switchStudyTab('$tabId'); }",
            null,
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = HydroBlue.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(4.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.course_code),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = HydroCyanSoft,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = stringResource(R.string.unit_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = HydroCyanSoft.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                actions = {
                    Box {
                        IconButton(
                            onClick = { showSectionMenu = true },
                            modifier = Modifier.testTag("sections_menu_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = stringResource(R.string.action_quick_nav),
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        DropdownMenu(
                            expanded = showSectionMenu,
                            onDismissRequest = { showSectionMenu = false },
                        ) {
                            STUDY_SECTIONS.forEach { section ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = section.label,
                                            style = MaterialTheme.typography.bodyMedium,
                                        )
                                    },
                                    onClick = {
                                        showSectionMenu = false
                                        jumpToTab(section.tabId)
                                    },
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = exportHtmlFile,
                        modifier = Modifier.testTag("export_html_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = stringResource(R.string.action_share_html),
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    IconButton(
                        onClick = triggerPrint,
                        modifier = Modifier.testTag("print_pdf_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Print,
                            contentDescription = stringResource(R.string.action_print_pdf),
                            modifier = Modifier.size(22.dp),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
        ) {
            AnimatedVisibility(visible = isLoading) {
                LinearProgressIndicator(
                    progress = { (loadProgress.coerceIn(5, 100)) / 100f },
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.primaryContainer,
                )
            }

            StudyGuideWebView(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("study_guide_webview"),
                onWebViewReady = { webViewRef.value = it },
                onProgressChanged = { progress ->
                    loadProgress = progress
                    if (progress >= 100) {
                        isLoading = false
                    }
                },
                onPrintRequested = triggerPrint,
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun StudyGuideWebView(
    modifier: Modifier = Modifier,
    onWebViewReady: (WebView?) -> Unit,
    onProgressChanged: (Int) -> Unit,
    onPrintRequested: () -> Unit,
) {
    val context = LocalContext.current
    val webView = remember {
        WebView(context).apply {
            setBackgroundColor(android.graphics.Color.WHITE)
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                textZoom = 100
                loadWithOverviewMode = true
                useWideViewPort = true
                setSupportZoom(true)
                builtInZoomControls = true
                displayZoomControls = false
                allowFileAccess = true
                allowContentAccess = false
                @Suppress("DEPRECATION")
                allowFileAccessFromFileURLs = false
                @Suppress("DEPRECATION")
                allowUniversalAccessFromFileURLs = false
                cacheMode = WebSettings.LOAD_NO_CACHE
            }
            addJavascriptInterface(StudyGuideBridge(onPrintRequested), "AndroidBridge")
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?,
                ): Boolean {
                    val uri = request?.url?.toString() ?: return true
                    // Restrict strictly to the bundled offline study guide asset
                    return uri != ASSET_URL && !uri.startsWith("$ASSET_URL#")
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    onProgressChanged(100)
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    onProgressChanged(newProgress)
                }
            }
            loadUrl(ASSET_URL)
        }
    }

    DisposableEffect(webView) {
        onWebViewReady(webView)
        onDispose {
            onWebViewReady(null)
            webView.removeJavascriptInterface("AndroidBridge")
            webView.stopLoading()
            webView.destroy()
        }
    }

    AndroidView(
        factory = { webView },
        modifier = modifier,
    )
}

private fun printWebViewAsA4(context: Context, webView: WebView) {
    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
    val jobName = context.getString(R.string.print_job_name)
    val printAdapter = webView.createPrintDocumentAdapter(jobName)
    val attributes = PrintAttributes.Builder()
        .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
        .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
        .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
        .build()
    printManager.print(jobName, printAdapter, attributes)
}

private fun shareStandaloneHtml(context: Context) {
    runCatching {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val exportFile = File(exportDir, EXPORT_FILE_NAME)
        context.assets.open(ASSET_NAME).use { input ->
            exportFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            exportFile,
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/html"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.share_chooser_title))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(
            shareIntent,
            context.getString(R.string.share_chooser_title),
        )
        context.startActivity(chooser)
    }.onFailure {
        Toast.makeText(
            context,
            context.getString(R.string.export_error_message),
            Toast.LENGTH_SHORT,
        ).show()
    }
}
