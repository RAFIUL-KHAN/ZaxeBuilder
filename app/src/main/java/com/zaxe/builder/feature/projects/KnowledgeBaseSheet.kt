package com.zaxe.builder.feature.projects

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zaxe.builder.core.designsystem.*

@Composable
fun KnowledgeBaseSheet(
    projectName: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val kbManager = remember { KnowledgeBaseManager(context, projectName) }
    var entries by remember { mutableStateOf(kbManager.loadEntries()) }
    var newLessonInput by remember { mutableStateOf("") }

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
                    text = "Persistent Knowledge Base ($projectName)",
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

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(entries) { entry ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ZaxeCardDark)
                            .padding(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = "[${entry.category}]", style = MaterialTheme.typography.labelSmall, color = ZaxeAccentCyan)
                            Text(text = entry.lesson, style = MaterialTheme.typography.bodyMedium, color = ZaxeTextPrimary)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newLessonInput,
                    onValueChange = { newLessonInput = it },
                    placeholder = { Text("Add new architectural lesson...") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
                GlassPill(
                    text = "Add",
                    isSelected = true,
                    onClick = {
                        if (newLessonInput.isNotBlank()) {
                            kbManager.addEntry("General", newLessonInput)
                            entries = kbManager.loadEntries()
                            newLessonInput = ""
                        }
                    }
                )
            }
        }
    }
}
