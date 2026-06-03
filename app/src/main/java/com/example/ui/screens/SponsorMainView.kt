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
import androidx.compose.material.icons.filled.*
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
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Orphan
import com.example.ui.components.MithaqBarChart
import com.example.ui.components.MithaqLogo
import com.example.ui.theme.*
import com.example.ui.viewmodel.MithaqViewModel

@Composable
fun SponsorMainView(
    viewModel: MithaqViewModel,
    modifier: Modifier = Modifier
) {
    val activeTab by viewModel.activeDonorTab.collectAsStateWithLifecycle()
    val session by viewModel.userSession.collectAsStateWithLifecycle()
    val allOrphans by viewModel.allOrphans.collectAsStateWithLifecycle()
    val mySponsored by viewModel.mySponsoredOrphans.collectAsStateWithLifecycle()
    val focusedOrphan by viewModel.focusedOrphanForSponsorship.collectAsStateWithLifecycle()
    val unreadCount by viewModel.unreadNotificationsCount.collectAsStateWithLifecycle()

    var showRenewDialogForId by remember { mutableStateOf<Int?>(null) }
    var showSuccessBanner by remember { mutableStateOf<String?>(null) }
    var showNotificationsDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(MithaqCreamBg),
        topBar = {
            SponsorHeader(
                username = session?.username ?: "الكافل الكريم",
                unreadCount = unreadCount,
                onNotificationsClick = { showNotificationsDialog = true },
                onLogout = { viewModel.logout() }
            )
        },
        bottomBar = {
            SponsorBottomNav(
                activeTab = activeTab,
                onTabSelected = { viewModel.setDonorTab(it) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Animated success banner if contract added/renewed
                AnimatedVisibility(
                    visible = showSuccessBanner != null,
                    enter = slideInVertically(animationSpec = tween(300)) + fadeIn(),
                    exit = slideOutVertically(animationSpec = tween(200)) + fadeOut()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MithaqSuccess)
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "Done", tint = Color.White)
                            Text(
                                text = showSuccessBanner ?: "",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    LaunchedEffect(showSuccessBanner) {
                        if (showSuccessBanner != null) {
                            kotlinx.coroutines.delay(3000)
                            showSuccessBanner = null
                        }
                    }
                }

                when (activeTab) {
                    MithaqViewModel.DonorTab.DISCOVERY -> {
                        DiscoveryTab(
                            orphans = allOrphans,
                            onSponsorClick = { viewModel.openSponsorshipDialog(it) }
                        )
                    }
                    MithaqViewModel.DonorTab.DASHBOARD -> {
                        TransparencyDashboardTab(
                            sponsoredOrphans = mySponsored
                        )
                    }
                    MithaqViewModel.DonorTab.MY_SPONSORSHIPS -> {
                        MySponsorshipsTab(
                            sponsoredOrphans = mySponsored,
                            onRenewClick = { showRenewDialogForId = it },
                            onTogglePath = { id, currentType ->
                                val nextType = when (currentType) {
                                    "دراسي" -> "صحي"
                                    "صحي" -> "شامل"
                                    else -> "دراسي"
                                }
                                viewModel.renewSponsorship(id, nextType, 12)
                                showSuccessBanner = "تم تحويل نمط الرعاية لليتيم بنجاح"
                            },
                            onCancelClick = {
                                viewModel.cancelSponsorship(it)
                                showSuccessBanner = "تم إنهاء عقد الكفالة المؤقت"
                            }
                        )
                    }
                }
            }

            // 1. Sponsorship Setup Dialog (Bottom sheet style modal)
            if (focusedOrphan != null) {
                SponsorshipSetupDialog(
                    orphan = focusedOrphan!!,
                    onDismiss = { viewModel.closeSponsorshipDialog() },
                    onConfirm = { type, months ->
                        viewModel.initiateSponsorship(focusedOrphan!!.id, type, months)
                        showSuccessBanner = "مُبَارك! عُقِد ميثاق رعاية اليتيم «${focusedOrphan!!.name}» آمن وبدأ التنفيذ"
                    }
                )
            }

            // 2. Renewal Dialogue
            if (showRenewDialogForId != null) {
                val orphan = mySponsored.find { it.id == showRenewDialogForId }
                if (orphan != null) {
                    SponsorshipSetupDialog(
                        orphan = orphan,
                        onDismiss = { showRenewDialogForId = null },
                        title = "تجديد عقد كفالة قائم",
                        confirmButtonText = "تأكِيد التَّجْديد ونية المِيثاق",
                        onConfirm = { type, months ->
                            viewModel.renewSponsorship(orphan.id, type, months + orphan.sponsorshipDurationMonths)
                            showRenewDialogForId = null
                            showSuccessBanner = "تم تجديد ميثاق رعاية اليتيم «${orphan.name}» بنجاح وإضافة $months شهراً"
                        }
                    )
                }
            }

            // 3. Notifications Dialogue
            if (showNotificationsDialog) {
                NotificationsDialog(
                    viewModel = viewModel,
                    onDismiss = { showNotificationsDialog = false }
                )
            }
        }
    }
}

