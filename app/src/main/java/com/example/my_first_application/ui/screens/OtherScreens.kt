package com.example.my_first_application.ui.screens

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

class SavedViewModel : ViewModel() {
    var textContent by mutableStateOf("Збережені дописи")
        private set

    fun updateText() {
        textContent = "Допис видалено"
    }
}

@Composable
fun SavedScreen(modifier: Modifier = Modifier, viewModel: SavedViewModel = viewModel()) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFB9E6F6))
            .padding(bottom = 30.dp, end = 25.dp),
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.End
    ) {
        Text(
            text = viewModel.textContent,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            fontStyle = FontStyle.Italic,
            color = Color(0xFF0B4052),
            fontFamily = FontFamily.Serif
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = { viewModel.updateText() },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF0B4052),
                contentColor = Color.White
            )
        ) {
            Text(text = "Видалити")
        }
    }
}

@Composable
fun ProfileScreen(modifier: Modifier = Modifier) {
    var textContent by rememberSaveable { mutableStateOf("Особистий профіль") }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFB9E6F6)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = textContent,
            textAlign = TextAlign.Center,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            fontStyle = FontStyle.Italic,
            color = Color(0xFF0B4052),
            fontFamily = FontFamily.Serif
        )
        Spacer(modifier = Modifier.height(50.dp))
        Button(
            onClick = { textContent = "Профіль успішно оновлено" },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF0B4052),
                contentColor = Color.White
            )
        ) {
            Text(text = "Редагувати профіль")
        }
    }
}

@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    var textContent by remember { mutableStateOf("Налаштування") }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFB9E6F6))
            .padding(bottom = 30.dp),
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = textContent,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            fontStyle = FontStyle.Italic,
            color = Color(0xFF0B4052),
            fontFamily = FontFamily.Serif
        )
        Spacer(modifier = Modifier.height(28.dp))
        Button(
            onClick = { textContent = "Успішний вихід з акаунту!" },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF0B4052),
                contentColor = Color.White
            )
        ) {
            Text(text = "Вийти з акаунту")
        }
    }
}