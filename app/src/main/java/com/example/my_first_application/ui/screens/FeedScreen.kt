package com.example.my_first_application.ui.screens

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay

private data object FeedMainKey
private data object FeedDetailsKey
private data object FeedCommentsKey

@Composable
fun FeedScreen(modifier: Modifier = Modifier) {
    val backStack = remember { mutableStateListOf<Any>(FeedMainKey) }

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = {
            if (backStack.size > 1) backStack.removeLastOrNull()
        },
        transitionSpec = {
            slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(600)
            ) + fadeIn(animationSpec = tween(600)) togetherWith
                    slideOutHorizontally(
                        targetOffsetX = { -it },
                        animationSpec = tween(600)
                    ) + fadeOut()
        },
        popTransitionSpec = {
            slideInHorizontally(
                initialOffsetX = { -it },
                animationSpec = tween(600)
            ) + fadeIn(animationSpec = tween(600)) togetherWith
                    slideOutHorizontally(
                        targetOffsetX = { it },
                        animationSpec = tween(600)
                    ) + fadeOut()
        },
        entryProvider = entryProvider {
            entry<FeedMainKey> {
                FeedMainContent(
                    onOpenDetails = { backStack.add(FeedDetailsKey) }
                )
            }
            entry<FeedDetailsKey> {
                FeedDetailsContent(
                    onOpenComments = { backStack.add(FeedCommentsKey) },
                    onBack = { backStack.removeLastOrNull() }
                )
            }
            entry<FeedCommentsKey> {
                FeedCommentsContent(
                    onBackToDetails = { backStack.removeLastOrNull() },
                    onBackToMain = {
                        backStack.clear()
                        backStack.add(FeedMainKey)
                    }
                )
            }
        }
    )
}

@Composable
fun FeedMainContent(onOpenDetails: () -> Unit) {
    var textContent by remember { mutableStateOf("Стрічка новин") }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFB9E6F6))
            .padding(top = 30.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = textContent,
            textAlign = TextAlign.Center,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            fontStyle = FontStyle.Italic,
            color = Color(0xFF0B4052),
            fontFamily = FontFamily.Serif
        )
        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = { textContent = "Стрічку успішно оновлено" },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF0B4052),
                contentColor = Color.White
            )
        ) {
            Text(text = "Оновити стрічку")
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onOpenDetails,
            modifier = Modifier.padding(bottom = 25.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1565C0),
                contentColor = Color.White
            )
        ) {
            Text(text = "Детальніше про новину →")
        }
    }
}

@Composable
fun FeedDetailsContent(
    onOpenComments: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE1F5FE))
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Деталі новини",
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            fontStyle = FontStyle.Italic,
            color = Color(0xFF0B4052),
            fontFamily = FontFamily.Serif
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Текст новин.",
            textAlign = TextAlign.Center,
            fontSize = 18.sp,
            color = Color(0xFF0B4052)
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onOpenComments,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1565C0),
                contentColor = Color.White
            )
        ) {
            Text(text = "До коментарів →")
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onBack,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF0B4052),
                contentColor = Color.White
            )
        ) {
            Text(text = "← Назад до стрічки")
        }
    }
}

@Composable
fun FeedCommentsContent(
    onBackToDetails: () -> Unit,
    onBackToMain: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFB3E5FC))
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Коментарі",
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            fontStyle = FontStyle.Italic,
            color = Color(0xFF0B4052),
            fontFamily = FontFamily.Serif
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "• Світлана: Дуже корисна новина!\n• Андрій: Дякую за оновлення.",
            textAlign = TextAlign.Start,
            fontSize = 18.sp,
            color = Color(0xFF0B4052)
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onBackToDetails,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF0B4052),
                contentColor = Color.White
            )
        ) {
            Text(text = "← Назад до деталей")
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onBackToMain,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1565C0),
                contentColor = Color.White
            )
        ) {
            Text(text = "На головну стрічку")
        }
    }
}