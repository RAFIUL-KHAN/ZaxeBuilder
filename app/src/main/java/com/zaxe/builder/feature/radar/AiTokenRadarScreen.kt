package com.zaxe.builder.feature.radar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zaxe.builder.core.designsystem.*
import kotlinx.coroutines.launch

@Composable
fun AiTokenRadarScreen(
    onImportGateway: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val aggregator = remember { LiveRadarAggregator() }
    var radarItems by remember { mutableStateOf<List<RadarFeedItem>>(emptyList()) }
    var selectedFilter by remember { mutableStateOf("All") }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isLoading = true
        radarItems = aggregator.fetchRadarFeed()
        isLoading = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = listOf(ZaxeObsidian, ZaxeSurfaceDark)
                )
            )
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Filter pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Free Tokens", "Open-Source Agents", "HuggingFace").forEach { filter ->
                    GlassPill(
                        text = filter,
                        isSelected = selectedFilter == filter,
                        onClick = { selectedFilter = filter }
                    )
                }
            }

            // Refresh
            GlassPill(
                text = if (isLoading) "Refreshing..." else "↻ Refresh Radar",
                isSelected = true,
                onClick = {
                    isLoading = true
                    scope.launch {
                        radarItems = aggregator.fetchRadarFeed()
                        isLoading = false
                    }
                }
            )

            // Radar feed
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(radarItems) { item ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(ZaxeCardDark.copy(alpha = 0.9f))
                            .padding(14.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.source,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ZaxeAccentCyan
                                )
                            }
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.headlineMedium,
                                fontSize = 15.sp,
                                color = ZaxeTextPrimary
                            )
                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.bodyMedium,
                                fontSize = 12.sp,
                                color = ZaxeTextSecondary
                            )
                            if (item.importBaseUrl != null) {
                                GlassPill(
                                    text = "Import to Router ⚡",
                                    isSelected = true,
                                    onClick = { onImportGateway(item.importBaseUrl!!) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
