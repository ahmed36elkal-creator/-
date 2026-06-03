package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MithaqGold
import com.example.ui.theme.MithaqTeal
import com.example.ui.theme.MithaqTealLight

@Composable
fun MithaqBarChart(
    progressValues1: List<Float>, // Academic Progress e.g. 70,80,90
    progressValues2: List<Float>, // Health Progress e.g. 50,60,70
    months: List<String> = listOf("يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو"),
    modifier: Modifier = Modifier
) {
    var animateTrigger by remember { mutableStateOf(false) }

    LaunchedEffect(progressValues1) {
        animateTrigger = true
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(16.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Legend headers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChartLegendItem(color = MithaqTeal, title = "الرعاية الصحية")
            ChartLegendItem(color = MithaqGold, title = "التعليم والتمكين")
            ChartLegendItem(color = MithaqTealLight, title = "الدعم المعيشي")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Chart area
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            val maxBars = minOf(progressValues1.size, progressValues2.size, months.size)
            if (maxBars == 0) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("لا توجد بيانات كافية حالياً", color = Color.Gray, fontSize = 12.sp)
                }
            } else {
                for (i in 0 until maxBars) {
                    val val1 = progressValues1[i]
                    val val2 = progressValues2[i]

                    // Animate heights
                    val scale1 by animateFloatAsState(
                        targetValue = if (animateTrigger) val1 / 100f else 0.1f,
                        animationSpec = tween(durationMillis = 800, delayMillis = i * 50)
                    )
                    val scale2 by animateFloatAsState(
                        targetValue = if (animateTrigger) val2 / 100f else 0.1f,
                        animationSpec = tween(durationMillis = 800, delayMillis = i * 50)
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        // Double columns side by side
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier.height(130.dp)
                        ) {
                            // Bar 1: Teal
                            Box(
                                modifier = Modifier
                                    .width(10.dp)
                                    .fillMaxHeight(scale1)
                                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                    .background(MithaqTeal)
                            )
                            // Bar 2: Gold
                            Box(
                                modifier = Modifier
                                    .width(10.dp)
                                    .fillMaxHeight(scale2)
                                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                    .background(MithaqGold)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = months[i],
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MithaqTeal,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChartLegendItem(color: Color, title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.W500,
            color = MithaqTeal
        )
    }
}
