package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.SpecialNeedService
import com.example.ui.theme.*
import com.example.ui.viewmodel.MithaqViewModel

@Composable
fun DeterminationMainView(
    viewModel: MithaqViewModel,
    modifier: Modifier = Modifier
) {
    val activeTab by viewModel.activeDeterminationTab.collectAsStateWithLifecycle()
    val session by viewModel.userSession.collectAsStateWithLifecycle()

    val transports by viewModel.transportationServices.collectAsStateWithLifecycle()
    val restaurants by viewModel.restaurantServices.collectAsStateWithLifecycle()
    val hotels by viewModel.hotelServices.collectAsStateWithLifecycle()

    var bookingSuccessMessage by remember { mutableStateOf<String?>(null) }
    var activeBookingDriver by remember { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(MithaqCreamBg),
        topBar = {
            DeterminationHeader(
                username = session?.username ?: "صاحب الهمة",
                onLogout = { viewModel.logout() }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.End
        ) {
            // Welcome Card with purple/teal-sage contrast
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MithaqTeal),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "مَرْحَبَاً بِكَ فِي مِيثَاقِ اليُسْرِ",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MithaqGoldLight
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "نهيئ لك تجربة فريدة توفر سبل العيش المستقل وحرية الحركة عبر خدمات نقل مجهزة ومرافق مهيأة بالكامل لخدمة حركتك وصحتك.",
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = TextAlign.Right
                    )
                }
            }

            // Tabs for selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CategoryTabItem(
                    title = "الفنادق المهيأة",
                    icon = "🏨",
                    isSelected = activeTab == MithaqViewModel.DeterminationTab.HOTELS,
                    onClick = { viewModel.setDeterminationTab(MithaqViewModel.DeterminationTab.HOTELS) },
                    modifier = Modifier.weight(1.1f)
                )

                CategoryTabItem(
                    title = "المطاعم الصديقة",
                    icon = "🍔",
                    isSelected = activeTab == MithaqViewModel.DeterminationTab.RESTAURANTS,
                    onClick = { viewModel.setDeterminationTab(MithaqViewModel.DeterminationTab.RESTAURANTS) },
                    modifier = Modifier.weight(1.2f)
                )

                CategoryTabItem(
                    title = "النَّقْل المُلَائِم",
                    icon = "🚗",
                    isSelected = activeTab == MithaqViewModel.DeterminationTab.TRANSPORT,
                    onClick = { viewModel.setDeterminationTab(MithaqViewModel.DeterminationTab.TRANSPORT) },
                    modifier = Modifier.weight(1f)
                )
            }

            // Booking success message animated banner
            AnimatedVisibility(visible = bookingSuccessMessage != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MithaqSuccess),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Booking status", tint = Color.White)
                        Text(
                            text = bookingSuccessMessage ?: "",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                LaunchedEffect(bookingSuccessMessage) {
                    if (bookingSuccessMessage != null) {
                        kotlinx.coroutines.delay(4000)
                        bookingSuccessMessage = null
                    }
                }
            }

            Text(
                text = when (activeTab) {
                    MithaqViewModel.DeterminationTab.TRANSPORT -> "سَيَّاراتٌ مَوْجُودَةٌ بِقُرْبِكَ مُهَيَّأَةٌ للحركة:"
                    MithaqViewModel.DeterminationTab.RESTAURANTS -> "أَمَاكِنُ مَأْكُولَات زَارَهَا الـهِمَم وَأَوْصُوا بِهَا:"
                    MithaqViewModel.DeterminationTab.HOTELS -> "فَنَادِقُ رَاقِيَة تَدْعَم غُرَفُ دَمْجِ الهِمَم كَامِلَةً:"
                },
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MithaqTeal,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Right
            )

            // Dynamic list of items matching the category
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val servicesToShow = when (activeTab) {
                    MithaqViewModel.DeterminationTab.TRANSPORT -> transports
                    MithaqViewModel.DeterminationTab.RESTAURANTS -> restaurants
                    MithaqViewModel.DeterminationTab.HOTELS -> hotels
                }

                items(servicesToShow) { service ->
                    ServiceRowCard(
                        service = service,
                        isBookingActive = activeBookingDriver == service.name,
                        onActionClick = {
                            if (service.category == "TRANSPORT") {
                                if (activeBookingDriver == service.name) {
                                    activeBookingDriver = null
                                    bookingSuccessMessage = "تم إلغاء طلب السيارة بنجاح."
                                } else {
                                    activeBookingDriver = service.name
                                    bookingSuccessMessage = "تم إرسال طلبك إلى «${service.name}». يرجى البقاء في مكانك، السيارة مجهزة وستصلك بعد دقائق."
                                }
                            } else {
                                bookingSuccessMessage = "تم تحديد موقع «${service.name}» الموجه وحفظه لتسهيل تصفحه وخريطتك جاهزة."
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun DeterminationHeader(
    username: String,
    onLogout: () -> Unit
) {
    Surface(
        color = MithaqTeal,
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onLogout) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Logout",
                    tint = MithaqGoldLight
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "اليُسْرُ وَالعَوْنُ لَك",
                    fontSize = 11.sp,
                    color = MithaqGoldLight,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = username,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MithaqGold),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "♿",
                    fontSize = 20.sp
                )
            }
        }
    }
}

@Composable
fun CategoryTabItem(
    title: String,
    icon: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val outlineCol = if (isSelected) MithaqTeal else MithaqCardBorder
    val bgCol = if (isSelected) MithaqSoftSage else MithaqCardBg
    val textCol = if (isSelected) MithaqTeal else MithaqCharcoal

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgCol)
            .border(1.dp, outlineCol, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(icon, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = textCol,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ServiceRowCard(
    service: SpecialNeedService,
    isBookingActive: Boolean,
    onActionClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("service_card_${service.id}"),
        colors = CardDefaults.cardColors(containerColor = MithaqCardBg),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MithaqCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.End
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Ratings
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Rating",
                        tint = MithaqGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = service.rating.toString(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MithaqCharcoal
                    )
                }

                Text(
                    text = service.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MithaqTeal
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = service.details,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = MithaqCharcoal.copy(alpha = 0.8f),
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Divider(color = MithaqCardBorder, thickness = 1.dp)

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Action Button
                val btnCol = if (isBookingActive) MithaqError else MithaqTeal
                Button(
                    onClick = onActionClick,
                    colors = ButtonDefaults.buttonColors(containerColor = btnCol),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(
                        text = if (service.category == "TRANSPORT") {
                            if (isBookingActive) "إلغاء الطّلَب الحَالِي" else "طلب سيارة الآن"
                        } else "حفظ الموقع الجغرافي",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                // Mileage/Available badge
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = service.locationName,
                        fontSize = 11.sp,
                        color = MithaqGray
                    )
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (service.isAvailable) MithaqSuccess else MithaqError)
                    )
                }
            }
        }
    }
}
