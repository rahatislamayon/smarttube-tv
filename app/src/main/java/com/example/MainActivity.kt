package com.example

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.webkit.*
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.key.*
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.MyApplicationTheme
import java.io.ByteArrayInputStream
import java.net.URLEncoder

// --- Data Models and Enums ---

object AdBlocker {
    private val AD_DOMAINS = hashSetOf(
        "doubleclick.net",
        "googleadservices.com",
        "googlesyndication.com",
        "moatads.com",
        "adservice.google.com",
        "adservice.google.com.bd",
        "google-analytics.com",
        "pagead2.googlesyndication.com",
        "pubads.g.doubleclick.net",
        "securepubads.g.doubleclick.net",
        "/get_midroll_info",
        "ad_type=",
        "ad_tag="
    )

    fun isAdUrl(url: String): Boolean {
        return AD_DOMAINS.any { url.contains(it) }
    }
}

enum class PlayerState {
    EXPANDED, MINIMIZED, HIDDEN
}

class WebAppInterface(
    val onAdBlockedCallback: () -> Unit,
    val onVisualAdBlockedCallback: () -> Unit
) {
    @JavascriptInterface
    fun onAdBlocked() {
        onAdBlockedCallback()
    }

    @JavascriptInterface
    fun onVisualAdBlocked() {
        onVisualAdBlockedCallback()
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MainScreen(this)
        }
    }
}

class Trans(val isBangla: Boolean) {
    val appTitle = if (isBangla) "SmartTube TV" else "SmartTube TV"
    val subtitle = if (isBangla) "বিজ্ঞাপনহীন ভিডিও অভিজ্ঞতা" else "Ad-Free Video Experience"
    val searchPlaceholder = if (isBangla) "YouTube এ খুঁজুন..." else "Search on YouTube..."
    val searchBtn = if (isBangla) "খুঁজুন" else "Search"
    val featuresHeader = if (isBangla) "বৈশিষ্ট্য" else "FEATURES"
    val linksHeader = if (isBangla) "লিঙ্ক" else "LINKS"
    val navHome = if (isBangla) "হোম" else "Home"
    val navMusic = if (isBangla) "মিউজিক" else "Music"
    val settingsHeader = if (isBangla) "সেটিংস সমূহ" else "SETTINGS"
    val settingsHeaderShort = if (isBangla) "সেটিংস" else "Settings"
    val adBlockTitle = if (isBangla) "অ্যাড ব্লকার" else "Ad Blocker"
    val adBlockSubActive = if (isBangla) "ব্লকার সক্রিয় আছে" else "Engine Protective Active"
    val adBlockSubInactive = if (isBangla) "ব্লকার বন্ধ আছে" else "Filtering Disabled"
    val langTitle = if (isBangla) "ভাষা (Language)" else "App Language"
    val langDescActive = if (isBangla) "বাংলা ভাষা সক্রিয়" else "Bangla View Active"
    val langDescInactive = if (isBangla) "English Active" else "English Active"
    val themeTitle = if (isBangla) "ডার্ক মোড" else "Dark Theme"
    val themeDescActive = if (isBangla) "ডার্ক থিম সক্রিয়" else "OLED Black Active"
    val themeDescInactive = if (isBangla) "লাইট থিম সক্রিয়" else "Day Light Active"
    val userGuideBtn = if (isBangla) "ব্যবহার বিধি" else "Usage Guide"
    val adHeaderActive = if (isBangla) "সংরক্ষণ মোড সক্রিয়" else "SHIELD MOD ACTIVE"
    val adHeaderInactive = if (isBangla) "নিরাপত্তা বন্ধ" else "PROTECTION OFF"
    val blockedAdsCountText = if (isBangla) "আটকানো বিজ্ঞাপন: " else "Blocked Network: "
    val visualBlockedAdsCountText = if (isBangla) "অদৃশ্য করা এলিমেন্ট: " else "Visual Cleanup: "
    val guideHeader = if (isBangla) "রিমোট কন্ট্রোল গাইড" else "REMOTE CONTROL GUIDE"
    val guideKeyDpad = if (isBangla) "D-Pad / নেভিগেশন" else "D-Pad / Navigation"
    val guideKeyDpadDesc = if (isBangla) "মেনু এবং ভিডিওর মধ্যে চলাচলের জন্য" else "Navigate between menus and videos"
    val guideKeyOk = if (isBangla) "OK / Center" else "OK / Center Button"
    val guideKeyOkDesc = if (isBangla) "নির্বাচন বা ভিডিও প্লে করতে" else "Select item or play video"
    val guideKeyBack = if (isBangla) "Back / ফিরে যান" else "Back Button"
    val guideKeyBackDesc = if (isBangla) "পিছনে যেতে বা প্লেয়ার কমাতে" else "Go back or minimize player"
    val closeBtn = if (isBangla) "বন্ধ করুন" else "CLOSE GUIDE"

