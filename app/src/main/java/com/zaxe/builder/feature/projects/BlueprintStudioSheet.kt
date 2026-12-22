package com.zaxe.builder.feature.projects

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zaxe.builder.core.designsystem.*

data class StackLibrary(val name: String, val category: String, var isSelected: Boolean)

class BlueprintLibraryManager {
    val defaultLibraries = listOf(
        StackLibrary("GSAP + ScrollTrigger", "Web Motion", true),
        StackLibrary("Framer Motion / Aceternity", "Web Motion", false),
        StackLibrary("Lenis Smooth Scroll", "Web Motion", true),
        StackLibrary("Tailwind CSS + shadcn/ui", "Web UI", true),
        StackLibrary("Haze 2.2.0 Liquid Glass", "Android UI", true),
        StackLibrary("Matte Pro Flat UI", "Android UI", false),
        StackLibrary("Clean MVVM + Room DB", "Android Arch", true),
        StackLibrary("Shizuku System Bridge", "Android Arch", false)
    )
}

@Composable
fun BlueprintStudioSheet(
    onDismiss: () -> Unit,
    onSaveStack: (List<String>) -> Unit
) {
    val manager = remember { BlueprintLibraryManager() }
    var libs by remember { mutableStateOf(manager.defaultLibraries) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ZaxeObsidian.copy(alpha = 0.95f))
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = \"Personal Blueprint & Library Studio\",
                    style = MaterialTheme.typography.headlineMedium,
                    fontSize = 18.sp
                )
                Text(
                    text = \"Close\",
                    style = MaterialTheme.typography.labelSmall,
                    color = ZaxeAccentCyan,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onDismiss)
                        .padding(8.dp)
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(libs.size) { index ->
                    val lib = libs[index]
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ZaxeCardDark)
                            .clickable {
                                libs = libs.mapIndexed { i, l -> if (i == index) l.copy(isSelected = !l.isSelected) else l }
                            }
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = lib.name, style = MaterialTheme.typography.bodyMedium, color = ZaxeTextPrimary)
                                Text(text = lib.category, style = MaterialTheme.typography.labelSmall, color = ZaxeTextSecondary)
                            }
                            Text(text = if (lib.isSelected) \"✅ Selected\" else \"⭕\", fontSize = 14.sp)
                        }
                    }
                }
            }

            GlassPill(
                text = \"Save Personal Stack & Inject Rules\",
                isSelected = true,
                onClick = {
                    onSaveStack(libs.filter { it.isSelected }.map { it.name })
                    onDismiss()
                }
            )
        }
    }
}
