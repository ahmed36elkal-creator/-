package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MithaqGold
import com.example.ui.theme.MithaqTeal

@Composable
fun MithaqLogo(
    modifier: Modifier = Modifier,
    showText: Boolean = true,
    iconSize: Int = 100
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Programmatic Drawing of the Mithaq Leaf Shield & Heart Hand
        Box(
            modifier = Modifier.size(iconSize.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Draw Shield outline in Teal
                val shieldPath = Path().apply {
                    moveTo(w * 0.5f, h * 0.9f)
                    cubicTo(w * 0.25f, h * 0.75f, w * 0.2f, h * 0.5f, w * 0.2f, h * 0.3f)
                    lineTo(w * 0.5f, h * 0.2f)
                    lineTo(w * 0.8f, h * 0.3f)
                    cubicTo(w * 0.8f, h * 0.5f, w * 0.75f, h * 0.75f, w * 0.5f, h * 0.9f)
                }
                drawPath(
                    path = shieldPath,
                    color = MithaqTeal,
                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                )

                // Draw Infinity Loop / Heart inside the Shield in Gold
                val heartPath = Path().apply {
                    moveTo(w * 0.5f, h * 0.65f)
                    // Left loop
                    cubicTo(w * 0.3f, h * 0.45f, w * 0.35f, h * 0.35f, w * 0.5f, h * 0.55f)
                    // Right loop
                    cubicTo(w * 0.65f, h * 0.35f, w * 0.7f, h * 0.45f, w * 0.5f, h * 0.65f)
                }
                drawPath(
                    path = heartPath,
                    color = MithaqGold,
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                )

                // Draw Sprouting Leaves on Top in Gold
                // Stem
                drawLine(
                    color = MithaqGold,
                    start = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.5f),
                    end = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.12f),
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Top leaf
                val topLeaf = Path().apply {
                    moveTo(w * 0.5f, h * 0.12f)
                    quadraticTo(w * 0.45f, h * 0.08f, w * 0.5f, h * 0.02f)
                    quadraticTo(w * 0.55f, h * 0.08f, w * 0.5f, h * 0.12f)
                }
                drawPath(path = topLeaf, color = MithaqGold)

                // Left Leaf
                val leftLeaf = Path().apply {
                    moveTo(w * 0.5f, h * 0.22f)
                    quadraticTo(w * 0.38f, h * 0.18f, w * 0.36f, h * 0.12f)
                    quadraticTo(w * 0.46f, h * 0.18f, w * 0.5f, h * 0.22f)
                }
                drawPath(path = leftLeaf, color = MithaqGold)

                // Right Leaf
                val rightLeaf = Path().apply {
                    moveTo(w * 0.5f, h * 0.28f)
                    quadraticTo(w * 0.62f, h * 0.26f, w * 0.64f, h * 0.20f)
                    quadraticTo(w * 0.54f, h * 0.24f, w * 0.5f, h * 0.28f)
                }
                drawPath(path = rightLeaf, color = MithaqGold)

                // Left Lower Leaf
                val leftLowerLeaf = Path().apply {
                    moveTo(w * 0.5f, h * 0.35f)
                    quadraticTo(w * 0.38f, h * 0.32f, w * 0.34f, h * 0.26f)
                    quadraticTo(w * 0.44f, h * 0.30f, w * 0.5f, h * 0.35f)
                }
                drawPath(path = leftLowerLeaf, color = MithaqGold)
            }
        }

        if (showText) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "ميثاق",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = MithaqTeal,
                textAlign = TextAlign.Center,
                fontFamily = FontFamily.SansSerif
            )
            Text(
                text = "Mithaq",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = MithaqGold,
                textAlign = TextAlign.Center,
                fontFamily = FontFamily.Serif,
                letterSpacing = 2.sp
            )
        }
    }
}