@Composable
fun SponsorHeader(
    username: String,
    unreadCount: Int,
    onNotificationsClick: () -> Unit,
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onLogout) {
                    Icon(
                        imageVector = Icons.Default.Refresh, // fallback logout clean visual tag
                        contentDescription = "Log out",
                        tint = MithaqGoldLight
                    )
                }

                // Elegant Notification Bell Icon with custom badge
                Box(contentAlignment = Alignment.TopStart) {
                    IconButton(onClick = onNotificationsClick) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = MithaqGoldLight,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    if (unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .offset(x = 4.dp, y = 4.dp)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(MithaqError),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = unreadCount.toString(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "أَهْلاً بِكَ يَا بَاغِي الفَضْلِ",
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
                    text = username.firstOrNull()?.toString() ?: "🤝",
                    color = MithaqTealDark,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        }
    }
}

@Composable
fun SponsorBottomNav(
    activeTab: MithaqViewModel.DonorTab,
    onTabSelected: (MithaqViewModel.DonorTab) -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        modifier = Modifier.navigationBarsPadding(),
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = activeTab == MithaqViewModel.DonorTab.MY_SPONSORSHIPS,
            onClick = { onTabSelected(MithaqViewModel.DonorTab.MY_SPONSORSHIPS) },
            icon = { Icon(Icons.Default.Settings, contentDescription = "My covenants") },
            label = { Text("كفالاتي والعقود", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MithaqTeal,
                selectedTextColor = MithaqTeal,
                indicatorColor = MithaqSoftSage
            )
        )

        NavigationBarItem(
            selected = activeTab == MithaqViewModel.DonorTab.DASHBOARD,
            onClick = { onTabSelected(MithaqViewModel.DonorTab.DASHBOARD) },
            icon = { Icon(Icons.Default.Info, contentDescription = "Impact view") },
            label = { Text("تتبع الأثر واليقين", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MithaqTeal,
                selectedTextColor = MithaqTeal,
                indicatorColor = MithaqSoftSage
            )
        )

        NavigationBarItem(
            selected = activeTab == MithaqViewModel.DonorTab.DISCOVERY,
            onClick = { onTabSelected(MithaqViewModel.DonorTab.DISCOVERY) },
            icon = { Icon(Icons.Default.Favorite, contentDescription = "Sponsor New") },
            label = { Text("اكفل يتيماً", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MithaqTeal,
                selectedTextColor = MithaqTeal,
                indicatorColor = MithaqSoftSage
            )
        )
    }
}

// ---------------------- SUB TAB 1: Discovery Screen ----------------------
@Composable
fun DiscoveryTab(
    orphans: List<Orphan>,
    onSponsorClick: (Orphan) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Field Partner Section: Al Baraka Charitable Association
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("charity_partner_card"),
                colors = CardDefaults.cardColors(containerColor = MithaqTeal),
                shape = RoundedCornerShape(16.dp)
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
                        Text(
                            text = "شريكٌ مَيْدانيٌّ مُعتَمَد",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MithaqGoldLight,
                            modifier = Modifier
                                .background(MithaqTealDark, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )

                        Text(
                            text = "جَمْعِيَّةُ البَرَكَة الخَيْرِيَّة",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "بصفتها شريك ميثاق الحصري على الأرض، تتولى جمعية البركة الإشراف المادي، القانوني والصحي المباشر مع تقديم تقارير دورية آمنة وموثقة لضمان تنفيذ عقد الكفالة ومراقبة نمو اليتيم خطوة بخطوة.",
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = TextAlign.Right
                    )
                }
            }
        }

        item {
            Text(
                text = "يَتَائِم بَانْتِظَارِ مِيثَاقِ الكَفَالَةِ الآمِنَةِ:",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MithaqTeal,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                textAlign = TextAlign.Right
            )
        }

        items(orphans) { orphan ->
            OrphanDiscoveryCard(
                orphan = orphan,
                onSponsorClick = { onSponsorClick(orphan) }
            )
        }
    }
}

