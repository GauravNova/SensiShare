package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LayoutSetup
import com.example.model.UserProfile
import com.example.ui.components.LayoutCard
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    layouts: List<LayoutSetup>,
    topCreators: List<UserProfile>,
    currentQuery: String,
    currentSort: String,
    currentFinger: Int?,
    currentGyro: Boolean?,
    onQueryChange: (String) -> Unit,
    onSortChange: (String) -> Unit,
    onFingerFilterChange: (Int?) -> Unit,
    onGyroFilterChange: (Boolean?) -> Unit,
    onLayoutClick: (LayoutSetup) -> Unit,
    onCreatorClick: (UserProfile) -> Unit,
    onLikeClick: (String) -> Unit,
    onBookmarkClick: (String) -> Unit
) {
    val sortOptions = listOf("Trending", "Newest", "Most Downloaded", "Most Liked", "Highest Rated")
    val fingerOptions = listOf(null to "Any Claw", 2 to "2 Finger", 3 to "3 Finger", 4 to "4 Finger", 5 to "5 Finger")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        // Search & Filter Header
        item {
            Column(modifier = Modifier.padding(16.dp)) {
                // Search TextField
                OutlinedTextField(
                    value = currentQuery,
                    onValueChange = onQueryChange,
                    placeholder = { Text("Search layout, author, device, or tag...", color = TextMuted) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = GreenPrimary) },
                    trailingIcon = {
                        if (currentQuery.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", tint = TextSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GreenPrimary,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = DarkSurface,
                        unfocusedContainerColor = DarkSurface
                    ),
                    shape = RoundedCornerShape(16.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Sort Options Pills Row
                Text("Sort By:", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(sortOptions) { sort ->
                        val isSelected = sort == currentSort
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSortChange(sort) },
                            label = { Text(sort, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GreenPrimary,
                                selectedLabelColor = Color.Black,
                                containerColor = DarkSurface,
                                labelColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Finger Setup Options Pills Row
                Text("Finger Setup:", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(fingerOptions) { (valNum, labelText) ->
                        val isSelected = currentFinger == valNum
                        FilterChip(
                            selected = isSelected,
                            onClick = { onFingerFilterChange(valNum) },
                            label = { Text(labelText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GreenPrimary,
                                selectedLabelColor = Color.Black,
                                containerColor = DarkSurface,
                                labelColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }
        }

        // Layout Cards Feed
        if (layouts.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.SearchOff,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No setups found matching filters", color = TextPrimary, fontWeight = FontWeight.Bold)
                        Text("Try clearing filters or search terms", color = TextSecondary, fontSize = 12.sp)
                    }
                }
            }
        } else {
            items(layouts) { layout ->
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
}
