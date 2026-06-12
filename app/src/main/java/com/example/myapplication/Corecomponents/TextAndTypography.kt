//package com.example.myapplication.Corecomponents
//
//
//import android.R
//import androidx.compose.foundation.basicMarquee
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Brush
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.graphics.Shadow
//import androidx.compose.ui.modifier.modifierLocalOf
//import androidx.compose.ui.text.SpanStyle
//import androidx.compose.ui.text.TextStyle
//import androidx.compose.ui.text.buildAnnotatedString
//import androidx.compose.ui.text.font.FontStyle
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.style.TextOverflow
//import androidx.compose.ui.text.withStyle
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.compose.ui.unit.sp
//
////@Composable
////fun SimpleText(){
////    Box(
////        modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
////
////    ){
////        Text("Jet Pack Compose", color = Color.Blue, fontSize = 30.sp, fontStyle = FontStyle.Italic
////        , fontWeight = FontWeight.Bold,
////            style = TextStyle(
////                shadow = Shadow(color=Color.Green, blurRadius = 8f)
////            ))
////    }
//
////}
////@Composable
////fun newFunction() {
////    val RainbowColors = listOf(
////        Color.Blue,
////        Color.Green,
////        Color.Black,
////        Color.Yellow,
////        Color.Red
////    )
////    Box(
////        modifier = Modifier.fillMaxSize(),
////        contentAlignment = Alignment.Center
////    ) {
////        Text(
////            text = buildAnnotatedString {
////                append("Do Not allow\n")
////                withStyle(
////                    SpanStyle(
////                        brush = Brush.linearGradient(
////                            colors = RainbowColors
////                        )
////                    )
////                ) {
////                    append("because They are Blinded")
////                }
////                append("\n tell me about to put Sunglasses")
////            }
////        )
////
////    }
////}
//@Composable
//fun ScrollableText() {
//    Box(
//        modifier = Modifier.fillMaxSize(),
//        contentAlignment = Alignment.Center
//    ) {
//        Text(
//            text = "Hi, my name is Harsh Somankar",
//            maxLines = 2,
//            overflow = TextOverflow.Ellipsis,
//            modifier = Modifier.basicMarquee() // scrolling effect
//        )
//    }
//}
//@Composable
//fun moreReview() {
//    Box(
//        modifier = Modifier.fillMaxSize(),
//        contentAlignment = Alignment.Center
//    ) {
//        Text(
//            text = "Hello guys Welcome to my new vlog", color = Color.Red, fontSize = 30.sp, fontWeight = FontWeight.Bold
//
//        )
//    }
//}
//@Preview(showSystemUi = true)
//@Composable
//fun SimpleTextReview() {
//    ScrollableText()
//    moreReview()
//}
