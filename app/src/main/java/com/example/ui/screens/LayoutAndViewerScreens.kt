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
import com.example.model.*
import com.example.ui.components.HudCanvasView
import com.example.ui.components.LayoutCard
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayoutViewerScreen(
    layout: LayoutSetup?,
    comments: List<Comment>,
    isLiked: Boolean,
    isBookmarked: Boolean,
    isFollowingAuthor: Boolean,
    onLikeClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    onFollowClick: () -> Unit,
    onAddComment: (String) -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    var newCommentText by remember { mutableStateOf("") }
    var selectedSensTab by remember { mutableStateOf(0) } // 0: Camera, 1: ADS, 2: Gyro, 3: ADS Gyro

    if (layout == null) {
        Box(modifier = Modifier.fillMaxSize().background(DarkBg), contentAlignment = Alignment.Center) {
            Text("Layout not found", color = TextPrimary)
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(layout.title, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = onBookmarkClick) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (isBookmarked) GreenPrimary else TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBg)
            )
        },
        containerColor = DarkBg
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            // Author Bar
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, GreenPrimary, CircleShape)
                        ) {
                            AsyncImage(
                                model = layout.authorPhoto,
                                contentDescription = layout.authorName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(layout.authorName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                if (layout.authorVerified) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(16.dp))
                                }
                            }
                            Text("Device: ${layout.device}", color = TextSecondary, fontSize = 12.sp)
                        }

                        Button(
                            onClick = onFollowClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFollowingAuthor) DarkSurfaceVariant else GreenPrimary,
                                contentColor = if (isFollowingAuthor) TextPrimary else Color.Black
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(if (isFollowingAuthor) "FOLLOWING" else "FOLLOW", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }

            // Share Code Box
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant),
                    border = androidx.compose.foundation.BorderStroke(1.dp, GreenPrimary)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("BGMI SHARE CODE", color = GreenPrimary, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                            Text(layout.shareCode, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Black)
                        }

                        Button(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("BGMI Code", layout.shareCode)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Code copied: ${layout.shareCode}", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary, contentColor = Color.Black),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("COPY", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }

            // Recreated Control Layout HUD Canvas
            item {
                Text("RECREATED CONTROL HUD LAYOUT", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp, bottom = 6.dp))
                HudCanvasView(
                    buttons = layout.controlButtons,
                    isEditMode = false,
                    modifier = Modifier.fillMaxWidth().height(220.dp)
                )
            }

            // Sensitivity Breakdown Section
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text("SENSITIVITY BREAKDOWN", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))

                TabRow(
                    selectedTabIndex = selectedSensTab,
                    containerColor = DarkSurface,
                    contentColor = GreenPrimary
                ) {
                    listOf("Camera", "ADS", "Gyroscope", "ADS Gyro").forEachIndexed { idx, label ->
                        Tab(
                            selected = selectedSensTab == idx,
                            onClick = { selectedSensTab = idx },
                            text = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        )
                    }
                }

                val grp = when (selectedSensTab) {
                    0 -> layout.sensitivities.camera
                    1 -> layout.sensitivities.ads
                    2 -> layout.sensitivities.gyro
                    else -> layout.sensitivities.adsGyro
                }

                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        SensRow("TPP No Scope", grp.tppNoScope)
                        SensRow("FPP No Scope", grp.fppNoScope)
                        SensRow("Red Dot / Holo", grp.redDot)
                        SensRow("2x Scope", grp.scope2x)
                        SensRow("3x Scope", grp.scope3x)
                        SensRow("4x Scope", grp.scope4x)
                        SensRow("6x Scope", grp.scope6x)
                        SensRow("8x Scope", grp.scope8x)
                    }
                }
            }

            // Comments Section Header
            item {
                Spacer(modifier = Modifier.height(20.dp))
                Text("COMMUNITY COMMENTS (${comments.size})", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                // Add Comment Box
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newCommentText,
                        onValueChange = { newCommentText = it },
                        placeholder = { Text("Write a comment...", color = TextMuted) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GreenPrimary,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = DarkSurface,
                            unfocusedContainerColor = DarkSurface
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (newCommentText.isNotBlank()) {
                                onAddComment(newCommentText)
                                newCommentText = ""
                            }
                        },
                        modifier = Modifier.background(GreenPrimary, CircleShape)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.Black)
                    }
                }
            }

            // Comments List
            items(comments) { comment ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant)
                ) {
                    Row(modifier = Modifier.padding(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                        ) {
                            AsyncImage(
                                model = comment.userPhoto,
                                contentDescription = comment.userName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(comment.userName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                if (comment.userVerified) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(14.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(comment.content, color = TextPrimary, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SensRow(label: String, valNum: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = TextPrimary, fontSize = 13.sp)
        Text("$valNum%", color = GreenPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
fun CreatorProfileScreen(
    user: UserProfile?,
    userLayouts: List<LayoutSetup>,
    isFollowing: Boolean,
    onFollowToggle: () -> Unit,
    onLayoutClick: (LayoutSetup) -> Unit,
    onBackClick: () -> Unit
) {
    if (user == null) return

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        // Banner & Avatar Header
        item {
            Box(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                AsyncImage(
                    model = user.coverBannerUrl,
                    contentDescription = "Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(140.dp)
                )

                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .padding(12.dp)
                        .background(DarkSurface.copy(alpha = 0.8f), CircleShape)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }

                // Avatar
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 20.dp)
                        .size(90.dp)
                        .clip(CircleShape)
                        .border(3.dp, GreenPrimary, CircleShape)
                        .background(DarkSurface)
                ) {
                    AsyncImage(
                        model = user.photoUrl,
                        contentDescription = user.displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // Profile Info
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(user.displayName, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Black)
                            if (user.isVerified) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(18.dp))
                            }
                        }
                        Text("@${user.username}", color = TextSecondary, fontSize = 13.sp)
                    }

                    Button(
                        onClick = onFollowToggle,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isFollowing) DarkSurfaceVariant else GreenPrimary,
                            contentColor = if (isFollowing) TextPrimary else Color.Black
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isFollowing) "FOLLOWING" else "FOLLOW", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(user.bio, color = TextPrimary, fontSize = 13.sp)

                Spacer(modifier = Modifier.height(12.dp))

                // Stats Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkSurface, RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    ProfileStatItem("Rank", user.rank)
                    ProfileStatItem("K/D", "${user.kd}")
                    ProfileStatItem("Followers", "${user.followersCount}")
                    ProfileStatItem("Uploads", "${user.totalUploads}")
                }
            }
        }

        // Uploads Header
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Text("CREATED SETUPS (${userLayouts.size})", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(modifier = Modifier.height(8.dp))
        }

        items(userLayouts) { layout ->
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                LayoutCard(
                    layout = layout,
                    onCardClick = { onLayoutClick(layout) }
                )
            }
        }
    }
}

@Composable
fun ProfileStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = GreenPrimary, fontWeight = FontWeight.Black, fontSize = 15.sp)
        Text(label, color = TextSecondary, fontSize = 11.sp)
    }
}