    companion object {
        const val AD_BLOCK_SCRIPT = """
            (function() {
                function checkAndSkipAds() {
                    try {
                        const video = document.querySelector('video');
                        const adShowing = document.querySelector('.ad-showing, .ad-interrupting');
                        const skipBtn = document.querySelector('.ytp-ad-skip-button, .ytp-skip-ad-button, .ytp-ad-skip-button-modern');
                        
                        if (adShowing && video) {
                            video.currentTime = video.duration || 999;
                            if (skipBtn) skipBtn.click();
                        }
                        
                        // Enhanced Visual Ad Removal & Parent Collapsing
                        const adSelectors = [
                            'ytm-promoted-video-renderer', '#player-ads', '#masthead-ad', '#header-ad',
                            '.ytd-player-legacy-ad-renderer', '.ytp-ad-overlay-container',
                            'ytm-companion-ad-renderer', 'ytm-ad-slot', 'ytd-promoted-sparkles-web-renderer',
                            'ytd-display-ad-renderer', '#panels.ytd-watch-flexy', 'ytm-promoted-item-renderer',
                            'ytm-survey-overlay-renderer', '.ytp-ad-progress-list', 'ytm-statement-banner-renderer',
                            'ytm-masthead-ad-v3-renderer', 'ad-slot-renderer', 'ytm-promoted-sparkles-web-renderer'
                        ];
                        adSelectors.forEach(s => {
                            const elements = document.querySelectorAll(s);
                            elements.forEach(el => {
                                let parent = el.closest('ytm-rich-item-renderer, ytm-item-section-renderer');
                                if (parent) {
                                    parent.style.setProperty('display', 'none', 'important');
                                    parent.style.setProperty('height', '0', 'important');
                                    parent.style.setProperty('margin', '0', 'important');
                                    parent.style.setProperty('padding', '0', 'important');
                                }
                                el.remove();
                                if (window.AdBlockerInterface) window.AdBlockerInterface.onVisualAdBlocked();
                            });
                        });

                        // Annoyance cleaning
                        const annoyances = ['ytm-mealbar-promo-renderer', 'ytm-upsell-dialog-renderer', '#interstitial', 'tp-yt-paper-dialog', 'ytd-popup-container', 'ytm-consent-bump-renderer'];
                        annoyances.forEach(s => document.querySelectorAll(s).forEach(el => el.remove()));
                    } catch (err) {}
                }
                if (!window.adBlockerIntervalSet) {
                    window.adBlockerIntervalSet = true;
                    setInterval(checkAndSkipAds, 500);
                }
            })();
        """

        const val VIDEO_SCALING_SCRIPT = """
            (function() {
                function applyFixes() {
                    const head = document.head || document.getElementsByTagName('head')[0];
                    const body = document.body || document.getElementsByTagName('body')[0];
                    if (!head || !body) return;
                    
                    try {
                        const metas = document.getElementsByTagName('meta');
                        for (let i = metas.length - 1; i >= 0; i--) {
                            if (metas[i].name === "viewport") {
                                metas[i].parentNode.removeChild(metas[i]);
                            }
                        }
                        const meta = document.createElement('meta');
                        meta.name = "viewport";
                        meta.content = "width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no, viewport-fit=cover";
                        head.appendChild(meta);
                    } catch (e) {}

                    try {
                        let style = document.getElementById('scaling-fix-style');
                        if (!style) {
                            style = document.createElement('style');
                            style.id = 'scaling-fix-style';
                            head.appendChild(style);
                        }
                        
                        style.textContent = `
                            html, body { 
                                background: #000000 !important; 
                                color: white !important; 
                                margin: 0 !important; 
                                padding: 0 !important; 
                                width: 100% !important; 
                                min-width: 100% !important;
                                min-height: 100vh !important;
                                overflow-x: hidden !important;
                                display: block !important;
                                position: relative !important;
                                scrollbar-width: none !important;
                                -webkit-text-size-adjust: 100% !important;
                            }
                            html::-webkit-scrollbar, body::-webkit-scrollbar { display: none !important; }

                            /* Zero-flicker ad suppression & Collapsing */
                            ytm-promoted-video-renderer, ytm-ad-slot, ytm-companion-ad-renderer, 
                            #player-ads, #masthead-ad, .ytd-player-legacy-ad-renderer, 
                            .ytp-ad-overlay-container, ytd-promoted-sparkles-web-renderer, 
                            ytm-mealbar-promo-renderer, ytm-upsell-dialog-renderer,
                            ytm-promoted-item-renderer, ytm-survey-overlay-renderer,
                            ytd-display-ad-renderer, .ytp-ad-progress-list,
                            ytm-statement-banner-renderer, ytm-masthead-ad-v3-renderer,
                            ad-slot-renderer {
                                display: none !important;
                                visibility: hidden !important;
                                height: 0 !important;
                                min-height: 0 !important;
                                max-height: 0 !important;
                                margin: 0 !important;
                                padding: 0 !important;
                                overflow: hidden !important;
                                pointer-events: none !important;
                            }
                            
                            /* Collapse parent containers of ads */
                            ytm-rich-item-renderer:has(ytm-ad-slot), 
                            ytm-item-section-renderer:has(ytm-ad-slot),
                            ytm-rich-item-renderer:has(ad-slot-renderer),
                            ytm-item-section-renderer:has(ad-slot-renderer) {
                                display: none !important;
                                height: 0 !important;
                                margin: 0 !important;
                                padding: 0 !important;
                            }

                            /* Mobile-specific Visibility Fixes - Critical for Black Screen Fix */
                            ytd-app, ytm-app, #app, #content, #master-container, ytm-browse, ytm-watch, #page-manager, .player-container, #player-container-id, #movie_player, .html5-video-player, .html5-video-container, ytm-player, .ytm-player-video-container { 
                                display: block !important; 
                                visibility: visible !important; 
                                opacity: 1 !important; 
                                width: 100% !important;
                            }
                            
                            /* Ensure video surface is visible and not blocked by background */
                            video, .video-stream, .html5-main-video {
                                display: block !important;
                                visibility: visible !important;
                                opacity: 1 !important;
                                background: transparent !important;
                                background-color: transparent !important;
                                z-index: 1 !important;
                            }
                            
                            #player, #player-container, #player-container-id, .player-container, .html5-video-player, .html5-video-container, #movie_player, ytm-player {
                                background: transparent !important;
                                background-color: transparent !important;
                            }

                            /* Masthead & Navigation Fit */
                            ytm-masthead, #masthead-container, .ytm-masthead-shared-header {
                                width: 100% !important;
                                left: 0 !important;
                                position: sticky !important;
                                top: 0 !important;
                                z-index: 2000 !important;
                            }

                            /* Prevent horizontal overflow strictly */
                            * {
                                max-width: 100% !important;
                                box-sizing: border-box !important;
                            }
                            
                            /* Video Aspect Ratio Enforcement (16:9) for Mobile */
                            .player-container, #player-container-id {
                                width: 100% !important;
                                aspect-ratio: 16 / 9 !important;
                                background: transparent !important;
                            }

                            video {
                                width: 100% !important;
                                height: 100% !important;
                                object-fit: contain !important;
                            }
                            
                            /* Shorts Player Scaling & Centering Fix */
                            ytm-shorts-player, .reel-video-container, .ytm-shorts-player-video-container, #shorts-container {
                                height: 100% !important;
                                width: 100% !important;
                                display: block !important;
                                background: transparent !important;
                            }

                            ytm-shorts-player video, 
                            .ytm-shorts-player-video-container video,
                            .reel-video-container video {
                                width: 100% !important;
                                height: 100% !important;
                                object-fit: cover !important;
                            }
                            
                            /* Fix for bottom nav fit */
                            ytm-pivot-bar-renderer {
                                width: 100% !important;
                                bottom: 0 !important;
                                position: fixed !important;
                            }

                            /* Ensure no loading screens block content */
                            #loading-overlay, .ytm-loading-screen, .loading-screen {
                                display: none !important;
                            }

                            /* Force touch actions for native YT gestures */
                            .video-stream, video, .player-container, #player-container-id, .ytm-shorts-player {
                                touch-action: auto !important;
                                overscroll-behavior-y: contain !important;
                            }
                        `;
                            
                            /* Fix for bottom nav fit */
                            ytm-pivot-bar-renderer {
                                width: 100% !important;
                                bottom: 0 !important;
                                position: fixed !important;
                            }

                            /* Ensure no loading screens block content */
                            #loading-overlay, .ytm-loading-screen, .loading-screen {
                                display: none !important;
                            }

                            /* Force touch actions for native YT gestures */
                            .video-stream, video, .player-container, #player-container-id, .ytm-shorts-player {
                                touch-action: auto !important;
                                overscroll-behavior-y: contain !important;
                            }
                        `;
                    } catch (err) {}
                    
                    window.dispatchEvent(new Event('resize'));
                }
                
                if (!window.scalingFixIntervalSet) {
                    window.scalingFixIntervalSet = true;
                    applyFixes();
                    setInterval(applyFixes, 1000);
                }
            })();
        """

    }
}

