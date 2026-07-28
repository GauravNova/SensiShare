package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.components.HudCanvasView
import com.example.ui.components.SensitivitySliderItem
import com.example.ui.theme.*
import com.example.viewmodel.BuilderViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ControlBuilderScreen(
    viewModel: BuilderViewModel,
    onProceedToSensitivity: () -> Unit,
    onBackClick: () -> Unit
) {
    val buttons by viewModel.buttons.collectAsState()
    val selectedId by viewModel.selectedButtonId.collectAsState()

    val selectedButton = buttons.find { it.id == selectedId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Interactive HUD Builder", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                actions = {
                    Button(
                        onClick = onProceedToSensitivity,
                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary, contentColor = Color.Black),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Text("SENSITIVITY →", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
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
                .padding(12.dp)
        ) {
            // Interactive HUD Grid Canvas View
            HudCanvasView(
                buttons = buttons,
                selectedButtonId = selectedId,
                isEditMode = true,
                onButtonSelected = { viewModel.selectButton(it) },
                onButtonMoved = { id, x, y -> viewModel.moveButton(id, x, y) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Presets Quick Reset Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Preset Presets:", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(2, 3, 4, 5).forEach { finger ->
                        OutlinedButton(
                            onClick = { viewModel.resetToDefaultPreset(finger) },
                            modifier = Modifier.height(32.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, GreenPrimary)
                        ) {
                            Text("${finger} Finger", color = GreenPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Selected Button Adjustment Panel
            if (selectedButton != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, GreenPrimary)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Adjust: ${selectedButton.buttonType.label}",
                                color = GreenPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Row {
                                IconButton(
                                    onClick = { viewModel.toggleButtonLock() },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = if (selectedButton.isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                                        contentDescription = "Lock",
                                        tint = if (selectedButton.isLocked) Color.Red else TextSecondary
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.toggleButtonVisibility() },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = if (selectedButton.isVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "Visibility",
                                        tint = TextSecondary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Opacity Slider
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Opacity:", color = TextPrimary, fontSize = 12.sp, modifier = Modifier.width(60.dp))
                            Slider(
                                value = selectedButton.opacity,
                                onValueChange = { viewModel.updateButtonOpacity(it) },
                                valueRange = 0.1f..1.0f,
                                colors = SliderDefaults.colors(thumbColor = GreenPrimary, activeTrackColor = GreenPrimary),
                                modifier = Modifier.weight(1f)
                            )
                            Text("${(selectedButton.opacity * 100).toInt()}%", color = TextSecondary, fontSize = 12.sp)
                        }

                        // Size Slider
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Size:", color = TextPrimary, fontSize = 12.sp, modifier = Modifier.width(60.dp))
                            Slider(
                                value = selectedButton.widthDp.toFloat(),
                                onValueChange = { viewModel.updateButtonSize(it.toInt(), it.toInt()) },
                                valueRange = 30f..140f,
                                colors = SliderDefaults.colors(thumbColor = GreenPrimary, activeTrackColor = GreenPrimary),
                                modifier = Modifier.weight(1f)
                            )
                            Text("${selectedButton.widthDp}dp", color = TextSecondary, fontSize = 12.sp)
                        }

                        // Rotation Slider
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Rotate:", color = TextPrimary, fontSize = 12.sp, modifier = Modifier.width(60.dp))
                            Slider(
                                value = selectedButton.rotation,
                                onValueChange = { viewModel.updateButtonRotation(it) },
                                valueRange = 0f..360f,
                                colors = SliderDefaults.colors(thumbColor = GreenPrimary, activeTrackColor = GreenPrimary),
                                modifier = Modifier.weight(1f)
                            )
                            Text("${selectedButton.rotation.toInt()}°", color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Tap any control button on the HUD canvas above to edit size, position & opacity.", color = TextMuted, fontSize = 12.sp)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SensitivityEditorScreen(
    viewModel: BuilderViewModel,
    onProceedToUploadDetails: () -> Unit,
    onBackClick: () -> Unit
) {
    val sensitivities by viewModel.sensitivities.collectAsState()
    var selectedTab by remember { mutableStateOf(0) } // 0: Camera, 1: ADS, 2: Gyro, 3: ADS Gyro

    val tabTitles = listOf("Camera", "ADS", "Gyroscope", "ADS Gyro")

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Edit Sensitivity Values", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                        }
                    },
                    actions = {
                        Button(
                            onClick = onProceedToUploadDetails,
                            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary, contentColor = Color.Black),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Text("PUBLISH SETUP →", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBg)
                )

                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = DarkSurface,
                    contentColor = GreenPrimary
                ) {
                    tabTitles.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                        )
                    }
                }
            }
        },
        containerColor = DarkBg
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            val group = when (selectedTab) {
                0 -> sensitivities.camera
                1 -> sensitivities.ads
                2 -> sensitivities.gyro
                else -> sensitivities.adsGyro
            }

            fun updateGroup(newG: SensitivityGroup) {
                when (selectedTab) {
                    0 -> viewModel.updateCameraSensitivity(newG)
                    1 -> viewModel.updateAdsSensitivity(newG)
                    2 -> viewModel.updateGyroSensitivity(newG)
                    3 -> viewModel.updateAdsGyroSensitivity(newG)
                }
            }

            item {
                SensitivitySliderItem("TPP No Scope", group.tppNoScope, 400) { updateGroup(group.copy(tppNoScope = it)) }
                SensitivitySliderItem("FPP No Scope", group.fppNoScope, 400) { updateGroup(group.copy(fppNoScope = it)) }
                SensitivitySliderItem("Red Dot, Holographic, Aim Assist", group.redDot, 400) { updateGroup(group.copy(redDot = it)) }
                SensitivitySliderItem("2x Scope", group.scope2x, 400) { updateGroup(group.copy(scope2x = it)) }
                SensitivitySliderItem("3x Scope", group.scope3x, 400) { updateGroup(group.copy(scope3x = it)) }
                SensitivitySliderItem("4x Scope, VSS", group.scope4x, 400) { updateGroup(group.copy(scope4x = it)) }
                SensitivitySliderItem("6x Scope", group.scope6x, 400) { updateGroup(group.copy(scope6x = it)) }
                SensitivitySliderItem("8x Scope", group.scope8x, 400) { updateGroup(group.copy(scope8x = it)) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadScreen(
    builderViewModel: BuilderViewModel,
    currentUser: UserProfile?,
    onPublishSuccess: (LayoutSetup) -> Unit,
    onOpenVisualBuilder: () -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var device by remember { mutableStateOf(currentUser?.deviceName ?: "Android Phone") }
    var bgmiVersion by remember { mutableStateOf("3.5") }
    var fps by remember { mutableStateOf(90) }
    var fingerSetup by remember { mutableStateOf(4) }
    var gyroscope by remember { mutableStateOf(true) }
    var tagsInput by remember { mutableStateOf("4Claw, ZeroRecoil, BGMI3.5") }
    var weaponType by remember { mutableStateOf("Assault Rifle") }

    val controlButtons by builderViewModel.buttons.collectAsState()
    val sensitivities by builderViewModel.sensitivities.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(16.dp),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        item {
            Text(
                text = "Upload Complete BGMI Setup",
                color = TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "Share your control HUD layout & sensitivity with thousands of players.",
                color = TextSecondary,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Step 1: Open Visual Control HUD Builder Banner
            Card(
                onClick = onOpenVisualBuilder,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, GreenPrimary, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(GreenGlow),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.DashboardCustomize, contentDescription = null, tint = GreenPrimary)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Interactive HUD Canvas Builder", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Drag & resize buttons visually or adjust sensitivity", color = GreenPrimary, fontSize = 12.sp)
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = GreenPrimary)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Setup Details Form
            Text("SETUP DETAILS", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Setup Name (e.g., GodL 4-Claw Laser Spray)") },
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
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description & recoil tips") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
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

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = device,
                onValueChange = { device = it },
                label = { Text("Device Model (e.g., iPhone 15 Pro, ROG 8, iQOO 12)") },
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
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // FPS Selection
            Text("FPS Mode:", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(60, 90, 120).forEach { valFps ->
                    FilterChip(
                        selected = fps == valFps,
                        onClick = { fps = valFps },
                        label = { Text("$valFps FPS", fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GreenPrimary, selectedLabelColor = Color.Black)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Finger Setup
            Text("Finger Claw Setup:", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(2, 3, 4, 5).forEach { f ->
                    FilterChip(
                        selected = fingerSetup == f,
                        onClick = { fingerSetup = f },
                        label = { Text("$f Finger", fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GreenPrimary, selectedLabelColor = Color.Black)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (title.isBlank()) {
                        Toast.makeText(context, "Please enter a Setup Name!", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    val generatedCode = "${(1000..9999).random()}-${(1000..9999).random()}-${(1000..9999).random()}"
                    val newSetup = LayoutSetup(
                        id = "layout_" + System.currentTimeMillis(),
                        title = title,
                        description = description.ifBlank { "Custom BGMI layout created with BGMI Hub interactive editor." },
                        tags = tagsInput.split(",").map { it.trim() },
                        authorId = currentUser?.id ?: "u1",
                        authorName = currentUser?.displayName ?: "Pro Gamer",
                        authorPhoto = currentUser?.photoUrl ?: "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
                        authorVerified = currentUser?.isVerified ?: false,
                        device = device,
                        bgmiVersion = bgmiVersion,
                        fps = fps,
                        gyroscope = gyroscope,
                        fingerSetup = fingerSetup,
                        shareCode = generatedCode,
                        sensitivities = sensitivities,
                        controlButtons = controlButtons,
                        weaponType = weaponType
                    )
                    onPublishSuccess(newSetup)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary, contentColor = Color.Black),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("PUBLISH TO COMMUNITY", fontWeight = FontWeight.Black, fontSize = 16.sp)
            }
        }
    }
}
