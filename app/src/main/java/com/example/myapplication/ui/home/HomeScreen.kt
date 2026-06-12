package com.example.myapplication.ui.home

import android.text.format.DateFormat
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.example.myapplication.data.ChatMessageEntity
import com.example.myapplication.data.SyncStatus
import com.example.myapplication.state.AssistantState
import com.example.myapplication.ui.theme.*
import java.util.Date
import kotlin.math.max

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: HomeViewModel) {
    val context = LocalContext.current
    val hasMicPermission = ContextCompat.checkSelfPermission(
        context,
        android.Manifest.permission.RECORD_AUDIO
    ) == android.content.pm.PackageManager.PERMISSION_GRANTED

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        viewModel.toggleListening(isGranted)
    }

    val uiState by viewModel.uiState.collectAsState()
    val isListening by viewModel.isListening.collectAsState()
    val isKeyboardVisible by viewModel.isKeyboardVisible.collectAsState()
    val inputText by viewModel.inputText.collectAsState()
    
    val amplitude by viewModel.audioProvider.amplitude.collectAsState()
    val chatMessages by viewModel.chatMessages.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val syncStatus by viewModel.syncStatus.collectAsState()

    val scrollState = rememberLazyListState()
    val density = LocalDensity.current

    val isAtBottom by remember {
        derivedStateOf {
            val layoutInfo = scrollState.layoutInfo
            val visibleInfo = layoutInfo.visibleItemsInfo
            if (layoutInfo.totalItemsCount == 0) {
                false
            } else {
                val lastVisible = visibleInfo.lastOrNull()
                lastVisible != null && lastVisible.index >= layoutInfo.totalItemsCount - 2
            }
        }
    }

    LaunchedEffect(isAtBottom) {
        if (isAtBottom) {
            viewModel.loadMoreMessages()
        }
    }

    val headerHeightPx = with(density) { 360.dp.toPx() }
    val scrollOffset = remember {
        derivedStateOf {
            if (scrollState.firstVisibleItemIndex == 0) {
                scrollState.firstVisibleItemScrollOffset.toFloat()
            } else {
                headerHeightPx
            }
        }
    }

    val auraAlpha = max(0f, 1f - (scrollOffset.value / headerHeightPx))
    val auraTranslationY = -scrollOffset.value * 0.4f
    val auraScale = max(0.6f, 1f - (scrollOffset.value / headerHeightPx) * 0.3f)

    Scaffold(
        containerColor = CoreBlack,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "SYS.CORE",
                            color = NeonCyan,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Light,
                            fontSize = 14.sp,
                            letterSpacing = 2.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(SurfaceGlass)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = userProfile?.traits?.joinToString(" | ")?.uppercase() ?: "OFFLINE",
                                color = TextSecondary,
                                fontSize = 8.sp,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                },
                actions = {
                    SyncStatusIndicator(syncStatus = syncStatus)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CoreBlack.copy(alpha = 0.8f)
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Aura background layer
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(360.dp)
                    .graphicsLayer {
                        alpha = auraAlpha
                        translationY = auraTranslationY
                        scaleX = auraScale
                        scaleY = auraScale
                    },
                contentAlignment = Alignment.Center
            ) {
                // The new blurred 3D-like Aura
                Box(
                    modifier = Modifier
                        .size(240.dp)
                        .blur(32.dp)
                ) {
                    AuraCircle(
                        isListening = isListening,
                        amplitude = amplitude,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Render State Indicators over Aura
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    when (val state = uiState) {
                        is AssistantState.Validating -> {
                            CircularProgressIndicator(color = NeonCyan, strokeWidth = 2.dp, modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("VALIDATING", fontFamily = FontFamily.Monospace, color = NeonCyan, fontSize = 10.sp, letterSpacing = 2.sp)
                        }
                        is AssistantState.Processing -> {
                            CircularProgressIndicator(color = DeepIndigo, strokeWidth = 2.dp, modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("PROCESSING", fontFamily = FontFamily.Monospace, color = DeepIndigo, fontSize = 10.sp, letterSpacing = 2.sp)
                        }
                        else -> {
                            Text(
                                text = if (isListening) "AWAITING INPUT" else "STANDBY",
                                color = if (isListening) NeonCyan else TextSecondary,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                letterSpacing = 4.sp
                            )
                        }
                    }
                }
            }

            LazyColumn(
                state = scrollState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 120.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(340.dp))
                }

                if (chatMessages.isEmpty()) {
                    item {
                        Text(
                            text = "NO EVENT LOGS DETECTED",
                            fontFamily = FontFamily.Monospace,
                            color = SurfaceGlass,
                            fontSize = 12.sp,
                            letterSpacing = 2.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp)
                        )
                    }
                } else {
                    itemsIndexed(
                        items = chatMessages,
                        key = { _, msg -> msg.id }
                    ) { _, message ->
                        LogBubbleItem(message = message)
                    }
                }
            }

            // Error Overlay
            if (uiState is AssistantState.Error) {
                val err = uiState as AssistantState.Error
                Card(
                    colors = CardDefaults.cardColors(containerColor = ErrorRed.copy(alpha = 0.1f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(16.dp)
                        .fillMaxWidth()
                        .border(1.dp, ErrorRed.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("SYSTEM ERROR", fontFamily = FontFamily.Monospace, color = ErrorRed, fontSize = 12.sp, letterSpacing = 2.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(err.errorMessage, fontSize = 13.sp, color = TextPrimary)
                        }
                        Text(
                            text = "RETRY",
                            color = NeonCyan,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            letterSpacing = 1.sp,
                            modifier = Modifier
                                .clickable { viewModel.stateMachine.retry(err.text) }
                                .padding(8.dp)
                        )
                    }
                }
            }

            // Streaming Typewriter log
            if (uiState is AssistantState.Responding) {
                val resp = uiState as AssistantState.Responding
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 90.dp)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, SurfaceDark, CoreBlack)
                            )
                        )
                        .padding(24.dp)
                ) {
                    Column {
                        Text(
                            text = "SYSTEM.STREAM",
                            color = DeepIndigo,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            letterSpacing = 2.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = resp.response,
                            color = TextPrimary,
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 15.sp,
                            lineHeight = 22.sp
                        )
                    }
                }
            }

            // Action Dashboard buttons overlay at bottom
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Keyboard Input Toggle Button
                IconButton(
                    onClick = { viewModel.toggleKeyboardInput(!isKeyboardVisible) },
                    modifier = Modifier
                        .size(48.dp)
                        .background(SurfaceDark, CircleShape)
                        .border(1.dp, if (isKeyboardVisible) NeonCyan else SurfaceGlass, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Keyboard,
                        contentDescription = "Text input",
                        tint = if (isKeyboardVisible) NeonCyan else TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Mic Pulse Trigger Button
                IconButton(
                    onClick = {
                        if (isListening) {
                            viewModel.toggleListening(false)
                        } else {
                            if (hasMicPermission) {
                                viewModel.toggleListening(true)
                            } else {
                                permissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    },
                    modifier = Modifier
                        .size(64.dp)
                        .background(
                            if (isListening) DeepIndigo.copy(alpha = 0.3f) else SurfaceDark,
                            CircleShape
                        )
                        .border(
                            1.dp,
                            if (isListening) NeonCyan else SurfaceGlass,
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Speak",
                        tint = if (isListening) NeonCyan else TextPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Custom sliding keyboard overlay (Glass pill style)
            AnimatedVisibility(
                visible = isKeyboardVisible,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .navigationBarsPadding()
                        .imePadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(32.dp))
                            .background(SurfaceDark.copy(alpha = 0.9f))
                            .border(1.dp, SurfaceGlass, RoundedCornerShape(32.dp))
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BasicTextField(
                            value = inputText,
                            onValueChange = { viewModel.updateInputText(it) },
                            textStyle = TextStyle(
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontFamily = FontFamily.SansSerif
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { viewModel.sendPrompt() }),
                            cursorBrush = SolidColor(NeonCyan),
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 12.dp),
                            decorationBox = { innerTextField ->
                                Box(contentAlignment = Alignment.CenterStart) {
                                    if (inputText.isEmpty()) {
                                        Text("Enter prompt...", color = TextSecondary, fontSize = 15.sp)
                                    }
                                    innerTextField()
                                }
                            }
                        )

                        IconButton(
                            onClick = { viewModel.sendPrompt() },
                            modifier = Modifier
                                .size(40.dp)
                                .background(NeonCyan.copy(alpha = 0.1f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = "Send",
                                tint = NeonCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SyncStatusIndicator(syncStatus: SyncStatus) {
    val text = when (syncStatus) {
        SyncStatus.Idle -> "NET_IDLE"
        SyncStatus.Syncing -> "NET_SYNC"
        SyncStatus.Success -> "NET_OK"
        is SyncStatus.Error -> "NET_ERR"
    }

    val color = when (syncStatus) {
        SyncStatus.Idle -> TextSecondary
        SyncStatus.Syncing -> SoftNeonBlue
        SyncStatus.Success -> SuccessGreen
        is SyncStatus.Error -> ErrorRed
    }

    Row(
        modifier = Modifier
            .padding(end = 16.dp)
            .background(Color.Transparent)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(4.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = text,
            color = color,
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp,
            letterSpacing = 1.sp
        )
    }
}

@Composable
fun LogBubbleItem(message: ChatMessageEntity) {
    val isUser = message.sender == "user"
    var showMeta by remember { mutableStateOf(false) }

    val timestampString = DateFormat.format("HH:mm:ss", Date(message.timestamp)).toString()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        if (!isUser) {
            // System Log line
            Row(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .heightIn(min = 20.dp)
                        .background(NeonCyan)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = message.message,
                        color = TextPrimary,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Light,
                        modifier = Modifier.clickable { showMeta = !showMeta }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = timestampString,
                            color = TextSecondary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp
                        )
                        if (showMeta) {
                            Text(
                                text = "W:${message.meta.wordCount} C:${message.meta.charCount}",
                                color = NeonCyan,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp
                            )
                        }
                    }
                }
            }
        } else {
            // User log line
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = message.message,
                    color = TextPrimary.copy(alpha = 0.9f),
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.End
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "USR • $timestampString",
                    color = TextSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp
                )
            }
        }
    }
}