@Composable
fun HomeFeed(
    isActive: Boolean,
    isAdBlockActive: Boolean,
    onAdBlocked: () -> Unit,
    onVisualAdBlocked: () -> Unit,
    onVideoClick: (String) -> Unit,
    onWebViewCreated: (WebView) -> Unit
) {
    var backgroundWebView by remember { mutableStateOf<WebView?>(null) }

    // User Agent Constants
    val mobileUserAgent = "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Mobile Safari/537.36"
    
    LaunchedEffect(isActive) {
        if (isActive) {
            backgroundWebView?.onResume()
            backgroundWebView?.resumeTimers()
        } else {
            backgroundWebView?.onPause()
            backgroundWebView?.pauseTimers()
        }
    }

    AndroidView(
        factory = { ctx ->
            val container = FrameLayout(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
            val webView = WebView(ctx).apply {
                setLayerType(View.LAYER_TYPE_HARDWARE, null)
                onWebViewCreated(this)
                backgroundWebView = this
                isFocusable = true
                isFocusableInTouchMode = true
                setInitialScale(100)
                scrollBarStyle = View.SCROLLBARS_OUTSIDE_OVERLAY
                isScrollbarFadingEnabled = true
                
                @SuppressLint("ClickableViewAccessibility")
                setOnTouchListener { v, event ->
                    v.parent.requestDisallowInterceptTouchEvent(true)
                    if (event.action == android.view.MotionEvent.ACTION_UP) {
                        v.performClick()
                    }
                    false
                }

                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    databaseEnabled = true
                    setSupportZoom(false)
                    builtInZoomControls = false
                    displayZoomControls = false
                    useWideViewPort = true
                    loadWithOverviewMode = true
                    userAgentString = mobileUserAgent
                    mediaPlaybackRequiresUserGesture = false
                    javaScriptCanOpenWindowsAutomatically = true
                    mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                    allowFileAccess = true
                    allowContentAccess = true
                    setGeolocationEnabled(false)
                    setOffscreenPreRaster(true)
                }
                
                addJavascriptInterface(
                    WebAppInterface(onAdBlocked, onVisualAdBlocked),
                    "AdBlockerInterface"
                )

                webChromeClient = object : WebChromeClient() {
                    private var mCustomView: View? = null

                    override fun getDefaultVideoPoster(): Bitmap? {
                        return Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
                    }

                    override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                        android.util.Log.d("WebViewConsole", "${consoleMessage?.message()} -- From line ${consoleMessage?.lineNumber()} of ${consoleMessage?.sourceId()}")
                        return true
                    }

                    override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                        if (mCustomView != null) { onHideCustomView(); return }
                        mCustomView = view
                        this@apply.visibility = View.GONE
                        container.addView(mCustomView, FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        ))
                    }
                    override fun onHideCustomView() {
                        if (mCustomView == null) return
                        container.removeView(mCustomView)
                        mCustomView = null
                        this@apply.visibility = View.VISIBLE
                    }
                }

                webViewClient = object : WebViewClient() {
                    override fun shouldInterceptRequest(
                        view: WebView?,
                        url: String?
                    ): WebResourceResponse? {
                        if (isAdBlockActive && url != null && AdBlocker.isAdUrl(url)) {
                            android.util.Log.d("AdBlocker", "Blocked: $url")
                            view?.post { onAdBlocked() }
                            return WebResourceResponse(
                                "text/plain",
                                "utf-8",
                                ByteArrayInputStream(ByteArray(0))
                            )
                        }
                        return super.shouldInterceptRequest(view, url)
                    }

                    override fun shouldInterceptRequest(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): WebResourceResponse? {
                        val url = request?.url?.toString()
                        if (isAdBlockActive && url != null && AdBlocker.isAdUrl(url)) {
                            android.util.Log.d("AdBlocker", "Blocked: $url")
                            view?.post { onAdBlocked() }
                            return WebResourceResponse(
                                "text/plain",
                                "utf-8",
                                ByteArrayInputStream(ByteArray(0))
                            )
                        }
                        return super.shouldInterceptRequest(view, request)
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        if (isAdBlockActive) {
                            view?.evaluateJavascript(Trans.AD_BLOCK_SCRIPT, null)
                        }
                        view?.evaluateJavascript(Trans.VIDEO_SCALING_SCRIPT, null)
                    }

                    override fun onLoadResource(view: WebView?, url: String?) {
                        super.onLoadResource(view, url)
                        if (isAdBlockActive) {
                            view?.evaluateJavascript(Trans.AD_BLOCK_SCRIPT, null)
                        }
                    }

                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        val url = request?.url?.toString() ?: return false
                        if (url.contains("watch?v=")) {
                            onVideoClick(url)
                            return true
                        }
                        return false
                    }
                }
                loadUrl("https://m.youtube.com?app=m&persist_app=1")
            }
            container.addView(webView)
            container
        },
        modifier = Modifier.fillMaxSize()
    )
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MainScreen(activity: ComponentActivity, modifier: Modifier = Modifier) {
    var webViewInstance by remember { mutableStateOf<WebView?>(null) }
    var homeWebView by remember { mutableStateOf<WebView?>(null) }
    var currentUrl by remember { mutableStateOf("https://m.youtube.com?app=m&persist_app=1") }
    
    val sharedPrefs = remember { activity.getSharedPreferences("app_settings", Context.MODE_PRIVATE) }
    var isAdBlockActive by remember { mutableStateOf(sharedPrefs.getBoolean("ad_block_active", true)) }
    
    var blockedAdCount by remember { mutableIntStateOf(0) }
    var visualBlockedAdCount by remember { mutableIntStateOf(0) }
    var isWebFullscreen by remember { mutableStateOf(false) }
    var hideCustomViewAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    
    var playerState by remember { mutableStateOf(PlayerState.HIDDEN) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    
    var searchQuery by remember { mutableStateOf("") }
    var showHelpDialog by remember { mutableStateOf(false) }
    var isSidebarVisible by remember { mutableStateOf(false) }
    var isBangla by remember { mutableStateOf(sharedPrefs.getBoolean("is_bangla", true)) }
    var isDarkMode by remember { mutableStateOf(sharedPrefs.getBoolean("is_dark_mode", true)) }
    
    val focusRequester = remember { FocusRequester() }
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current

    val trans = Trans(isBangla)

    // Premium dynamic custom styling tokens
    val spaceBlack = if (isDarkMode) Color(0xFF0F0F12) else Color(0xFFF4F5FA)
    val cardGray = if (isDarkMode) Color(0xFF1E1E24) else Color(0xFFFFFFFF)
    val textLight = if (isDarkMode) Color(0xFFF1F1F3) else Color(0xFF121214)
    val textMuted = if (isDarkMode) Color(0xFF9E9EA8) else Color(0xFF6A6A74)
    val ytRed = Color(0xFFFF0033)
    val shieldGreen = Color(0xFF10B981)


    // User Agent Constants
    val mobileUserAgent = "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Mobile Safari/537.36"

    // Multi-staged dynamic JavaScript injector for ad-blocking and skip acceleration
    val adBlockScript = Trans.AD_BLOCK_SCRIPT


    // Handle mini-player JS mode
    LaunchedEffect(playerState, webViewInstance) {
        webViewInstance?.evaluateJavascript("if(window.setMiniPlayerMode) window.setMiniPlayerMode(${playerState == PlayerState.MINIMIZED});", null)
    }

    // Handle viewport adjustments for Mobile (Force Mobile View)
    LaunchedEffect(webViewInstance) {
        webViewInstance?.let { webView ->
            if (playerState != PlayerState.HIDDEN) {
                if (webView.settings.userAgentString != mobileUserAgent) {
                    webView.settings.userAgentString = mobileUserAgent
                    webView.settings.useWideViewPort = true
                    webView.settings.loadWithOverviewMode = true
                    
                    CookieManager.getInstance().flush()
                    
                    val currentUrl = webView.url ?: ""
                    val mobileParam = "app=m&persist_app=1"

                    if (!currentUrl.contains("m.youtube.com") && currentUrl.contains("www.youtube.com")) {
                        var newUrl = currentUrl.replace("www.youtube.com", "m.youtube.com")
                        newUrl += if (newUrl.contains("?")) "&$mobileParam" else "?$mobileParam"
                        webView.loadUrl(newUrl)
                    } else if (currentUrl.isEmpty() || currentUrl == "about:blank") {
                        webView.loadUrl("https://m.youtube.com?$mobileParam")
                    }
                }
            }
        }
    }

    var lastBackPressTime by remember { mutableStateOf(0L) }

    // Capture hardware Back button clicks on Android / Google TV remotes smoothly
    BackHandler(enabled = true) {
        val currentTime = System.currentTimeMillis()
        if (isWebFullscreen) {
            hideCustomViewAction?.invoke()
        } else if (isSidebarVisible) {
            isSidebarVisible = false
        } else if (playerState == PlayerState.EXPANDED) {
            if (webViewInstance?.canGoBack() == true) {
                webViewInstance?.goBack()
            } else {
                playerState = PlayerState.MINIMIZED
            }
        } else if (playerState == PlayerState.MINIMIZED) {
            playerState = PlayerState.HIDDEN
            webViewInstance?.loadUrl("about:blank")
        } else {
            if (homeWebView?.canGoBack() == true) {
                homeWebView?.goBack()
            } else {
                activity.finish()
            }
        }
        lastBackPressTime = currentTime
    }

    MyApplicationTheme(darkTheme = isDarkMode) {
        Scaffold(
            modifier = modifier
                .fillMaxSize()
                .onKeyEvent { event ->
                    if (event.nativeKeyEvent.action == android.view.KeyEvent.ACTION_DOWN) {
                        when (event.nativeKeyEvent.keyCode) {
                            android.view.KeyEvent.KEYCODE_DPAD_LEFT -> {
                                if (!isSidebarVisible) {
                                    isSidebarVisible = true
                                    true
                                } else false
                            }
                            android.view.KeyEvent.KEYCODE_MENU -> {
                                isSidebarVisible = !isSidebarVisible
                                true
                            }
                            else -> false
                        }
                    } else false
                },
            containerColor = spaceBlack,
            bottomBar = {
                // No bottom bar to keep single column layout clean
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Background Layer: Home Feed / Main UI Content
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    // Header (Visible when player is not expanded)
                    AnimatedVisibility(
                        visible = playerState != PlayerState.EXPANDED,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                FocusableTextIconButton(
                                    text = "☰",
                                    onClick = { isSidebarVisible = !isSidebarVisible },
                                    tagId = "sidebar_toggle_button",
                                    isDarkMode = isDarkMode
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = trans.appTitle,
                                    color = textLight,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    maxLines = 1
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                FocusableIconButton(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Refresh",
                                    onClick = { 
                                        if (playerState != PlayerState.HIDDEN) webViewInstance?.reload()
                                        else homeWebView?.reload()
                                    },
                                    tagId = "action_refresh_button",
                                    isDarkMode = isDarkMode
                                )
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxSize()) {
                        // Side-by-side Sidebar
                        AnimatedVisibility(
                            visible = isSidebarVisible,
                            enter = slideInHorizontally(animationSpec = tween(300)) { -it } + fadeIn(),
                            exit = slideOutHorizontally(animationSpec = tween(300)) { -it } + fadeOut()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(240.dp) // Wider sidebar for labels
                                    .background(cardGray)
                                    .border(1.dp, if (isDarkMode) Color(0xFF23232C) else Color(0xFFE2E2EC), RoundedCornerShape(0.dp)),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                SidebarContent(
                                    trans = trans,
                                    isAdBlockActive = isAdBlockActive,
                                    onAdBlockActiveChange = { active ->
                                        isAdBlockActive = active
                                        sharedPrefs.edit().putBoolean("ad_block_active", active).apply()
                                    },
                                    isBangla = isBangla,
                                    onBanglaChange = { 
                                        isBangla = it
                                        sharedPrefs.edit().putBoolean("is_bangla", it).apply()
                                    },
                                    isDarkMode = isDarkMode,
                                    onDarkModeChange = { 
                                        isDarkMode = it
                                        sharedPrefs.edit().putBoolean("is_dark_mode", it).apply()
                                    },
                                    onHomeClick = {
                                        currentUrl = "https://m.youtube.com?app=m&persist_app=1"
                                        homeWebView?.loadUrl(currentUrl)
                                    },
                                    onHelpClick = { showHelpDialog = true },
                                    blockedAdCount = blockedAdCount,
                                    visualBlockedAdCount = visualBlockedAdCount,
                                    ytRed = ytRed,
                                    shieldGreen = shieldGreen,
                                    textLight = textLight,
                                    textMuted = textMuted,
                                    cardGray = cardGray
                                )
                            }
                        }

                        // Main Content (HomeFeed) with Green Border
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(8.dp)
                                .border(2.dp, shieldGreen, RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                                .onFocusChanged { 
                                    if (it.isFocused) {
                                        homeWebView?.requestFocus()
                                    }
                                }
                                .focusable()
                                .onKeyEvent { event ->
                                    // If at the edge of WebView, allow focus to move back to sidebar
                                    if (event.nativeKeyEvent.action == android.view.KeyEvent.ACTION_DOWN &&
                                        event.nativeKeyEvent.keyCode == android.view.KeyEvent.KEYCODE_DPAD_LEFT &&
                                        !isSidebarVisible) {
                                        isSidebarVisible = true
                                        true
                                    } else false
                                }
                        ) {
                            HomeFeed(
                                isActive = playerState != PlayerState.EXPANDED,
                                isAdBlockActive = isAdBlockActive,
                                onAdBlocked = { blockedAdCount++ },
                                onVisualAdBlocked = { visualBlockedAdCount++ },
                                onVideoClick = { url ->
                                    val wasHidden = playerState == PlayerState.HIDDEN
                                    val mobileParam = "app=m&persist_app=1"
                                    val finalUrl = if (url.contains("?")) "$url&$mobileParam" else "$url?$mobileParam"
                                    
                                    currentUrl = finalUrl
                                    playerState = PlayerState.EXPANDED
                                    if (!wasHidden) {
                                        webViewInstance?.loadUrl(finalUrl)
                                    }
                                },
                                onWebViewCreated = { homeWebView = it }
                            )
                        }
                    }
                }

                // Foreground Layer: Mini-player / Expanded WebView Container
                val screenWidth = configuration.screenWidthDp.dp
                val screenHeight = configuration.screenHeightDp.dp
                
                val miniPlayerWidth = 220.dp
                val miniPlayerHeight = 124.dp
                val headerHeight = 48.dp

                val safeHeight = screenHeight - paddingValues.calculateTopPadding() - paddingValues.calculateBottomPadding()

                // Animating player dimensions and position
                val playerWidth by animateDpAsState(
                    targetValue = if (playerState == PlayerState.EXPANDED) screenWidth else miniPlayerWidth,
                    animationSpec = tween(400)
                )
                val playerHeight by animateDpAsState(
                    targetValue = if (playerState == PlayerState.EXPANDED) {
                        (safeHeight - headerHeight)
                    } else miniPlayerHeight,
                    animationSpec = tween(400)
                )
                
                val targetOffsetX = if (playerState == PlayerState.EXPANDED) 0.dp else (screenWidth - miniPlayerWidth - 16.dp)
                val targetOffsetY = if (playerState == PlayerState.EXPANDED) {
                    headerHeight
                } else (safeHeight - miniPlayerHeight - 16.dp - 80.dp)

                val playerOffsetX by animateDpAsState(targetValue = targetOffsetX, animationSpec = tween(400))
                val playerOffsetY by animateDpAsState(targetValue = targetOffsetY, animationSpec = tween(400))

                val webViewInteractionSource = remember { MutableInteractionSource() }
                val isWebViewContainerFocused by webViewInteractionSource.collectIsFocusedAsState()

                if (playerState != PlayerState.HIDDEN) {
                    Box(
                        modifier = Modifier
                            .offset(playerOffsetX, playerOffsetY)
                            .size(playerWidth, playerHeight)
                            .padding(if (playerState == PlayerState.EXPANDED) 8.dp else 0.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black)
                            .shadow(if (playerState == PlayerState.MINIMIZED) 8.dp else 0.dp)
                            .then(
                                if (playerState == PlayerState.MINIMIZED) {
                                    Modifier.clickable { playerState = PlayerState.EXPANDED }
                                } else Modifier
                            )
                            .pointerInput(playerState) {
                                if (playerState == PlayerState.EXPANDED) {
                                    detectDragGestures(
                                        onDrag = { change, dragAmount ->
                                            if (dragAmount.y > 50) { // Swipe down threshold
                                                playerState = PlayerState.MINIMIZED
                                            }
                                        }
                                    )
                                }
                            }
                            .focusable(
                                enabled = playerState == PlayerState.EXPANDED,
                                interactionSource = webViewInteractionSource
                            )
                            .onFocusChanged { focusState ->
                                if (focusState.isFocused) {
                                    webViewInstance?.requestFocus()
                                }
                            }
                            .border(
                                width = if (isWebViewContainerFocused) 3.dp else 2.dp,
                                color = if (isWebViewContainerFocused) ytRed else shieldGreen,
                                shape = RoundedCornerShape(12.dp)
                            )
                    ) {
                        AndroidView(
                            factory = { ctx ->
                                val container = FrameLayout(ctx).apply {
                                    layoutParams = ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                }
                                val webView = WebView(ctx).apply {
                                    setLayerType(View.LAYER_TYPE_HARDWARE, null)
                                    webViewInstance = this
                                    layoutParams = FrameLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )

                                    setInitialScale(100)

                                    settings.apply {
                                        javaScriptEnabled = true
                                        domStorageEnabled = true
                                        databaseEnabled = true
                                        userAgentString = mobileUserAgent
                                        mediaPlaybackRequiresUserGesture = false
                                        mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                                        cacheMode = WebSettings.LOAD_DEFAULT
                                        useWideViewPort = true
                                        loadWithOverviewMode = true
                                        setSupportZoom(false)
                                        builtInZoomControls = false
                                        displayZoomControls = false
                                        allowFileAccess = true
                                        allowContentAccess = true
                                        javaScriptCanOpenWindowsAutomatically = true
                                        setOffscreenPreRaster(true)
                                    }

                                    isFocusable = true
                                    isFocusableInTouchMode = true

                                    @SuppressLint("ClickableViewAccessibility")
                                    setOnTouchListener { v, event ->
                                        v.parent.requestDisallowInterceptTouchEvent(true)
                                        if (event.action == android.view.MotionEvent.ACTION_UP) {
                                            v.performClick()
                                        }
                                        false
                                    }

                                    webChromeClient = object : WebChromeClient() {
                                        private var mCustomView: View? = null
                                        private var mCustomViewCallback: CustomViewCallback? = null

                                        override fun getDefaultVideoPoster(): Bitmap? {
                                            return Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
                                        }

                                        override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                            if (mCustomView != null) {
                                                onHideCustomView()
                                                return
                                            }
                                            mCustomView = view
                                            mCustomViewCallback = callback
                                            
                                            isWebFullscreen = true
                                            hideCustomViewAction = { onHideCustomView() }
                                            
                                            this@apply.visibility = View.GONE
                                            container.addView(mCustomView, FrameLayout.LayoutParams(
                                                ViewGroup.LayoutParams.MATCH_PARENT,
                                                ViewGroup.LayoutParams.MATCH_PARENT
                                            ))
                                        }

                                        override fun onHideCustomView() {
                                            if (mCustomView == null) return
                                            
                                            container.removeView(mCustomView)
                                            mCustomView = null
                                            mCustomViewCallback?.onCustomViewHidden()
                                            isWebFullscreen = false
                                            hideCustomViewAction = null
                                            this@apply.visibility = View.VISIBLE
                                        }
                                    }

                                    webViewClient = object : WebViewClient() {
                                        @Deprecated("Deprecated in Java")
                                        override fun shouldInterceptRequest(
                                            view: WebView?,
                                            url: String?
                                        ): WebResourceResponse? {
                                            if (isAdBlockActive && url != null && AdBlocker.isAdUrl(url)) {
                                                android.util.Log.d("AdBlocker", "Blocked (Player): $url")
                                                view?.post { blockedAdCount++ }
                                                return WebResourceResponse(
                                                    "text/plain",
                                                    "utf-8",
                                                    ByteArrayInputStream(ByteArray(0))
                                                )
                                            }
                                            return super.shouldInterceptRequest(view, url)
                                        }

                                        override fun shouldInterceptRequest(
                                            view: WebView?,
                                            request: WebResourceRequest?
                                        ): WebResourceResponse? {
                                            val url = request?.url?.toString()
                                            if (isAdBlockActive && url != null && AdBlocker.isAdUrl(url)) {
                                                android.util.Log.d("AdBlocker", "Blocked (Player): $url")
                                                view?.post { blockedAdCount++ }
                                                return WebResourceResponse(
                                                    "text/plain",
                                                    "utf-8",
                                                    ByteArrayInputStream(ByteArray(0))
                                                )
                                            }
                                            return super.shouldInterceptRequest(view, request)
                                        }

                                        override fun onPageFinished(view: WebView?, url: String?) {
                                            super.onPageFinished(view, url)
                                            if (isAdBlockActive) {
                                                view?.evaluateJavascript(adBlockScript, null)
                                            }
                                            view?.evaluateJavascript(Trans.VIDEO_SCALING_SCRIPT, null)
                                        }

                                        override fun onLoadResource(view: WebView?, url: String?) {
                                            super.onLoadResource(view, url)
                                            if (isAdBlockActive) {
                                                view?.evaluateJavascript(adBlockScript, null)
                                            }
                                        }
                                    }

                                    addJavascriptInterface(
                                        WebAppInterface(
                                            onAdBlockedCallback = { blockedAdCount++ },
                                            onVisualAdBlockedCallback = { visualBlockedAdCount++ }
                                        ),
                                        "AdBlockerInterface"
                                    )

                                    loadUrl(currentUrl)
                                }
                                container.addView(webView)
                                container
                            },
                            update = { container ->
                                val webView = container.getChildAt(0) as? WebView
                                if (webView != null) {
                                    webViewInstance = webView
                                }
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .focusRequester(focusRequester)
                                .testTag("youtube_webview")
                        )

                        if (playerState == PlayerState.MINIMIZED) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.3f))
                            ) {
                                IconButton(
                                    onClick = { 
                                        playerState = PlayerState.HIDDEN
                                        webViewInstance?.loadUrl("about:blank")
                                    },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(24.dp)
                                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Close",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (showHelpDialog) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(Color(0xBB000000))
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) { showHelpDialog = false }
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .border(1.dp, if (isDarkMode) Color(0xFF33333C) else Color(0xFFE2E2EC), RoundedCornerShape(16.dp))
                            .testTag("help_guide_dialog"),
                        colors = CardDefaults.cardColors(containerColor = cardGray),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = trans.guideHeader,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = shieldGreen
                            )
                            
                            Spacer(modifier = Modifier.height(14.dp))
                            
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                HelpRow(trans.guideKeyDpad, trans.guideKeyDpadDesc, isDarkMode = isDarkMode)
                                HelpRow(trans.guideKeyOk, trans.guideKeyOkDesc, isDarkMode = isDarkMode)
                                HelpRow(trans.guideKeyBack, trans.guideKeyBackDesc, isDarkMode = isDarkMode)
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            FocusableCinemaButton(
                                text = trans.closeBtn,
                                containerColor = ytRed,
                                onClick = { showHelpDialog = false },
                                tagId = "help_dialog_close_button"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SidebarContent(
    trans: Trans,
    isAdBlockActive: Boolean,
    onAdBlockActiveChange: (Boolean) -> Unit,
    isBangla: Boolean,
    onBanglaChange: (Boolean) -> Unit,
    isDarkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    onHomeClick: () -> Unit,
    onHelpClick: () -> Unit,
    blockedAdCount: Int,
    visualBlockedAdCount: Int,
    ytRed: Color,
    shieldGreen: Color,
    textLight: Color,
    textMuted: Color,
    cardGray: Color
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Ad Block Status Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = if (isAdBlockActive) shieldGreen.copy(alpha = 0.1f) else Color.Gray.copy(alpha = 0.1f)),
            border = BorderStroke(1.dp, if (isAdBlockActive) shieldGreen.copy(alpha = 0.5f) else Color.Gray.copy(alpha = 0.3f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isAdBlockActive) "🛡️" else "⚪", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAdBlockActive) trans.adHeaderActive else trans.adHeaderInactive,
                        color = if (isAdBlockActive) shieldGreen else textMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${trans.blockedAdsCountText}$blockedAdCount",
                    color = textLight,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${trans.visualBlockedAdsCountText}$visualBlockedAdCount",
                    color = textMuted,
                    fontSize = 10.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = trans.linksHeader,
            color = textMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 4.dp)
        )

        SidebarButton(
            text = trans.navHome,
            icon = Icons.Default.Home,
            isSelected = true,
            isExpanded = true,
            onClick = onHomeClick,
            tagId = "sidebar_home_btn",
            isDarkMode = isDarkMode
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = trans.settingsHeader,
            color = textMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 4.dp)
        )

        SidebarSwitchRow(
            title = trans.adBlockTitle,
            subtitle = if (isAdBlockActive) trans.adBlockSubActive else trans.adBlockSubInactive,
            checked = isAdBlockActive,
            onCheckedChange = onAdBlockActiveChange,
            activeColor = shieldGreen,
            isExpanded = true,
            tagId = "switch_adblock",
            isDarkMode = isDarkMode
        )

        SidebarSwitchRow(
            title = trans.langTitle,
            subtitle = if (isBangla) trans.langDescActive else trans.langDescInactive,
            checked = isBangla,
            onCheckedChange = onBanglaChange,
            activeColor = Color(0xFF3B82F6),
            isExpanded = true,
            tagId = "switch_lang",
            isDarkMode = isDarkMode
        )

        SidebarSwitchRow(
            title = trans.themeTitle,
            subtitle = if (isDarkMode) trans.themeDescActive else trans.themeDescInactive,
            checked = isDarkMode,
            onCheckedChange = onDarkModeChange,
            activeColor = Color(0xFFFBBF24),
            isExpanded = true,
            tagId = "switch_theme",
            isDarkMode = isDarkMode
        )

        Spacer(modifier = Modifier.weight(1f))

        SidebarButton(
            text = trans.userGuideBtn,
            icon = Icons.Default.Info,
            isSelected = false,
            isExpanded = true,
            onClick = onHelpClick,
            tagId = "sidebar_help_btn",
            isDarkMode = isDarkMode
        )
        
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun FocusableSidebarItem(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    selectedColor: Color = Color.Transparent,
    content: @Composable (isFocused: Boolean) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) selectedColor else if (isFocused) Color.White.copy(alpha = 0.1f) else Color.Transparent)
            .border(
                width = if (isFocused) 2.dp else 0.dp,
                color = if (isFocused) Color.White else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .focusable(interactionSource = interactionSource),
        contentAlignment = Alignment.Center
    ) {
        content(isFocused)
    }
}

