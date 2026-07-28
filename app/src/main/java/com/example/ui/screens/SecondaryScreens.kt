package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.LayoutSetup
import com.example.model.NotificationItem
import com.example.model.NotificationType
import com.example.ui.components.LayoutCard
import com.example.ui.theme.*

@Composable
fun NotificationsScreen(
    notifications: List<NotificationItem>,
    onMarkAllRead: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Notifications", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Black)
                TextButton(onClick = onMarkAllRead) {
                    Text("Mark all read", color = GreenPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        if (notifications.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                    Text("No notifications yet!", color = TextMuted)
                }
            }
        } else {
            items(notifications) { notif ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = if (notif.isRead) DarkSurface else DarkSurfaceVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                        ) {
                            AsyncImage(
                                model = notif.actorPhoto,
                                contentDescription = notif.actorName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = notif.actorName,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = notif.message,
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BookmarksScreen(
    bookmarkedLayouts: List<LayoutSetup>,
    onLayoutClick: (LayoutSetup) -> Unit,
    onRemoveBookmark: (String) -> Unit
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Saved BGMI Layouts", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Black)
                Text("Quickly copy codes or inspect sensitivity settings", color = TextSecondary, fontSize = 12.sp)
            }
        }

        if (bookmarkedLayouts.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Outlined.BookmarkBorder, contentDescription = null, tint = TextMuted, modifier = Modifier.size(54.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("No saved layouts yet", color = TextPrimary, fontWeight = FontWeight.Bold)
                        Text("Bookmark setups while browsing to access them here.", color = TextMuted, fontSize = 12.sp)
                    }
                }
            }
        } else {
            items(bookmarkedLayouts) { layout ->
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    LayoutCard(
                        layout = layout,
                        isBookmarked = true,
                        onCardClick = { onLayoutClick(layout) },
                        onBookmarkClick = { onRemoveBookmark(layout.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    onNavigateToStatic: (String) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    var notifsEnabled by remember { mutableStateOf(true) }
    var soundEnabled by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(16.dp),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        item {
            Text("Settings & Preferences", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.height(16.dp))

            Text("APP PREFERENCES", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Push Notifications", color = TextPrimary)
                        Switch(checked = notifsEnabled, onCheckedChange = { notifsEnabled = it }, colors = SwitchDefaults.colors(checkedThumbColor = GreenPrimary))
                    }
                    HorizontalDivider(color = DarkBorder)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Haptic Feedback & Sound", color = TextPrimary)
                        Switch(checked = soundEnabled, onCheckedChange = { soundEnabled = it }, colors = SwitchDefaults.colors(checkedThumbColor = GreenPrimary))
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("INFORMATION & LEGAL", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface)
            ) {
                Column {
                    SettingsRow("About BGMI Hub") { onNavigateToStatic("about") }
                    HorizontalDivider(color = DarkBorder)
                    SettingsRow("Privacy Policy") { onNavigateToStatic("privacy") }
                    HorizontalDivider(color = DarkBorder)
                    SettingsRow("Terms of Service") { onNavigateToStatic("terms") }
                    HorizontalDivider(color = DarkBorder)
                    SettingsRow("Help & Support") { onNavigateToStatic("help") }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ErrorRed, contentColor = Color.White),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("LOG OUT ACCOUNT", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun SettingsRow(title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = TextPrimary, fontSize = 14.sp)
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    onDeletePost: (String) -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Moderation Panel", color = TextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBg)
            )
        },
        containerColor = DarkBg
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text("ANALYTICS OVERVIEW", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminMetricCard("Total Users", "142,500", Modifier.weight(1f))
                AdminMetricCard("Total Setups", "28,900", Modifier.weight(1f))
                AdminMetricCard("Reports", "3 Pending", Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("MODERATION ACTIONS", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Verify Creator Accounts", fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("Approve badge verification requests from top esports players", color = TextSecondary, fontSize = 12.sp)

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { Toast.makeText(context, "Creator Verified!", Toast.LENGTH_SHORT).show() },
                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary, contentColor = Color.Black),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Approve Creator Badges", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminMetricCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(value, color = GreenPrimary, fontSize = 18.sp, fontWeight = FontWeight.Black)
            Text(title, color = TextSecondary, fontSize = 11.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaticInfoScreen(
    type: String,
    onBackClick: () -> Unit
) {
    val (title, content) = when (type) {
        "privacy" -> "Privacy Policy" to "BGMI Hub respects user privacy. We do not sell personal data. All sensitivity and HUD settings shared remain public to the community."
        "terms" -> "Terms of Service" to "By using BGMI Hub, players agree not to upload offensive content or fake codes. Misleading layout codes may be moderated or removed."
        "help" -> "Help & Support" to "Need assistance with copying control codes or setting up gyro sensitivity? Contact support@bgmihub.com or join our Discord server."
        else -> "About BGMI Hub" to "BGMI Hub is the premier community platform for Battlegrounds Mobile India players to build, share, copy, and optimize complete control layouts and sensitivity settings."
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, color = TextPrimary) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBg)
            )
        },
        containerColor = DarkBg
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
        ) {
            Text(title, fontSize = 22.sp, fontWeight = FontWeight.Black, color = TextPrimary)
            Spacer(modifier = Modifier.height(12.dp))
            Text(content, fontSize = 14.sp, color = TextSecondary)
        }
    }
}
