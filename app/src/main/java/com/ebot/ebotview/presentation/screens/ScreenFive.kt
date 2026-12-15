package com.ebot.ebotview.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ebot.ui.wheelCarousel.WheelCarousel


@Composable
fun ScreenFive() {
    Column(
        modifier = Modifier.fillMaxSize(), //.then(modifier),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val colors =  listOf(
            Color(0xFF2A7DAA), Color(0xFFA8D76F), Color(0xFFD27878),
            Color(0xFF1B4439), Color(0xFF912E93), Color(0xFFBB1717),
            Color(0xFFDEB746), Color(0xFFD06408), Color(0xFF9C06B1),
            Color(0xFF81CB28), Color(0xFF5F0303), Color(0xB2054299),
            Color(0xFFC1203A), Color(0xFFF5B42F), Color(0xFF4A2511),
            Color(0xFF2A9D8F), Color(0xFF264653), Color(0xFFE76F51),
            Color(0xFF8E7DBE), Color(0xFF3A86FF), Color(0xFF06D6A0),
        )
        var selected by remember { mutableIntStateOf(2) }

        Column(
            Modifier.padding(vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(32.dp),
        ) {
            WheelCarousel(
                modifier = Modifier.fillMaxWidth(),
                items = colors,
                key = { it.value }
            ) { color, index, focus ->
                Box(
                    modifier = Modifier.fillMaxSize()
                        .background(
                            color = color,
                            shape = MaterialTheme.shapes.extraLarge
                        )
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$index",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}