@Composable
fun FocusableSidebarSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    checkedTrackColor: Color,
    isDarkMode: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    Box(
        modifier = Modifier
            .size(50.dp, 35.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(if (isFocused) (if (isDarkMode) Color.White.copy(alpha = 0.2f) else Color.Black.copy(alpha = 0.1f)) else Color.Transparent)
            .border(if (isFocused) 2.dp else 0.dp, if (isDarkMode) Color.White else Color.Black, RoundedCornerShape(20.dp))
            .clickable(interactionSource = interactionSource, indication = null) { onCheckedChange(!checked) }
            .focusable(interactionSource = interactionSource),
        contentAlignment = Alignment.Center
    ) {
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedTrackColor = checkedTrackColor,
                checkedThumbColor = Color.White,
                uncheckedTrackColor = Color.DarkGray.copy(alpha = 0.5f)
            ),
            modifier = Modifier.scale(0.8f),
            interactionSource = interactionSource
        )
    }
}

@Composable
fun SidebarButton(
    text: String,
    icon: ImageVector,
    isSelected: Boolean,
    isExpanded: Boolean,
    onClick: () -> Unit,
    tagId: String,
    isDarkMode: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val bgColor by animateColorAsState(
        targetValue = when {
            isSelected -> if (isDarkMode) Color(0x20FF0033) else Color(0x15FF0033)
            isFocused -> if (isDarkMode) Color(0xFF282832) else Color(0xFFE5E5EB)
            else -> Color.Transparent
        }, label = "bg"
    )

    val iconColor by animateColorAsState(
        targetValue = when {
            isSelected -> Color(0xFFFF0033)
            isFocused -> if (isDarkMode) Color.White else Color(0xFF121214)
            else -> if (isDarkMode) Color(0xFF9E9EA8) else Color(0xFF6A6A74)
        }, label = "icon"
    )

    val textColor by animateColorAsState(
        targetValue = when {
            isSelected -> if (isDarkMode) Color.White else Color(0xFFFF0033)
            isFocused -> if (isDarkMode) Color.White else Color(0xFF121214)
            else -> if (isDarkMode) Color(0xFFC4C4CD) else Color(0xFF121214)
        }, label = "text"
    )

    val borderStroke = if (isFocused) {
        Modifier.border(1.5.dp, Color(0xFFFF0033), RoundedCornerShape(10.dp))
    } else Modifier

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .then(borderStroke)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .focusable(interactionSource = interactionSource)
            .testTag(tagId)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (isExpanded) Arrangement.Start else Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = text,
            tint = iconColor,
            modifier = Modifier.size(22.dp)
        )
        if (isExpanded) {
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                fontSize = 13.sp,
                color = textColor,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
        }
    }
}

