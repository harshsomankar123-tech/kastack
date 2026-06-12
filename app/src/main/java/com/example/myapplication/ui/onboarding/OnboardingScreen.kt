package com.example.myapplication.ui.onboarding

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// Beautiful color palette
val BackgroundColor = Color(0xFF0B0813)
val CardColor = Color(0xFF161224)
val PrimaryColor = Color(0xFF8B5CF6) // Royal Violet
val PrimaryGlow = Color(0xFFC084FC) // Bright Lavender
val SecondaryColor = Color(0xFFEC4899) // Hot Pink
val TextPrimary = Color(0xFFF3F4F6)
val TextSecondary = Color(0xFF9CA3AF)
val ErrorColor = Color(0xFFEF4444)

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    onComplete: () -> Unit
) {
    val currentStep by viewModel.currentStep.collectAsState()
    val onboardingComplete by viewModel.onboardingComplete.collectAsState()

    LaunchedEffect(onboardingComplete) {
        if (onboardingComplete) {
            onComplete()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
    ) {
        // Aesthetic ambient glow in background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(PrimaryColor.copy(alpha = 0.15f), Color.Transparent),
                        radius = 1200f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header & Step Indicator
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "K A S T A C K",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    color = PrimaryGlow,
                    letterSpacing = 6.sp,
                    modifier = Modifier.padding(top = 16.dp)
                )
                Text(
                    text = "PERSONAL ASSISTANT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary,
                    letterSpacing = 2.sp,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                StepProgressBar(currentStep = currentStep)
            }

            // Central Content Area with Slide transition
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        if (targetState > initialState) {
                            (slideInHorizontally { width -> width } + fadeIn() with
                                    slideOutHorizontally { width -> -width } + fadeOut())
                        } else {
                            (slideInHorizontally { width -> -width } + fadeIn() with
                                    slideOutHorizontally { width -> width } + fadeOut())
                        }
                    },
                    label = "OnboardingStepTransition"
                ) { step ->
                    when (step) {
                        0 -> StepOneValueProps()
                        1 -> StepTwoForm(viewModel)
                        2 -> StepThreeTraits(viewModel)
                    }
                }
            }

            // Bottom Navigation Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Back Button
                if (currentStep > 0) {
                    IconButton(
                        onClick = { viewModel.previousStep() },
                        modifier = Modifier
                            .size(56.dp)
                            .border(1.dp, TextSecondary.copy(alpha = 0.3f), RoundedCornerShape(28.dp))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(56.dp))
                }

                // Next / Finish Button
                Button(
                    onClick = { viewModel.nextStep() },
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent
                    ),
                    contentPadding = PaddingValues(),
                    modifier = Modifier
                        .height(56.dp)
                        .width(180.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(PrimaryColor, SecondaryColor)
                            )
                        )
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (currentStep == 2) "FINISH" else "NEXT",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Proceed",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StepProgressBar(currentStep: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        repeat(3) { index ->
            val isCompleted = index <= currentStep
            val weight = if (index == currentStep) 2f else 1f
            val color = if (isCompleted) PrimaryGlow else TextSecondary.copy(alpha = 0.3f)

            Box(
                modifier = Modifier
                    .weight(weight)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
            )
        }
    }
}

