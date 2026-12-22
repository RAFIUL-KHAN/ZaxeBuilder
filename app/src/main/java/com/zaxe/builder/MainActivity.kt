package com.zaxe.builder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.zaxe.builder.core.designsystem.ZaxeAccentCyan
import com.zaxe.builder.core.designsystem.ZaxeAccentEmerald
import com.zaxe.builder.core.designsystem.ZaxeBuilderTheme
import com.zaxe.builder.core.designsystem.ZaxeCardDark
import com.zaxe.builder.core.designsystem.ZaxeGlassBorder
import com.zaxe.builder.core.designsystem.ZaxeObsidian
import com.zaxe.builder.core.designsystem.ZaxeSurfaceDark

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ZaxeBuilderTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    WelcomeScreen()
                }
            }
        }
    }
}

@Composable
fun WelcomeScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ZaxeObsidian, ZaxeSurfaceDark)
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(ZaxeCardDark)
                .padding(24.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "ZAXE BUILDER",
                    style = MaterialTheme.typography.labelSmall,
                    color = ZaxeAccentCyan
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Engine Ready",
                    style = MaterialTheme.typography.displayLarge
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Android native mobile AI IDE foundation established with Haze 2.2.0 Liquid Glass architecture & modular core rules.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(20.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(ZaxeAccentEmerald.copy(alpha = 0.15f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "SDK 35 • Compose • Haze 2.2.0",
                        style = MaterialTheme.typography.labelSmall,
                        color = ZaxeAccentEmerald
                    )
                }
            }
        }
    }
}