@Composable
fun HelpRow(key: String, desc: String, isDarkMode: Boolean = true) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "• $key: ",
            color = Color(0xFFFF0033),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(0.4f)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = desc,
            color = if (isDarkMode) Color(0xFFD4D4DC) else Color(0xFF1A1A1E),
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            modifier = Modifier.weight(0.6f)
        )
    }
}

@Composable
fun borderSettingsForShield(active: Boolean, activeColor: Color): androidx.compose.foundation.BorderStroke {
    return androidx.compose.foundation.BorderStroke(
        width = 1.dp,
        color = if (active) activeColor else Color(0xFF33333C)
    )
}

@Composable
fun SidebarSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    activeColor: Color,
    isExpanded: Boolean,
    tagId: String,
    isDarkMode: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val bgColor by animateColorAsState(
        targetValue = if (isFocused) {
            if (isDarkMode) Color(0xFF282832) else Color(0xFFE5E5EB)
        } else Color.Transparent,
        label = "bg"
    )

    val borderStroke = if (isFocused) {
        Modifier.border(1.5.dp, activeColor, RoundedCornerShape(10.dp))
    } else Modifier

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .height(56.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .then(borderStroke)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = { onCheckedChange(!checked) }
            )
            .focusable(interactionSource = interactionSource)
            .testTag(tagId)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (isExpanded) Arrangement.SpaceBetween else Arrangement.Center
    ) {
        if (isExpanded) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkMode) Color(0xFFF1F1F3) else Color(0xFF121214)
                )
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    color = if (isDarkMode) Color(0xFF9E9EA8) else Color(0xFF6A6A74)
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = activeColor,
                uncheckedThumbColor = Color.LightGray,
                uncheckedTrackColor = Color.DarkGray
            ),
            modifier = Modifier.scale(0.85f),
            interactionSource = interactionSource
        )
    }
}