@Composable
fun OrphanDiscoveryCard(
    orphan: Orphan,
    onSponsorClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("orphan_card_${orphan.id}"),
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
                verticalAlignment = Alignment.Top
            ) {
                // Sponsorship Badge Status
                if (orphan.isSponsoredByMe) {
                    Box(
                        modifier = Modifier
                            .background(MithaqSuccess.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "تم جلب الكفالة",
                            color = MithaqSuccess,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .background(MithaqGold.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "بانتظار كافل",
                            color = MithaqGoldDark,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Child Header details
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = orphan.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MithaqTeal
                        )
                        Text(
                            text = "العمر: ${orphan.age} سنوات",
                            fontSize = 12.sp,
                            color = MithaqGray
                        )
                    }

                    // Dynamic Styled avatar
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (orphan.gender == "MALE") Color(0xFFE3F2FD) else Color(0xFFFCE4EC)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (orphan.gender == "MALE") "👦" else "👧",
                            fontSize = 24.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Sub-metrics badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End)
            ) {
                Badge(
                    containerColor = MithaqSoftSage,
                    contentColor = MithaqTealDark
                ) {
                    Text(orphan.healthStatus, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(3.dp))
                }

                Badge(
                    containerColor = MithaqGoldLight.copy(alpha = 0.3f),
                    contentColor = MithaqGoldDark
                ) {
                    Text(orphan.academicStatus, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(3.dp))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = orphan.orphanBio,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = MithaqCharcoal.copy(alpha = 0.8f),
                textAlign = TextAlign.Right
            )

            Spacer(modifier = Modifier.height(16.dp))

            // CTA Button "ابدأ الكفالة الآمنة الآن"
            Button(
                onClick = onSponsorClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (orphan.isSponsoredByMe) MithaqTealLight else MithaqGold
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("initiate_sponsor_btn_${orphan.id}")
            ) {
                Text(
                    text = if (orphan.isSponsoredByMe) "تعديل / تمديد عهد الكفالة" else "ابدأ الكفالة الآمنة الآن",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}


// ---------------------- SUB TAB 2: Transparency & Impact Tracker ----------------------
@Composable
fun TransparencyDashboardTab(
    sponsoredOrphans: List<Orphan>
) {
    var selectedOrphan by remember { mutableStateOf<Orphan?>(null) }

    // Auto set selected if null and non-empty
    LaunchedEffect(sponsoredOrphans) {
        if (selectedOrphan == null && sponsoredOrphans.isNotEmpty()) {
            selectedOrphan = sponsoredOrphans.first()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MithaqTealDark),
                shape = RoundedCornerShape(16.dp)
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
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "🔒 Security Authenticated",
                            tint = MithaqGoldLight
                        )

                        Text(
                            text = "لَوْحَةُ الشَّفَافِيَّةِ وَتَتَبُّع الأَثَر",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "بمقتضى حائجة اليقين، تعرض ميثاق بيانات حية توضح بدقة تطور حالة كل طفل تكفلت به دراسياً وصحياً على مدار الأيام والأشهر بشكل رسمي ومصدق ميدانياً.",
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = Color.White.copy(alpha = 0.8f),
                        textAlign = TextAlign.Right
                    )
                }
            }
        }

        if (sponsoredOrphans.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("😔", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "لا توجد أية كفالات نشطة حالياً تحت حسابك.",
                            fontWeight = FontWeight.Bold,
                            color = MithaqTeal,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "توجّه إلى خانة 'اكفل يتيماً' وابدأ عهداً جديداً لتتبع الأثر ميدانياً عن بعد.",
                            color = MithaqGray,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                }
            }
        } else {
            // Horizontal list to choose whose chart to see
            item {
                Text(
                    text = "اخْتَر اليَتِيمَ لِمُعَايَنَةِ تَطَوُّرِ حَالَتِهِ عَنْ بُعْد:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MithaqTeal,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Right
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    sponsoredOrphans.forEach { orphan ->
                        val isSelected = selectedOrphan?.id == orphan.id
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isSelected) MithaqTeal else MithaqCardBg)
                                .border(1.dp, MithaqTeal, RoundedCornerShape(20.dp))
                                .clickable { selectedOrphan = orphan }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = orphan.name,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else MithaqTeal
                            )
                        }
                    }
                }
            }

            // Display dynamic interactive statistics and charts for selected orphan
            selectedOrphan?.let { orphan ->
                item {
                    val progressList1 = orphan.academicProgressHistory.split(",").map { it.trim().toFloatOrNull() ?: 50f }
                    val progressList2 = orphan.healthProgressHistory.split(",").map { it.trim().toFloatOrNull() ?: 50f }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "المُنْحَنَى الدِّرَاسِي وَالاستِقْرَار الصَّحِي لـ «${orphan.name}»:",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MithaqTeal
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Render beautiful bar chart
                        MithaqBarChart(
                            progressValues1 = progressList1,
                            progressValues2 = progressList2
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Explanation of active care
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MithaqCreamBg),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MithaqCardBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = "الحَالَةُ المَيْدَانِيَّةُ الحَالِيَّة:",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MithaqGoldDark
                                )
                                Text(
                                    text = "التعليم: مستوى تصاعدي إيجابي بمعدل حضور 95%.",
                                    fontSize = 11.sp,
                                    color = MithaqTealDark,
                                    textAlign = TextAlign.Right
                                )
                                Text(
                                    text = "الصحة: استقرار تام مع متابعة الفحوصات واللقاحات الشفافة.",
                                    fontSize = 11.sp,
                                    color = MithaqTealDark,
                                    textAlign = TextAlign.Right
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


// ---------------------- SUB TAB 3: My Sponsorships Management ----------------------
@Composable
fun MySponsorshipsTab(
    sponsoredOrphans: List<Orphan>,
    onRenewClick: (Int) -> Unit,
    onTogglePath: (Int, String) -> Unit,
    onCancelClick: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "أَرْشِيفُ العُهُودِ وَإِدَارَةُ الكَفَالَاتِ:",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MithaqTeal,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (sponsoredOrphans.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "لا توجد عقود نشطة حالياً.",
                        color = MithaqGray,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(sponsoredOrphans) { orphan ->
                ActiveContractCard(
                    orphan = orphan,
                    onRenewClick = { onRenewClick(orphan.id) },
                    onTogglePath = { onTogglePath(orphan.id, orphan.sponsorshipType) },
                    onCancelClick = { onCancelClick(orphan.id) }
                )
            }
        }
    }
}

@Composable
fun ActiveContractCard(
    orphan: Orphan,
    onRenewClick: () -> Unit,
    onTogglePath: () -> Unit,
    onCancelClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active_contract_${orphan.id}"),
        colors = CardDefaults.cardColors(containerColor = MithaqCardBg),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MithaqTealLight.copy(alpha = 0.4f))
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
                // Period remaining
                Text(
                    text = "عقد ساري لِـ ${orphan.sponsorshipDurationMonths} شَهراً",
                    color = MithaqTealLight,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = orphan.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MithaqTeal
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "رعاية: ${orphan.sponsorshipType}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MithaqGoldDark,
                    modifier = Modifier
                        .background(MithaqGold.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "الحالة المیدانية: ${orphan.healthStatus.take(16)}...",
                    fontSize = 12.sp,
                    color = MithaqGray
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Divider(color = MithaqCardBorder, thickness = 1.dp)

            Spacer(modifier = Modifier.height(12.dp))

            // Flexible action controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Secondary action: Pause/Cancel
                OutlinedButton(
                    onClick = onCancelClick,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MithaqError.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MithaqError),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("إلغاء عهد مؤقتاً", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                // Primary change path button: modify sponsorship direction (Toggle study/health)
                Button(
                    onClick = onTogglePath,
                    colors = ButtonDefaults.buttonColors(containerColor = MithaqTealLight),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1.2f)
                ) {
                    Text("تعديل نمط الرعاية", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                // Renew Gold button
                Button(
                    onClick = onRenewClick,
                    colors = ButtonDefaults.buttonColors(containerColor = MithaqGold),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("تجديد العقد", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}


// ----------------------- SETUP SPONSORSHIP DIALOG -----------------------
@Composable
fun SponsorshipSetupDialog(
    orphan: Orphan,
    onDismiss: () -> Unit,
    onConfirm: (String, Int) -> Unit,
    title: String = "بدء كفالة آمنة جديدة",
    confirmButtonText: String = "مُبَايَعَة العَقْد والْكفَالَة"
) {
    var selectedType by remember { mutableStateOf("شامل") } // "دراسي", "صحي", "شامل"
    var selectedMonths by remember { mutableStateOf(12) } // 6, 12, 24

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MithaqTeal,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "أنت بصدد ميثاق رعاية اليتيم ${orphan.name} (العمر: ${orphan.age} سنوات). نرجو تخصيص التزامك:",
                    fontSize = 12.sp,
                    color = MithaqCharcoal.copy(alpha = 0.8f),
                    textAlign = TextAlign.Right,
                    lineHeight = 18.sp
                )

                Divider(color = MithaqCardBorder)

                // Choose Path Care
                Text(
                    text = "1. حَقْل وَنَوْع الرِّعَايَة المَطْلُوبَةِ:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MithaqTeal
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("دراسي", "صحي", "شامل").forEach { type ->
                        val isSel = selectedType == type
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSel) MithaqTeal else MithaqCreamBg)
                                .clickable { selectedType = type }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = type,
                                color = if (isSel) Color.White else MithaqTeal,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Choose Duration
                Text(
                    text = "2. مُدَّةُ العَقْدِ الزَّمَنِيَّةِ:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MithaqTeal
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(6, 12, 24).forEach { months ->
                        val isSel = selectedMonths == months
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSel) MithaqGold else MithaqCreamBg)
                                .clickable { selectedMonths = months }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$months شهور",
                                color = if (isSel) Color.White else MithaqTeal,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MithaqTeal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("تراجع", fontSize = 13.sp, color = MithaqTeal, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { onConfirm(selectedType, selectedMonths) },
                        colors = ButtonDefaults.buttonColors(containerColor = MithaqTeal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.8f)
                    ) {
                        Text(confirmButtonText, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}
