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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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
import com.example.myapplication.ui.onboarding.*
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

    // Observe when the user is reaching the top/end of history to load more (pagination)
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

    // Parallax & Fade parameters for Aura
    val auraAlpha = max(0f, 1f - (scrollOffset.value / headerHeightPx))
    val auraTranslationY = -scrollOffset.value * 0.4f
    val auraScale = max(0.6f, 1f - (scrollOffset.value / headerHeightPx) * 0.3f)

    Scaffold(
        containerColor = BackgroundColor,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Assistant",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(PrimaryColor.copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = userProfile?.traits?.joinToString(", ") ?: "Offline",
                                color = PrimaryGlow,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                },
                actions = {
                    SyncStatusIndicator(syncStatus = syncStatus)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BackgroundColor
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Background Aura Circle with Parallax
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
                AuraCircle(
                    isListening = isListening,
                    amplitude = amplitude,
                    modifier = Modifier.size(240.dp)
                )

                // Render State Indicators over Aura
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    when (val state = uiState) {
                        is AssistantState.Validating -> {
                            CircularProgressIndicator(color = PrimaryGlow, modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Validating prompt...", color = TextSecondary, fontSize = 12.sp)
                        }
                        is AssistantState.Processing -> {
                            CircularProgressIndicator(color = SecondaryColor, modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Thinking...", color = TextSecondary, fontSize = 12.sp)
                        }
                        else -> {
                            Text(
                                text = if (isListening) "LISTENING" else "IDLE",
                                color = if (isListening) SecondaryColor else PrimaryGlow,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                letterSpacing = 2.sp
                            )
                        }
                    }
                }
            }

            // Scrollable List Layer (Chat History & Spacer)
            LazyColumn(
                state = scrollState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                // Spacer item to reserve space for the Aura Circle header
                item {
                    Spacer(modifier = Modifier.height(340.dp))
                }

                if (chatMessages.isEmpty()) {
                    item {
                        Text(
                            text = "No conversation history yet.\nTap the microphone or keyboard to chat.",
                            color = TextSecondary.copy(alpha = 0.6f),
                            fontSize = 14.sp,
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
                        ChatBubbleItem(message = message)
                    }
                }
            }

            // Error Toast Banner Overlay
            if (uiState is AssistantState.Error) {
                val err = uiState as AssistantState.Error
                Card(
                    colors = CardDefaults.cardColors(containerColor = ErrorColor.copy(alpha = 0.9f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(16.dp)
                        .fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Error Occurred", fontWeight = FontWeight.Bold, color = Color.White)
                            Text(err.errorMessage, fontSize = 13.sp, color = Color.White.copy(alpha = 0.9f))
                        }
                        Button(
                            onClick = { viewModel.stateMachine.retry(err.text) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Retry", color = ErrorColor, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Typewriter Streaming response visual indicator at bottom
            if (uiState is AssistantState.Responding) {
                val resp = uiState as AssistantState.Responding
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardColor),
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 80.dp)
                        .fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Responding...",
                            color = PrimaryGlow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = resp.response,
                            color = TextPrimary,
                            fontSize = 14.sp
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
                        .size(56.dp)
                        .background(
                            if (isKeyboardVisible) PrimaryColor else CardColor,
                            CircleShape
                        )
                        .border(1.dp, PrimaryColor.copy(alpha = 0.4f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Keyboard,
                        contentDescription = "Text input",
                        tint = if (isKeyboardVisible) Color.White else TextPrimary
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
                        .size(72.dp)
                        .background(
                            if (isListening) {
                                Brush.radialGradient(listOf(SecondaryColor, PrimaryColor))
                            } else {
                                Brush.radialGradient(listOf(PrimaryColor, CardColor))
                            },
                            CircleShape
                        )
                        .border(
                            2.dp,
                            if (isListening) SecondaryColor else PrimaryGlow.copy(alpha = 0.5f),
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Speak",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            // Custom sliding keyboard overlay
            AnimatedVisibility(
                visible = isKeyboardVisible,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardColor),
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            PrimaryColor.copy(alpha = 0.3f),
                            RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .navigationBarsPadding()
                            .imePadding(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { viewModel.updateInputText(it) },
                            placeholder = { Text("Ask assistant...", color = TextSecondary) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { viewModel.sendPrompt() }),
                            colors = customTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = { viewModel.sendPrompt() },
                            modifier = Modifier
                                .size(52.dp)
                                .background(
                                    Brush.horizontalGradient(listOf(PrimaryColor, SecondaryColor)),
                                    CircleShape
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = "Send",
                                tint = Color.White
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
        SyncStatus.Idle -> "Idle"
        SyncStatus.Syncing -> "Syncing..."
        SyncStatus.Success -> "Synced"
        is SyncStatus.Error -> "Sync Error"
    }

    val color = when (syncStatus) {
        SyncStatus.Idle -> TextSecondary
        SyncStatus.Syncing -> PrimaryGlow
        SyncStatus.Success -> Color(0xFF10B981) // Green
        is SyncStatus.Error -> ErrorColor
    }

    Row(
        modifier = Modifier
            .padding(end = 16.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.15f))
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = text,
            color = TextPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ChatBubbleItem(message: ChatMessageEntity) {
    val isUser = message.sender == "user"
    var showMeta by remember { mutableStateOf(false) }

    val alignment = if (isUser) Alignment.End else Alignment.Start
    val bubbleShape = if (isUser) {
        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp)
    } else {
        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 16.dp)
    }

    val bubbleBackground = if (isUser) {
        Brush.horizontalGradient(listOf(PrimaryColor, SecondaryColor))
    } else {
        Brush.linearGradient(listOf(CardColor, CardColor))
    }

    val timestampString = DateFormat.format("hh:mm a", Date(message.timestamp)).toString()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalAlignment = alignment
    ) {
        Box(
            modifier = Modifier
                .clip(bubbleShape)
                .background(bubbleBackground)
                .then(
                    if (!isUser) {
                        Modifier.border(1.dp, PrimaryColor.copy(alpha = 0.3f), bubbleShape)
                    } else Modifier
                )
                .clickable { showMeta = !showMeta }
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = message.message,
                color = Color.White,
                fontSize = 15.sp,
                lineHeight = 22.sp
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(top = 4.dp, start = 4.dp, end = 4.dp)
        ) {
            Text(
                text = timestampString,
                color = TextSecondary.copy(alpha = 0.7f),
                fontSize = 10.sp
            )
            if (showMeta) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Metadata",
                    tint = PrimaryGlow,
                    modifier = Modifier.size(10.dp)
                )
                Text(
                    text = "Words: ${message.meta.wordCount} | Chars: ${message.meta.charCount}",
                    color = PrimaryGlow,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