@Composable
fun FocusableIconButton(
    imageVector: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tagId: String,
    iconColor: Color = Color(0xFFF1F1F3),
    focusBorderColor: Color = Color(0xFFFF0033),
    isDarkMode: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val bgColor by animateColorAsState(
        targetValue = if (isFocused) {
            if (isDarkMode) Color(0xFF282832) else Color(0xFFE5E5EB)
        } else Color.Transparent,
        label = "bg"
    )

    val borderStroke = if (isFocused) {
        Modifier.border(1.5.dp, focusBorderColor, CircleShape)
    } else Modifier

    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(bgColor)
            .then(borderStroke)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .focusable(interactionSource = interactionSource)
            .testTag(tagId),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = if (isFocused) focusBorderColor else (if (isDarkMode) iconColor else Color(0xFF121214)),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun FocusableTextIconButton(
    text: String,
    onClick: () -> Unit,
    tagId: String,
    textColor: Color = Color(0xFFF1F1F3),
    focusBorderColor: Color = Color(0xFFFF0033),
    isDarkMode: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val bgColor by animateColorAsState(
        targetValue = if (isFocused) {
            if (isDarkMode) Color(0xFF282832) else Color(0xFFE5E5EB)
        } else Color.Transparent,
        label = "bg"
    )

    val borderStroke = if (isFocused) {
        Modifier.border(1.5.dp, focusBorderColor, CircleShape)
    } else Modifier

    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(bgColor)
            .then(borderStroke)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .focusable(interactionSource = interactionSource)
            .testTag(tagId),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (isFocused) focusBorderColor else (if (isDarkMode) textColor else Color(0xFF121214)),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun FocusableCinemaButton(
    text: String,
    containerColor: Color,
    onClick: () -> Unit,
    tagId: String,
    modifier: Modifier = Modifier,
    focusBorderColor: Color = Color(0xFFFF0033)
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val bgColor by animateColorAsState(
        targetValue = if (isFocused) focusBorderColor else containerColor,
        label = "bg"
    )

    val borderStroke = if (isFocused) {
        Modifier.border(1.5.dp, Color.White, RoundedCornerShape(10.dp))
    } else Modifier

    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .then(borderStroke)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .focusable(interactionSource = interactionSource)
            .testTag(tagId)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
