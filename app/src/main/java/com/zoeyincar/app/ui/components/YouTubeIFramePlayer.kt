package com.zoeyincar.app.ui.components

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Menjaga layar tetap menyala (FLAG_KEEP_SCREEN_ON) selama video diputar.
 */
@Composable
fun KeepScreenOnEffect(enabled: Boolean) {
    val context = LocalContext.current
    DisposableEffect(enabled) {
        val window = context.findActivity()?.window
        if (enabled) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
}

private fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubeIFramePlayer(
    videoId: String,
    requestedPlayState: Boolean?,
    commandNonce: Long,
    onPlaybackStateChanged: (isPlaying: Boolean) -> Unit,
    onVideoEnded: () -> Unit,
    modifier: Modifier = Modifier
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var playerReady by remember { mutableStateOf(false) }

    // Sinkronisasi perpindahan video ke IFrame Player API
    LaunchedEffect(videoId, playerReady) {
        if (playerReady) {
            webViewRef?.evaluateJavascript("window.zoeyLoadVideo('$videoId');", null)
        }
    }

    // Sinkronisasi perintah Play/Pause dari UI maupun Android Auto Media3
    LaunchedEffect(commandNonce, playerReady) {
        if (playerReady && requestedPlayState != null) {
            val js = if (requestedPlayState) "window.zoeyPlay();" else "window.zoeyPause();"
            webViewRef?.evaluateJavascript(js, null)
        }
    }

    AndroidView(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(20.dp))
            .background(Color.Black),
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                setBackgroundColor(android.graphics.Color.BLACK)
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                webChromeClient = WebChromeClient()

                addJavascriptInterface(
                    object {
                        @JavascriptInterface
                        fun onReady() {
                            post { playerReady = true }
                        }

                        @JavascriptInterface
                        fun onStateChange(stateCode: Int) {
                            post {
                                when (stateCode) {
                                    1 -> onPlaybackStateChanged(true)  // YT.PlayerState.PLAYING
                                    2 -> onPlaybackStateChanged(false) // YT.PlayerState.PAUSED
                                    0 -> {
                                        onPlaybackStateChanged(false)  // YT.PlayerState.ENDED
                                        onVideoEnded()
                                    }
                                }
                            }
                        }
                    },
                    "ZoeyBridge"
                )

                loadDataWithBaseURL(
                    "https://www.youtube.com",
                    buildYouTubeIFrameHtml(videoId),
                    "text/html",
                    "utf-8",
                    null
                )
                webViewRef = this
            }
        },
        onRelease = { webView ->
            webView.destroy()
            webViewRef = null
        }
    )
}

private fun buildYouTubeIFrameHtml(initialVideoId: String): String = """
<!DOCTYPE html>
<html>
<head>
  <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0">
  <style>
    html, body, #player {
      margin: 0; padding: 0; width: 100%; height: 100%;
      background-color: #000; overflow: hidden;
    }
  </style>
</head>
<body>
  <div id="player"></div>
  <script src="https://www.youtube.com/iframe_api"></script>
  <script>
    var player;
    function onYouTubeIframeAPIReady() {
      player = new YT.Player('player', {
        width: '100%',
        height: '100%',
        videoId: '$initialVideoId',
        playerVars: {
          autoplay: 0,
          playsinline: 1,
          rel: 0,
          modestbranding: 1,
          fs: 1
        },
        events: {
          onReady: function() { ZoeyBridge.onReady(); },
          onStateChange: function(e) { ZoeyBridge.onStateChange(e.data); }
        }
      });
    }
    window.zoeyLoadVideo = function(id) {
      if (player && player.loadVideoById) { player.loadVideoById(id); }
    };
    window.zoeyPlay = function() {
      if (player && player.playVideo) { player.playVideo(); }
    };
    window.zoeyPause = function() {
      if (player && player.pauseVideo) { player.pauseVideo(); }
    };
  </script>
</body>
</html>
""".trimIndent()
