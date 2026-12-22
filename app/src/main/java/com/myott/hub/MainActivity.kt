package com.myott.hub

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.annotation.OptIn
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL

data class M3uChannel(
    val title: String,
    val logoUrl: String,
    val streamUrl: String,
    val group: String
)

data class M3uSource(
    val label: String,
    val url: String
)

// এখানে আপনার পছন্দের যেকোনো ফ্রি M3U / M3U8 লিংক বসাতে বা পরিবর্তন করতে পারবেন
val m3uSources = listOf(
    M3uSource("Bangla", "https://iptv-org.github.io/iptv/languages/bn.m3u"),
    M3uSource("Movies", "https://iptv-org.github.io/iptv/categories/movies.m3u"),
    M3uSource("Sports", "https://iptv-org.github.io/iptv/categories/sports.m3u"),
    M3uSource("Free-TV", "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlist.m3u8")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            M3uOttApp()
        }
    }
}

@Composable
fun M3uOttApp() {
    var selectedSource by remember { mutableStateOf(m3uSources.first()) }
    var channels by remember { mutableStateOf<List<M3uChannel>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var activeChannel by remember { mutableStateOf<M3uChannel?>(null) }

    LaunchedEffect(selectedSource) {
        isLoading = true
        errorMsg = null
        try {
            channels = fetchAndParseM3u(selectedSource.url)
        } catch (e: Exception) {
            errorMsg = "প্লেলিস্ট লোড করা যায়নি। ইন্টারনেট কানেকশন চেক করুন।"
            channels = emptyList()
        }
        isLoading = false
    }

    if (activeChannel != null) {
        NativeVideoPlayerScreen(
            channel = activeChannel!!,
            onClose = { activeChannel = null }
        )
        return
    }

    val filtered = remember(channels, searchQuery) {
        if (searchQuery.isBlank()) channels
        else channels.filter { it.title.contains(searchQuery, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090D16))
            .padding(16.dp)
    ) {
        Text("MyOTT Hub", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Free Live TV & OTT M3U Streams", color = Color(0xFF94A3B8), fontSize = 12.sp)
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search channel or movie...", color = Color(0xFF94A3B8)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color(0xFF10B981),
                unfocusedBorderColor = Color(0x33FFFFFF),
                focusedContainerColor = Color(0x1AFFFFFF),
                unfocusedContainerColor = Color(0x1AFFFFFF)
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            m3uSources.forEach { source ->
                val isSelected = selectedSource == source
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isSelected) Color(0xFF10B981) else Color(0x26FFFFFF))
                        .clickable { selectedSource = source }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = source.label,
                        color = if (isSelected) Color.Black else Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF10B981))
                }
            }
            errorMsg != null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(errorMsg!!, color = Color(0xFFF87171), textAlign = TextAlign.Center)
                }
            }
            filtered.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("কোনো চ্যানেল পাওয়া যায়নি", color = Color(0xFF94A3B8))
                }
            }
            else -> {
                Text(
                    text = "${filtered.size}টি চ্যানেল পাওয়া গেছে",
                    color = Color(0xFF10B981),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 120.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered) { channel ->
                        ChannelCard(channel) { activeChannel = channel }
                    }
                }
            }
        }
    }
}

@Composable
fun ChannelCard(channel: M3uChannel, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0x1FFFFFFF))
            .border(1.dp, Color(0x2EFFFFFF), RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        if (channel.logoUrl.isNotBlank()) {
            AsyncImage(
                model = channel.logoUrl,
                contentDescription = channel.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .height(48.dp)
                    .fillMaxWidth()
            )
        } else {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0x3310B981)),
                contentAlignment = Alignment.Center
            ) {
                Text("TV", color = Color(0xFF10B981), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }

        Text(
            text = channel.title,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(UnstableApi::class)
@Composable
fun NativeVideoPlayerScreen(channel: M3uChannel, onClose: () -> Unit) {
    val context = LocalContext.current
    val exoPlayer = remember(channel.streamUrl) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.parse(channel.streamUrl)))
            prepare()
            playWhenReady = true
        }
    }

    DisposableEffect(Unit) {
        onDispose { exoPlayer.release() }
    }

    BackHandler { onClose() }

    Column(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0F172A))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "← Back",
                color = Color(0xFF10B981),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onClose() }
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = channel.title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = true
                }
            }
        )
    }
}

suspend fun fetchAndParseM3u(urlString: String): List<M3uChannel> = withContext(Dispatchers.IO) {
    val text = URL(urlString).readText()
    val result = mutableListOf<M3uChannel>()
    var currentTitle = ""
    var currentLogo = ""
    var currentGroup = ""

    val logoRegex = Regex("""tvg-logo="([^"]*)"""")
    val groupRegex = Regex("""group-title="([^"]*)"""")

    text.lineSequence().forEach { rawLine ->
        val line = rawLine.trim()
        when {
            line.startsWith("#EXTINF") -> {
                currentLogo = logoRegex.find(line)?.groupValues?.get(1) ?: ""
                currentGroup = groupRegex.find(line)?.groupValues?.get(1) ?: ""
                currentTitle = line.substringAfterLast(",").trim()
            }
            line.startsWith("http://") || line.startsWith("https://") -> {
                if (currentTitle.isNotBlank()) {
                    result.add(
                        M3uChannel(
                            title = currentTitle,
                            logoUrl = currentLogo,
                            streamUrl = line,
                            group = currentGroup
                        )
                    )
                }
                currentTitle = ""
                currentLogo = ""
                currentGroup = ""
            }
        }
    }
    result
}
