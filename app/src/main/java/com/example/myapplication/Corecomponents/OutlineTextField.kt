package com.example.myapplication.Corecomponents

import android.R.attr.text
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun SimpleOutlinedTextField() {
    val rainbowColors =listOf(
        Color.Red,
        Color.Yellow,
        Color.Green,Color.Cyan,
        Color.DarkGray
    )
    val brush = remember {
        Brush.linearGradient(
            colors = rainbowColors
        )

    }
    Box(modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center)
    {





//        OutlinedTextField(
//            value = text,
//            onValueChange = {
//                text = it
//            }, label = {
//                Text("Enter your name ")
//            }
//        )
    }
    }

@Preview(showSystemUi = true)
@Composable
fun SimpleTextReview() {
    SimpleOutlinedTextField()
}