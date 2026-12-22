package com.myott.hub

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class OttSite(
    val name: String,
    val category: String,
    val packageName: String,
    val webUrl: String,
    val tag: String = "App"
)

val allOttSites = listOf(
    OttSite("Hoichoi", "Bangla OTT", "com.viewlift.hoichoi", "https://www.hoichoi.tv"),
    OttSite("Chorki", "Bangla OTT", "com.prothomalo.chorki", "https://www.chorki.com"),
    OttSite("Bongo", "Bangla OTT", "com.bongo.bongobd", "https://bongobd.com"),
    OttSite("Bioscope+", "Bangla OTT", "com.bongo.bioscope", "https://www.bioscopelive.com", "Live"),
    OttSite("Toffee", "Bangla OTT", "com.banglalink.toffee", "https://toffeelive.com", "Live"),
    OttSite("Binge", "Bangla OTT", "com.reddotdigitalit.binge", "https://binge.buzz"),
    OttSite("DeeptoPlay", "Bangla OTT", "com.gotipath.deeptotvapp", "https://www.deeptoplay.com"),
    OttSite("BanglaFlix", "Bangla OTT", "com.ebsolutions.banglaflix", "https://banglaflix.com.bd"),
    OttSite("TeleFlix", "Bangla OTT", "com.teleflix.bd", "https://teleflix.com.bd"),
    OttSite("Cinespot", "Bangla OTT", "com.cinespot.app", "https://www.cinespot.mobi"),
    OttSite("Jagobd", "Free/Live", "com.jagobd.banglatv", "https://www.jagobd.com", "Live"),
    OttSite("Netflix", "International", "com.netflix.mediaclient", "https://www.netflix.com"),
    OttSite("Prime Video", "International", "com.amazon.avod.thirdpartyclient", "https://www.primevideo.com"),
    OttSite("JioHotstar", "International", "in.startv.hotstar", "https://www.hotstar.com"),
    OttSite("SonyLIV", "International", "com.sonyliv", "https://www.sonyliv.com"),
    OttSite("Zee5", "International", "com.graymatrix.did", "https://www.zee5.com"),
    OttSite("ALTT", "International", "com.balaji.alt", "https://www.altt.co.in"),
    OttSite("Ullu", "International", "com.ullu.app", "https://ullu.app"),
    OttSite("T Sports", "Sports", "com.tsports.app", "https://www.tsports.com", "Live"),
    OttSite("Rabbitholebd", "Sports", "com.rabbitholebd.sports", "https://www.rabbitholebd.com", "Live"),
    OttSite("Pluto TV", "Free/Live", "tv.pluto.android", "https://pluto.tv", "Live"),
    OttSite("Plex TV", "Free/Live", "com.plexapp.android", "https://watch.plex.tv", "Live")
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
    val context = LocalContext.current
    val categories = listOf("All", "Bangla OTT", "International", "Sports", "Free/Live")
    var selectedCategory by remember { mutableStateOf("All") }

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
        Text("All Platforms in One Place", color = Color(0xFF94A3B8), fontSize = 12.sp)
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
                OttCard(site) { openSite(context, site) }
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

private fun openSite(context: Context, site: OttSite) {
    try {
        val intent = context.packageManager.getLaunchIntentForPackage(site.packageName)
        if (intent != null) {
            context.startActivity(intent)
        } else {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(site.webUrl)))
        }
    } catch (e: Exception) {
        Toast.makeText(context, "${site.name} ওপেন করা যায়নি", Toast.LENGTH_SHORT).show()
    }
}
