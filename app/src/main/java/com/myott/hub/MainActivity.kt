package com.myott.hub

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

data class OttSite(
    val name: String,
    val category: String,
    val webUrl: String,
    val tag: String = "OTT"
)

val allOttSites = listOf(
    OttSite("Hoichoi", "Bangla OTT", "https://www.hoichoi.tv"),
    OttSite("Chorki", "Bangla OTT", "https://www.chorki.com"),
    OttSite("Bongo", "Bangla OTT", "https://bongobd.com"),
    OttSite("Bioscope+", "Bangla OTT", "https://www.bioscopelive.com", "Live"),
    OttSite("Toffee", "Bangla OTT", "https://toffeelive.com", "Live"),
    OttSite("Binge", "Bangla OTT", "https://binge.buzz"),
    OttSite("DeeptoPlay", "Bangla OTT", "https://www.deeptoplay.com"),
    OttSite("BanglaFlix", "Bangla OTT", "https://banglaflix.com.bd"),
    OttSite("TeleFlix", "Bangla OTT", "https://teleflix.com.bd"),
    OttSite("Cinespot", "Bangla OTT", "https://www.cinespot.mobi"),
    OttSite("Jagobd", "Free/Live", "https://www.jagobd.com", "Live"),
    OttSite("Netflix", "International", "https://www.netflix.com"),
    OttSite("Prime Video", "International", "https://www.primevideo.com"),
    OttSite("JioHotstar", "International", "https://www.hotstar.com"),
    OttSite("SonyLIV", "International", "https://www.sonyliv.com"),
    OttSite("Zee5", "International", "https://www.zee5.com"),
    OttSite("ALTT", "International", "https://www.altt.co.in"),
    OttSite("Ullu", "International", "https://ullu.app"),
    OttSite("T Sports", "Sports", "https://www.tsports.com", "Live"),
    OttSite("Rabbitholebd", "Sports", "https://www.rabbitholebd.com", "Live"),
    OttSite("Pluto TV", "Free/Live", "https://pluto.tv", "Live"),
    OttSite("Plex TV", "Free/Live", "https://watch.plex.tv", "Live")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            OttHubApp()
        }
    }
}

@Composable
fun OttHubApp() {
    val categories = listOf("All", "Bangla OTT", "International", "Sports", "Free/Live")
    var selectedCategory by remember { mutableStateOf("All") }
    var activeSite by remember { mutableStateOf<OttSite?>(null) }

    if (activeSite != null) {
        InAppBrowserScreen(
            site = activeSite!!,
            onClose = { activeSite = null }
        )
        return
    }

    val filtered = remember(selectedCategory) {
        if (selectedCategory == "All") allOttSites
        else allOttSites.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090D16))
            .padding(16.dp)
    ) {
        Text("MyOTT Hub", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Watch Directly Inside the App", color = Color(0xFF94A3B8), fontSize = 12.sp)
        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                val isSelected = selectedCategory == cat
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isSelected) Color(0xFF10B981) else Color(0x26FFFFFF))
                        .clickable { selectedCategory = cat }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = cat,
                        color = if (isSelected) Color.Black else Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 115.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filtered) { site ->
                OttCard(site) { activeSite = site }
            }
        }
    }
}

@Composable
fun OttCard(site: OttSite, onClick: () -> Unit) {
    val badgeColor = if (site.tag == "Live") Color(0xFF10B981) else Color(0xFF60A5FA)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0x1FFFFFFF))
            .border(1.dp, Color(0x2EFFFFFF), RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(10.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = site.name,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(badgeColor.copy(alpha = 0.2f))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = "● ${site.tag}",
                color = badgeColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InAppBrowserScreen(site: OttSite, onClose: () -> Unit) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    // মোবাইলের Back বাটন চাপলে আগের পেজে যাবে বা অ্যাপের হোমে ফিরবে
    BackHandler {
        if (webViewRef?.canGoBack() == true) {
            webViewRef?.goBack()
        } else {
            onClose()
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        // টপ বার
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0F172A))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "← Back",
                color = Color(0xFF10B981),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onClose() }
            )
            Text(
                text = site.name,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.width(40.dp))
        }

        // অ্যাপের ভেতরেই WebView প্লেয়ার
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    CookieManager.getInstance().setAcceptCookie(true)
                    CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.mediaPlaybackRequiresUserGesture = false
                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                    webChromeClient = WebChromeClient()
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean {
                            return false // সব লিংক অ্যাপের ভেতরেই ওপেন হবে
                        }
                    }
                    loadUrl(site.webUrl)
                    webViewRef = this
                }
            }
        )
    }
}
