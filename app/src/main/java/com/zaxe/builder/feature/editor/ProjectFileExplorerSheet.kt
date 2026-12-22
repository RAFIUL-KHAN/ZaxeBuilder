package com.zaxe.builder.feature.editor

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zaxe.builder.core.designsystem.*
import java.io.File

@Composable
fun ProjectFileExplorerSheet(
    rootDir: File,
    onFileSelected: (File) -> Unit,
    onDismiss: () -> Unit
) {
    var currentDir by remember { mutableStateOf(rootDir) }
    val files = currentDir.listFiles()?.sortedWith(compareBy({ !it.isDirectory }, { it.name })) ?: emptyList()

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
                    text = "Project File Explorer (${currentDir.name})",
                    style = MaterialTheme.typography.headlineMedium,
                    fontSize = 18.sp
                )
                Text(
                    text = "Close",
                    style = MaterialTheme.typography.labelSmall,
                    color = ZaxeAccentCyan,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onDismiss)
                        .padding(8.dp)
                )
            }

            if (currentDir != rootDir) {
                GlassPill(text = "📁 .. (Back)", isSelected = false) {
                    currentDir.parentFile?.let { currentDir = it }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(files) { file ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(ZaxeCardDark)
                            .clickable {
                                if (file.isDirectory) {
                                    currentDir = file
                                } else {
                                    onFileSelected(file)
                                }
                            }
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(text = if (file.isDirectory) "📁" else "📄", fontSize = 16.sp)
                            Text(text = file.name, style = MaterialTheme.typography.bodyMedium, color = ZaxeTextPrimary)
                        }
                    }
                }
            }
        }
    }
}
