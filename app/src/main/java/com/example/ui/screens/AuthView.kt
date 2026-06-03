package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.MithaqLogo
import com.example.ui.theme.*
import com.example.ui.viewmodel.MithaqViewModel

@Composable
fun AuthView(
    viewModel: MithaqViewModel,
    modifier: Modifier = Modifier
) {
    var username by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("DONOR") } // "DONOR" or "DETERMINATION"
    var showError by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MithaqCreamBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Miniature Logo (No Text)
            MithaqLogo(
                showText = false,
                iconSize = 75
            )

            Text(
                text = "مِنَبّرُ التَّسْجِيلِ",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MithaqTeal,
                textAlign = TextAlign.Center
            )

            Text(
                text = "يرجى اختيار نوع الحساب والاسم لإتمام ميثاق العهود الآمنة ولتجهيز خدماتك الفورية.",
                fontSize = 13.sp,
                color = MithaqGray,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Username input
            OutlinedTextField(
                value = username,
                onValueChange = {
                    username = it
                    showError = false
                },
                label = { Text("الاسم الكريم / لَقَبُ العَطَاء") },
                textStyle = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.Right),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MithaqTeal,
                    unfocusedBorderColor = MithaqGold.copy(alpha = 0.5f),
                    focusedLabelColor = MithaqTeal,
                ),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = "User icon",
                        tint = MithaqTeal
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("username_input")
            )

            AnimatedVisibility(visible = showError) {
                Text(
                    text = "الرجاء كِتابة الاسم أولاً للمتابعة",
                    color = MithaqError,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Right
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "اخْتَر نَوْعَ الاسْتِخْدَامِ المُلائِم:",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MithaqTeal,
                modifier = Modifier.align(Alignment.End)
            )

            // Role selection cards
            RoleCard(
                title = "كَافِلٌ / مُتَبَرِّعٌ",
                description = "لتصفح وكفالة الأيتام بطرق آمنة وقانونية، ومتابعة تطوّرهم الصحي والدراسي عبر تقارير مرئية دقيقة.",
                isSelected = selectedRole == "DONOR",
                onClick = { selectedRole = "DONOR" },
                iconLetter = "🤝"
            )

            RoleCard(
                title = "صَاحِبُ هِمَّةٍ (ذوي الهمم)",
                description = "للدخول الفوري إلى مرافق وخدمات مهيأة خصيصاً (سيارات نقل مجهزة، مطاعم وفنادق مناسبة لتسير حركتك بأمان).",
                isSelected = selectedRole == "DETERMINATION",
                onClick = { selectedRole = "DETERMINATION" },
                iconLetter = "♿"
            )

            Spacer(modifier = Modifier.weight(1f))

            // Submit Button
            Button(
                onClick = {
                    if (username.trim().isEmpty()) {
                        showError = true
                    } else {
                        viewModel.login(username.trim(), selectedRole)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MithaqTeal),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("auth_submit_button")
            ) {
                Text(
                    text = "إنشاء الحساب والمتابعة",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun RoleCard(
    title: String,
    description: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    iconLetter: String
) {
    val borderColor = if (isSelected) MithaqTeal else MithaqCardBorder
    val borderThickness = if (isSelected) 2.dp else 1.dp
    val backgroundColor = if (isSelected) Color(0xFFF0F5F5) else MithaqCardBg

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(borderThickness, borderColor, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .testTag("role_card_${title.take(3)}"),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MithaqSoftSage),
                contentAlignment = Alignment.Center
            ) {
                Text(iconLetter, fontSize = 24.sp)
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Selected Icon",
                            tint = MithaqTeal,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    Text(
                        text = title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MithaqTeal,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = description,
                    fontSize = 12.sp,
                    color = MithaqCharcoal.copy(alpha = 0.8f),
                    textAlign = TextAlign.End,
                    lineHeight = 16.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