@Composable
fun StepOneValueProps() {
    val props = listOf(
        "Your secure, local-first personal AI companion.",
        "Your files, chat history, and settings never leave your device.",
        "Custom personality traits to tailor your interactions."
    )

    var visiblePropCount by remember { mutableStateOf(1) }

    LaunchedEffect(Unit) {
        while (visiblePropCount < props.size) {
            delay(1500)
            visiblePropCount++
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Welcome to KaStack",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        props.forEachIndexed { index, prop ->
            val visible = index < visiblePropCount
            val scale by animateFloatAsState(
                targetValue = if (visible) 1f else 0.8f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
                label = "PropScale"
            )

            AnimatedVisibility(
                visible = visible,
                enter = slideInVertically { it / 2 } + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .padding(vertical = 12.dp)
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            Brush.linearGradient(listOf(PrimaryColor.copy(alpha = 0.3f), SecondaryColor.copy(alpha = 0.1f))),
                            RoundedCornerShape(16.dp)
                        )
                        .background(CardColor.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                        .padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Decorative glowing bullet point
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(PrimaryGlow, SecondaryColor)
                                    )
                                )
                        )
                        Text(
                            text = prop,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Normal,
                            color = TextPrimary,
                            lineHeight = 24.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StepTwoForm(viewModel: OnboardingViewModel) {
    val name by viewModel.name.collectAsState()
    val age by viewModel.age.collectAsState()
    val phone by viewModel.phone.collectAsState()
    val otp by viewModel.otp.collectAsState()

    val nameError by viewModel.nameError.collectAsState()
    val ageError by viewModel.ageError.collectAsState()
    val phoneError by viewModel.phoneError.collectAsState()
    val otpError by viewModel.otpError.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .background(CardColor.copy(alpha = 0.8f), RoundedCornerShape(24.dp))
            .border(1.dp, PrimaryColor.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Tell us about yourself",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Name
        OutlinedTextField(
            value = name,
            onValueChange = { viewModel.updateName(it) },
            label = { Text("Name", color = TextSecondary) },
            isError = nameError != null,
            singleLine = true,
            colors = customTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        nameError?.let {
            Text(it, color = ErrorColor, fontSize = 12.sp, modifier = Modifier.align(Alignment.Start))
        }

        // Age
        OutlinedTextField(
            value = age,
            onValueChange = { viewModel.updateAge(it) },
            label = { Text("Age", color = TextSecondary) },
            isError = ageError != null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            colors = customTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        ageError?.let {
            Text(it, color = ErrorColor, fontSize = 12.sp, modifier = Modifier.align(Alignment.Start))
        }

        // Phone
        OutlinedTextField(
            value = phone,
            onValueChange = { viewModel.updatePhone(it) },
            label = { Text("Phone Number", color = TextSecondary) },
            isError = phoneError != null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            colors = customTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        phoneError?.let {
            Text(it, color = ErrorColor, fontSize = 12.sp, modifier = Modifier.align(Alignment.Start))
        }

        // OTP (Mocked, hardcoded 1234)
        OutlinedTextField(
            value = otp,
            onValueChange = { viewModel.updateOtp(it) },
            label = { Text("Enter OTP (Mock: 1234)", color = TextSecondary) },
            isError = otpError != null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true,
            colors = customTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        otpError?.let {
            Text(it, color = ErrorColor, fontSize = 12.sp, modifier = Modifier.align(Alignment.Start))
        }
    }
}

@Composable
fun StepThreeTraits(viewModel: OnboardingViewModel) {
    val selectedTraits by viewModel.selectedTraits.collectAsState()
    val traitError by viewModel.traitError.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .background(CardColor.copy(alpha = 0.8f), RoundedCornerShape(24.dp))
            .border(1.dp, PrimaryColor.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Configure AI Persona",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Select exactly 3 traits to match your assistant with your communication preference.",
            fontSize = 13.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 12.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp),
            contentPadding = PaddingValues(8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(viewModel.availableTraits) { trait ->
                val isSelected = selectedTraits.contains(trait)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (isSelected) {
                                Brush.linearGradient(listOf(PrimaryColor, SecondaryColor))
                            } else {
                                Brush.linearGradient(listOf(CardColor, CardColor))
                            }
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) Color.Transparent else TextSecondary.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { viewModel.toggleTrait(trait) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = trait,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        traitError?.let {
            Text(
                text = it,
                color = ErrorColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}

@Composable
fun customTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedBorderColor = PrimaryGlow,
    unfocusedBorderColor = TextSecondary.copy(alpha = 0.5f),
    cursorColor = PrimaryGlow,
    errorBorderColor = ErrorColor,
    focusedLabelColor = PrimaryGlow,
    unfocusedLabelColor = TextSecondary
)
