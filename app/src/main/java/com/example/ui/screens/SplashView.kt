package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.MithaqLogo
import com.example.ui.theme.*
import com.example.ui.viewmodel.MithaqViewModel

@Composable
fun SplashView(
    viewModel: MithaqViewModel,
    modifier: Modifier = Modifier
) {
    var animateStart by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        animateStart = true
    }

    // Gentle floating animation for visual rich depth
    val infiniteTransition = rememberInfiniteTransition(label = "floating")
    val floatY by infiniteTransition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatingY"
    )

    val fadeAlpha by animateFloatAsState(
        targetValue = if (animateStart) 1f else 0f,
        animationSpec = tween(durationMillis = 1500),
        label = "reveal"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(MithaqCreamBg, Color.White, MithaqCreamBg)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Decorative geometric vector frame in gold/teal mimicking Arabesque
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .border(
                    width = 1.dp,
                    color = MithaqGold.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(24.dp)
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Elegant spacer
            Spacer(modifier = Modifier.height(16.dp))

            // Centered Logo & Brand Header with Floating effect
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .offset(y = floatY.dp)
                    .alpha(fadeAlpha)
            ) {
                MithaqLogo(iconSize = 130)

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "عَهْدُ العَطَاءِ وَالأَمَانِ لِليَتِيمِ",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MithaqTealLight,
                    textAlign = TextAlign.Center,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .width(48.dp)
                        .height(2.dp)
                        .background(MithaqGold)
                )
            }

            // Bottom CTA section
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(fadeAlpha)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = "مِنَصَّةٌ ذَكِيَّةٌ لِكَفَالَةِ الأَيْتَامِ بِشَفَافِيَّةٍ وَتَتَبُّعٍ للَأَثَرِ المَيْدَانِيِّ، مَعَ خِدْمَاتٍ مُهَيَّأَةٍ بِالكَامِلِ لِأَصْحَابِ الهِمَمِ.",
                    fontSize = 12.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.W500,
                    color = MithaqCharcoal.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp)
                )

                Button(
                    onClick = { viewModel.navigateTo(MithaqViewModel.Screen.AUTH) },
                    colors = ButtonDefaults.buttonColors(containerColor = MithaqTeal),
                    shape = RoundedCornerShape(50.dp),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 6.dp,
                        pressedElevation = 2.dp
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("launch_giving_button")
                ) {
                    Text(
                        text = "ابدأ عهد العطاء",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
