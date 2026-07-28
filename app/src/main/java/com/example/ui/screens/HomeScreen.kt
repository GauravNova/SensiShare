package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.LayoutSetup
import com.example.model.UserProfile
import com.example.ui.components.LayoutCard
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    featuredLayouts: List<LayoutSetup>,
    trendingLayouts: List<LayoutSetup>,
    allLayouts: List<LayoutSetup>,
    topCreators: List<UserProfile>,
    onLayoutClick: (LayoutSetup) -> Unit,
    onCreatorClick: (UserProfile) -> Unit,
    onLikeClick: (String) -> Unit,
    onBookmarkClick: (String) -> Unit,
    onCategorySelected: (String) -> Unit
) {
    val categories = listOf("All", "4 Claw", "3 Claw", "Full Gyro", "No Gyro", "Snipers", "iPad")
    var selectedCategory by remember { mutableStateOf("All") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        // Hero Announcement Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF1B3822), Color(0xFF0F2014))
                        )
                    )
                    .border(1.dp, GreenPrimary.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                    .padding(18.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = GreenPrimary,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "BGMI 3.5 UPDATE",
                                color = Color.Black,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("SEASON RANK BOOST", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Master Zero-Recoil Laser Sprays",
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Explore 10,000+ verified control HUD codes & sensitivity presets from Conqueror players.",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Categories Pills Row
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                items(categories) { category ->
                    val isSelected = category == selectedCategory
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedCategory = category
                            onCategorySelected(category)
                        },
                        label = { Text(category, fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GreenPrimary,
                            selectedLabelColor = Color.Black,
                            containerColor = DarkSurface,
                            labelColor = TextPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = DarkBorder,
                            selectedBorderColor = GreenPrimary
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
                }
            }
        }

        // Top BGMI Creators Row
        item {
            Column(modifier = Modifier.padding(top = 16.dp)) {
                SectionHeader(title = "Top Pro Creators", actionText = "See All")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
                ) {
                    items(topCreators) { creator ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(90.dp)
                                .clickable { onCreatorClick(creator) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, GreenPrimary, CircleShape)
                            ) {
                                AsyncImage(
                                    model = creator.photoUrl,
                                    contentDescription = creator.displayName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = creator.displayName,
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = "${creator.fingerSetup} Finger",
                                color = TextSecondary,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }

        // Trending Today Section
        item {
            SectionHeader(title = "🔥 Trending Today")
        }

        items(trendingLayouts) { layout ->
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                LayoutCard(
                    layout = layout,
                    onCardClick = { onLayoutClick(layout) },
                    onAuthorClick = {
                        val author = topCreators.find { it.id == layout.authorId } ?: UserProfile(id = layout.authorId, displayName = layout.authorName)
                        onCreatorClick(author)
                    },
                    onLikeClick = { onLikeClick(layout.id) },
                    onBookmarkClick = { onBookmarkClick(layout.id) }
                )
            }
        }

        // New Uploads Section
        item {
            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader(title = "⚡ New Community Uploads")
        }

        items(allLayouts) { layout ->
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                LayoutCard(
                    layout = layout,
                    onCardClick = { onLayoutClick(layout) },
                    onAuthorClick = {
                        val author = topCreators.find { it.id == layout.authorId } ?: UserProfile(id = layout.authorId, displayName = layout.authorName)
                        onCreatorClick(author)
                    },
                    onLikeClick = { onLikeClick(layout.id) },
                    onBookmarkClick = { onBookmarkClick(layout.id) }
                )
            }
        }
    }
}

@Composable
fun SectionHeader(title: String, actionText: String? = null, onActionClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Black
        )
        if (actionText != null) {
            Text(
                text = actionText,
                color = GreenPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onActionClick() }
            )
        }
    }
}
