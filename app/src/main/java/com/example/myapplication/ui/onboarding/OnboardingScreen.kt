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
import com.example.myapplication.ui.theme.*
import com.example.myapplication.Corecomponents.PremiumTextField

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
            .background(CoreBlack)
    ) {
        // Holographic ambient glow
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(DeepIndigo.copy(alpha = 0.2f), Color.Transparent),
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
            // Header
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "K A S T A C K",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Light,
                    fontFamily = FontFamily.SansSerif,
                    color = NeonCyan,
                    letterSpacing = 8.sp,
                    modifier = Modifier.padding(top = 16.dp)
                )
                Text(
                    text = "SYSTEM INITIALIZATION",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = FontFamily.Monospace,
                    color = TextSecondary,
                    letterSpacing = 3.sp,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                StepProgressBar(currentStep = currentStep)
            }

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
                            (slideInHorizontally(animationSpec = tween(500)) { width -> width } + fadeIn(tween(500)) with
                                    slideOutHorizontally(animationSpec = tween(500)) { width -> -width } + fadeOut(tween(500)))
                        } else {
                            (slideInHorizontally(animationSpec = tween(500)) { width -> -width } + fadeIn(tween(500)) with
                                    slideOutHorizontally(animationSpec = tween(500)) { width -> width } + fadeOut(tween(500)))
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
                if (currentStep > 0) {
                    IconButton(
                        onClick = { viewModel.previousStep() },
                        modifier = Modifier
                            .size(56.dp)
                            .border(1.dp, SurfaceGlass, RoundedCornerShape(28.dp))
                            .background(SurfaceDark, RoundedCornerShape(28.dp))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = NeonCyan
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(56.dp))
                }

                // Next Button
                Box(
                    modifier = Modifier
                        .height(56.dp)
                        .width(180.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(SurfaceGlass)
                        .border(1.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(28.dp))
                        .clickable { viewModel.nextStep() },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (currentStep == 2) "FINISH" else "NEXT",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = FontFamily.Monospace,
                            color = NeonCyan,
                            letterSpacing = 2.sp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Proceed",
                            tint = NeonCyan,
                            modifier = Modifier.size(18.dp)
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
            val color = if (isCompleted) NeonCyan else SurfaceGlass

            Box(
                modifier = Modifier
                    .weight(weight)
                    .height(2.dp)
                    .background(color)
            )
        }
    }
}

@Composable
fun StepOneValueProps() {
    val props = listOf(
        "Secure, localized data matrix.",
        "End-to-end device processing.",
        "Holographic behavioral synthesis."
    )

    var visiblePropCount by remember { mutableStateOf(1) }

    LaunchedEffect(Unit) {
        while (visiblePropCount < props.size) {
            delay(1200)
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
        props.forEachIndexed { index, prop ->
            val visible = index < visiblePropCount
            AnimatedVisibility(
                visible = visible,
                enter = slideInVertically(animationSpec = tween(800)) { it / 2 } + fadeIn(tween(800)),
                exit = shrinkVertically() + fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .padding(vertical = 12.dp)
                        .fillMaxWidth()
                        .border(1.dp, SurfaceGlass, RoundedCornerShape(8.dp))
                        .background(SurfaceDark, RoundedCornerShape(8.dp))
                        .padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(24.dp)
                                .background(NeonCyan)
                        )
                        Text(
                            text = prop,
                            fontSize = 15.sp,
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Light,
                            color = TextPrimary,
                            lineHeight = 22.sp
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
            .background(SurfaceDark, RoundedCornerShape(16.dp))
            .border(1.dp, SurfaceGlass, RoundedCornerShape(16.dp))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        PremiumTextField(
            value = name,
            onValueChange = { viewModel.updateName(it) },
            placeholder = "Identifier (Name)",
            isError = nameError != null
        )
        nameError?.let { Text(it, color = ErrorRed, fontSize = 12.sp, modifier = Modifier.align(Alignment.Start)) }

        PremiumTextField(
            value = age,
            onValueChange = { viewModel.updateAge(it) },
            placeholder = "Lifecycle Index (Age)",
            isError = ageError != null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        ageError?.let { Text(it, color = ErrorRed, fontSize = 12.sp, modifier = Modifier.align(Alignment.Start)) }

        PremiumTextField(
            value = phone,
            onValueChange = { viewModel.updatePhone(it) },
            placeholder = "Comms Relay (Phone)",
            isError = phoneError != null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
        )
        phoneError?.let { Text(it, color = ErrorRed, fontSize = 12.sp, modifier = Modifier.align(Alignment.Start)) }

        PremiumTextField(
            value = otp,
            onValueChange = { viewModel.updateOtp(it) },
            placeholder = "Security Token (Mock: 1234)",
            isError = otpError != null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
        )
        otpError?.let { Text(it, color = ErrorRed, fontSize = 12.sp, modifier = Modifier.align(Alignment.Start)) }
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
            .background(SurfaceDark, RoundedCornerShape(16.dp))
            .border(1.dp, SurfaceGlass, RoundedCornerShape(16.dp))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "DEFINE PROTOCOLS",
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = NeonCyan,
            letterSpacing = 2.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp),
            contentPadding = PaddingValues(0.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(viewModel.availableTraits) { trait ->
                val isSelected = selectedTraits.contains(trait)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(
                            if (isSelected) NeonCyan.copy(alpha = 0.15f) else SurfaceGlass.copy(alpha = 0.05f),
                            RoundedCornerShape(8.dp)
                        )
                        .border(
                            1.dp,
                            if (isSelected) NeonCyan else SurfaceGlass,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { viewModel.toggleTrait(trait) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = trait,
                        color = if (isSelected) NeonCyan else TextSecondary,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Light
                    )
                }
            }
        }

        traitError?.let {
            Text(
                text = it,
                color = ErrorRed,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}
