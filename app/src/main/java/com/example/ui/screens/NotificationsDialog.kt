package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Notification
import com.example.ui.theme.*
import com.example.ui.viewmodel.MithaqViewModel

@Composable
fun NotificationsDialog(
    viewModel: MithaqViewModel,
    onDismiss: () -> Unit
) {
    val notifications by viewModel.allNotifications.collectAsStateWithLifecycle()
    val unreadCount by viewModel.unreadNotificationsCount.collectAsStateWithLifecycle()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.85f)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, MithaqCardBorder, RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = MithaqCreamBg)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header of Dialog
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .background(Color.White, CircleShape)
                            .border(1.dp, MithaqCardBorder, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = MithaqTeal
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MithaqGoldDark)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "$unreadCount غير مقروء",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        Text(
                            text = "مركز التنبيهات والتقارير",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MithaqTealDark
                        )
                    }
                }

                HorizontalDivider(color = MithaqCardBorder)

                // Quick Actions row
                if (notifications.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { viewModel.markAllNotificationsAsRead() },
                            colors = ButtonDefaults.textButtonColors(contentColor = MithaqTeal)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "تحديد الكل كمقروء",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Text(
                            text = "تقارير الأداء التعليمي والصحي لحالات كفالتك:",
                            fontSize = 11.sp,
                            color = MithaqGray,
                            textAlign = TextAlign.Right
                        )
                    }
                }

                // Main Area
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    if (notifications.isEmpty()) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(MithaqSoftSage),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = "No alerts",
                                    tint = MithaqTeal,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                            Text(
                                text = "صندوق الوارد فارغ",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MithaqTeal
                            )
                            Text(
                                text = "لا يوجد تنبيهات أو تقارير في الوقت الحالي. عند توليد المشرِّف تقريراً دراسياً، طبياً أو معيشياً للطفل، فستجده فوراً في هذا القسم المخصّص.",
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                color = MithaqCharcoal.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(notifications) { notif ->
                                NotificationRowItem(
                                    notification = notif,
                                    onReadClick = { viewModel.markNotificationAsRead(notif.id) },
                                    onDeleteClick = { viewModel.deleteNotificationById(notif.id) }
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MithaqCardBorder)

                // Footer Simulator Action Area
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "قسم المحاكاة والمتابعة الفورية (تحديث فوري)",
                        fontSize = 11.sp,
                        color = MithaqGray,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = { viewModel.simulateIncomingOrphanReport() },
                        colors = ButtonDefaults.buttonColors(containerColor = MithaqTeal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "توليد تقرير محاكاة تجريبي جديد ⚡",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationRowItem(
    notification: Notification,
    onReadClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val bgCol = if (notification.isRead) Color.White else MithaqSoftSage.copy(alpha = 0.6f)
    val borderCol = if (notification.isRead) MithaqCardBorder else MithaqTeal.copy(alpha = 0.5f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = bgCol),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, borderCol)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.End
        ) {
            // Category tag & Date Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatTimeAgo(notification.timestamp),
                    fontSize = 11.sp,
                    color = MithaqGray
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Tag label
                    val tagBg = when (notification.type) {
                        "ACADEMIC" -> MithaqTeal
                        "HEALTH" -> MithaqGold
                        else -> MithaqTealDark
                    }
                    val tagLabel = when (notification.type) {
                        "ACADEMIC" -> "مسار دراسي 📚"
                        "HEALTH" -> "متابعة صحية 🩺"
                        else -> "حالة معيشية 🏡"
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(tagBg)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = tagLabel,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    // Little red bullet for Unread status
                    if (!notification.isRead) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(MithaqError)
                        )
                    }
                }
            }

            // Title
            Text(
                text = notification.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MithaqTealDark,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )

            // Message Body
            Text(
                text = notification.message,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = MithaqCharcoal,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(2.dp))

            HorizontalDivider(color = MithaqCardBorder.copy(alpha = 0.5f))

            // Actions for Single Item
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete notification",
                        tint = MithaqError.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                }

                if (!notification.isRead) {
                    Text(
                        text = "تحديد كمقروء ✔",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MithaqTeal,
                        modifier = Modifier
                            .clickable { onReadClick() }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                } else {
                    Text(
                        text = "تمت قراءته",
                        fontSize = 11.sp,
                        color = MithaqGray
                    )
                }
            }
        }
    }
}

private fun formatTimeAgo(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    return when {
        diff < 60000 -> "الآن"
        diff < 3600000 -> "منذ ${diff / 60000} دقيقة"
        diff < 86400000 -> "منذ ${diff / 3600000} ساعة"
        else -> "منذ ${diff / 86400000} يوم"
    }
}
