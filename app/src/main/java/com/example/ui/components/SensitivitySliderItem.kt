package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun SensitivitySliderItem(
    label: String,
    value: Int,
    maxVal: Int = 400,
    minVal: Int = 1,
    onValueChange: (Int) -> Unit
) {
    var textInput by remember(value) { mutableStateOf(value.toString()) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .background(DarkSurfaceVariant, RoundedCornerShape(12.dp))
            .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )

            // Direct Number Input Field
            OutlinedTextField(
                value = textInput,
                onValueChange = { input ->
                    textInput = input
                    val num = input.toIntOrNull()
                    if (num != null) {
                        onValueChange(num.coerceIn(minVal, maxVal))
                    }
                },
                modifier = Modifier
                    .width(72.dp)
                    .height(42.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GreenPrimary,
                    unfocusedBorderColor = DarkBorder,
                    focusedTextColor = GreenPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = DarkBg,
                    unfocusedContainerColor = DarkBg
                ),
                shape = RoundedCornerShape(8.dp)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "$minVal%", color = TextMuted, fontSize = 11.sp)
            Slider(
                value = value.toFloat(),
                onValueChange = {
                    val intVal = it.toInt()
                    textInput = intVal.toString()
                    onValueChange(intVal)
                },
                valueRange = minVal.toFloat()..maxVal.toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = GreenPrimary,
                    activeTrackColor = GreenPrimary,
                    inactiveTrackColor = DarkBorder
                ),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            )
            Text(text = "$maxVal%", color = TextMuted, fontSize = 11.sp)
        }
    }
}
