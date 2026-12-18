package com.example.wardrobe_client.presentation.message

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wardrobe_client.presentation.theme.InterFont
import com.example.wardrobe_client.presentation.theme.ShugaiBluePrimary
import com.example.wardrobe_client.presentation.theme.ShugaiDanger
import com.example.wardrobe_client.presentation.theme.ShugaiTextPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.roundToInt

private const val MESSAGE_DURATION_MS = 3000L

@Composable
fun AppMessageHost(
    messages: Flow<AppMessage>,
    modifier: Modifier = Modifier,
    persistentMessage: AppMessage? = null
) {
    var current by remember { mutableStateOf<AppMessage?>(null) }
    var visible by remember { mutableStateOf(false) }
    var persistentDismissed by remember { mutableStateOf(false) }
    var lastShown by remember { mutableStateOf<AppMessage?>(null) }

    LaunchedEffect(persistentMessage) {
        persistentDismissed = false
    }

    LaunchedEffect(messages) {
        messages.collectLatest { message ->
            if (visible) {
                visible = false
                delay(200)
            }
            current = message
            visible = true
            delay(MESSAGE_DURATION_MS)
            visible = false
        }
    }

    val shown = when {
        visible -> current
        persistentMessage != null && !persistentDismissed -> persistentMessage
        else -> null
    }
    if (shown != null) lastShown = shown

    AnimatedVisibility(
        visible = shown != null,
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
        modifier = modifier.fillMaxWidth()
    ) {
        lastShown?.let { message ->
            AppMessageCard(
                message = message,
                onDismiss = {
                    if (visible) visible = false else persistentDismissed = true
                }
            )
        }
    }
}

@Composable
private fun AppMessageCard(
    message: AppMessage,
    onDismiss: () -> Unit
) {
    var dragOffset by remember { mutableFloatStateOf(0f) }
    val shape = RoundedCornerShape(30.dp)
    val isError = message.type == AppMessageType.Error

    Row(
        modifier = Modifier
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .fillMaxWidth()
            .offset { IntOffset(0, dragOffset.coerceAtMost(0f).roundToInt()) }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragEnd = {
                        if (dragOffset < -40.dp.toPx()) onDismiss()
                        dragOffset = 0f
                    },
                    onDragCancel = { dragOffset = 0f }
                ) { _, dragAmount ->
                    dragOffset += dragAmount
                }
            }
            .shadow(8.dp, shape)
            .clip(shape)
            .background(Color.White)
            .border(1.5.dp, Color(0xFFD9D9D9), shape)
            .clickable { onDismiss() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = if (isError) Icons.Outlined.ErrorOutline else Icons.Outlined.Info,
            contentDescription = null,
            tint = if (isError) ShugaiDanger else ShugaiBluePrimary,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = stringResource(message.textRes),
            fontFamily = InterFont,
            fontSize = 14.sp,
            fontWeight = FontWeight.W500,
            color = ShugaiTextPrimary
        )
    }
}
