package com.example.myapplication.Corecomponents

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.*

@Composable
fun PremiumTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = true
) {
    var isFocused by remember { mutableStateOf(false) }

    val bottomLineColor by animateColorAsState(
        targetValue = when {
            isError -> ErrorRed
            isFocused -> NeonCyan
            else -> SurfaceGlass
        },
        animationSpec = tween(300),
        label = "BottomLineColor"
    )

    val backgroundColor by animateColorAsState(
        targetValue = if (isFocused) SurfaceGlass.copy(alpha = 0.08f) else SurfaceGlass.copy(alpha = 0.03f),
        animationSpec = tween(300),
        label = "BgColor"
    )

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .onFocusChanged { isFocused = it.isFocused }
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
            .background(backgroundColor),
        textStyle = TextStyle(
            color = TextPrimary,
            fontSize = 16.sp,
            fontFamily = Typography.bodyLarge.fontFamily
        ),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        cursorBrush = SolidColor(NeonCyan),
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty() && !isFocused) {
                    Text(
                        text = placeholder,
                        color = TextSecondary,
                        fontSize = 16.sp,
                        fontFamily = Typography.bodyLarge.fontFamily
                    )
                }
                innerTextField()
                
                // Bottom animated line
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(bottomLineColor)
                )
            }
        }
    )
}
