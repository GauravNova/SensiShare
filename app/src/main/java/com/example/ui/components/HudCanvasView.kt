package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ControlButtonConfig
import com.example.model.ControlButtonType
import com.example.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun HudCanvasView(
    modifier: Modifier = Modifier,
    buttons: List<ControlButtonConfig>,
    selectedButtonId: String? = null,
    isEditMode: Boolean = false,
    onButtonSelected: (String) -> Unit = {},
    onButtonMoved: (String, Float, Float) -> Unit = { _, _, _ -> }
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(240.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0D1117))
            .border(1.dp, if (isEditMode) GreenPrimary else DarkBorder, RoundedCornerShape(16.dp))
    ) {
        val containerWidthPx = constraints.maxWidth.toFloat()
        val containerHeightPx = constraints.maxHeight.toFloat()

        // Background Tactical Map / Grid lines
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gridSpacing = 30.dp.toPx()
            val strokeWidth = 1.dp.toPx()
            val pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)

            // Draw grid lines
            var x = 0f
            while (x < size.width) {
                drawLine(
                    color = Color(0xFF21262D),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = strokeWidth,
                    pathEffect = pathEffect
                )
                x += gridSpacing
            }
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = Color(0xFF21262D),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = strokeWidth,
                    pathEffect = pathEffect
                )
                y += gridSpacing
            }

            // Center crosshair
            drawLine(
                color = GreenPrimary.copy(alpha = 0.25f),
                start = Offset(size.width / 2, 0f),
                end = Offset(size.width / 2, size.height),
                strokeWidth = 1.5f
            )
            drawLine(
                color = GreenPrimary.copy(alpha = 0.25f),
                start = Offset(0f, size.height / 2),
                end = Offset(size.width, size.height / 2),
                strokeWidth = 1.5f
            )
        }

        // HUD Status Banner in center
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .alpha(0.35f)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.GpsFixed,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = if (isEditMode) "HUD BUILDER ACTIVE" else "BGMI CONTROL HUD RECREATED",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
            }
        }

        // Render Control Buttons
        buttons.filter { it.isVisible }.forEach { button ->
            val isSelected = button.id == selectedButtonId && isEditMode

            // Calculate pixel position based on percentage
            val posX = (button.xPercent / 100f * containerWidthPx).coerceIn(0f, containerWidthPx - button.widthDp)
            val posY = (button.yPercent / 100f * containerHeightPx).coerceIn(0f, containerHeightPx - button.heightDp)

            Box(
                modifier = Modifier
                    .offset { IntOffset(posX.roundToInt(), posY.roundToInt()) }
                    .size(button.widthDp.dp, button.heightDp.dp)
                    .rotate(button.rotation)
                    .alpha(button.opacity)
                    .clip(if (button.buttonType == ControlButtonType.JOYSTICK || button.buttonType == ControlButtonType.EYE_BUTTON) CircleShape else RoundedCornerShape(10.dp))
                    .background(
                        when {
                            isSelected -> GreenPrimary.copy(alpha = 0.45f)
                            button.buttonType == ControlButtonType.FIRE_LEFT || button.buttonType == ControlButtonType.FIRE_RIGHT -> Color(0x66FF4D4D)
                            button.buttonType == ControlButtonType.SCOPE -> Color(0x6638BDF8)
                            button.buttonType == ControlButtonType.JOYSTICK -> Color(0x5500FF66)
                            else -> Color(0x6630363D)
                        }
                    )
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) GreenPrimary else if (button.isLocked) Color.Red.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.3f),
                        shape = if (button.buttonType == ControlButtonType.JOYSTICK || button.buttonType == ControlButtonType.EYE_BUTTON) CircleShape else RoundedCornerShape(10.dp)
                    )
                    .pointerInput(button.id, isEditMode, button.isLocked) {
                        if (isEditMode && !button.isLocked) {
                            detectDragGestures(
                                onDragStart = { onButtonSelected(button.id) },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    val newXPx = (posX + dragAmount.x).coerceIn(0f, containerWidthPx - button.widthDp)
                                    val newYPx = (posY + dragAmount.y).coerceIn(0f, containerHeightPx - button.heightDp)
                                    val newXPercent = (newXPx / containerWidthPx) * 100f
                                    val newYPercent = (newYPx / containerHeightPx) * 100f
                                    onButtonMoved(button.id, newXPercent, newYPercent)
                                }
                            )
                        }
                    }
                    .clickable(enabled = isEditMode) {
                        onButtonSelected(button.id)
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(2.dp)
                ) {
                    val icon = getButtonIcon(button.buttonType)
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = button.buttonType.label,
                            tint = if (isSelected) GreenPrimary else Color.White,
                            modifier = Modifier.size((button.heightDp * 0.45f).coerceIn(14f, 32f).dp)
                        )
                    }
                    if (button.heightDp >= 36) {
                        Text(
                            text = getShortLabel(button.buttonType),
                            color = Color.White,
                            fontSize = (button.heightDp * 0.18f).coerceIn(8f, 12f).sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

private fun getButtonIcon(type: ControlButtonType) = when (type) {
    ControlButtonType.FIRE_LEFT, ControlButtonType.FIRE_RIGHT -> Icons.Default.LocalFireDepartment
    ControlButtonType.JOYSTICK -> Icons.Default.OpenWith
    ControlButtonType.SCOPE -> Icons.Default.FilterCenterFocus
    ControlButtonType.JUMP -> Icons.Default.ArrowUpward
    ControlButtonType.CROUCH -> Icons.Default.VerticalAlignBottom
    ControlButtonType.PRONE -> Icons.Default.HorizontalRule
    ControlButtonType.PEEK_LEFT -> Icons.Default.ChevronLeft
    ControlButtonType.PEEK_RIGHT -> Icons.Default.ChevronRight
    ControlButtonType.RELOAD -> Icons.Default.Autorenew
    ControlButtonType.BAG -> Icons.Default.ShoppingBag
    ControlButtonType.MAP -> Icons.Default.Map
    ControlButtonType.HEAL -> Icons.Default.MedicalServices
    ControlButtonType.GRENADE -> Icons.Default.Dangerous
    ControlButtonType.EYE_BUTTON -> Icons.Default.Visibility
    ControlButtonType.DRIVE -> Icons.Default.DirectionsCar
    ControlButtonType.EXIT_VEHICLE -> Icons.Default.ExitToApp
    ControlButtonType.SEAT_SWITCH -> Icons.Default.AirlineSeatReclineNormal
    ControlButtonType.SPRINT -> Icons.Default.DirectionsRun
    ControlButtonType.AUTO_RUN -> Icons.Default.FastForward
    ControlButtonType.REVIVE -> Icons.Default.HealthAndSafety
    ControlButtonType.SETTINGS -> Icons.Default.Settings
    ControlButtonType.MIC -> Icons.Default.Mic
    ControlButtonType.SPEAKER -> Icons.Default.VolumeUp
    else -> Icons.Default.RadioButtonChecked
}

private fun getShortLabel(type: ControlButtonType) = when (type) {
    ControlButtonType.FIRE_LEFT -> "FIRE L"
    ControlButtonType.FIRE_RIGHT -> "FIRE R"
    ControlButtonType.JOYSTICK -> "MOVE"
    ControlButtonType.SCOPE -> "SCOPE"
    ControlButtonType.JUMP -> "JUMP"
    ControlButtonType.CROUCH -> "CROUCH"
    ControlButtonType.PRONE -> "PRONE"
    ControlButtonType.PEEK_LEFT -> "PEEK L"
    ControlButtonType.PEEK_RIGHT -> "PEEK R"
    ControlButtonType.RELOAD -> "RELOAD"
    ControlButtonType.BAG -> "BAG"
    ControlButtonType.MAP -> "MAP"
    ControlButtonType.HEAL -> "HEAL"
    ControlButtonType.GRENADE -> "NADE"
    ControlButtonType.QUICK_CHAT -> "CHAT"
    ControlButtonType.EYE_BUTTON -> "EYE"
    ControlButtonType.DRIVE -> "DRIVE"
    ControlButtonType.EXIT_VEHICLE -> "EXIT"
    ControlButtonType.SEAT_SWITCH -> "SEAT"
    ControlButtonType.SPRINT -> "SPRINT"
    ControlButtonType.AUTO_RUN -> "AUTO"
    ControlButtonType.REVIVE -> "REVIVE"
    ControlButtonType.SETTINGS -> "SET"
    ControlButtonType.MIC -> "MIC"
    ControlButtonType.SPEAKER -> "SPK"
}
