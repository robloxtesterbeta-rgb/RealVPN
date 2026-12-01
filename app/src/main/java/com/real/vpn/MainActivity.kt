package com.real.vpn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// Цвета (Тёмно-синий + бирюзовый неон)
val DarkBlueBg = Color(0xFF0F172A)
val NeonCyan = Color(0xFF00E5FF)
val CardBg = Color(0xFF1E293B)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                RealVpnScreen()
            }
        }
    }
}

@Composable
fun RealVpnScreen() {
    // Состояния
    var isConnected by remember { mutableStateOf(false) }
    var selectedCountry by remember { mutableStateOf("Россия") }
    var timeLeft by remember { mutableStateOf(1800) } // 30 минут в секундах
    var showCountryList by remember { mutableStateOf(false) }

    // Список стран
    val countries = listOf("Россия", "США", "Германия", "Япония", "Казахстан", "Франция", "Великобритания")

    // Таймер
    LaunchedEffect(isConnected) {
        if (isConnected) {
            while (timeLeft > 0) {
                delay(1000L)
                timeLeft--
            }
            isConnected = false // Отключаем по истечении
            timeLeft = 1800
        }
    }

    // Форматирование таймера в ММ:СС
    val minutes = timeLeft / 60
    val seconds = timeLeft % 60
    val timeString = String.format("%02d:%02d", minutes, seconds)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DarkBlueBg, Color(0xFF020617)))),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = "Real? VPN",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(30.dp))

            // Выбор страны
            Box {
                Row(
                    modifier = Modifier
                        .background(CardBg, RoundedCornerShape(12.dp))
                        .clickable { showCountryList = true }
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Локация: $selectedCountry", color = Color.White, fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(imageVector = Icons.Default.KeyboardArrowDown, contentDescription = null, tint = NeonCyan)
                }
                
                DropdownMenu(
                    expanded = showCountryList,
                    onDismissRequest = { showCountryList = false },
                    modifier = Modifier.background(CardBg)
                ) {
                    countries.forEach { country ->
                        DropdownMenuItem(
                            text = { Text(country, color = Color.White) },
                            onClick = {
                                selectedCountry = country
                                showCountryList = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Время
            Text(
                text = timeString,
                color = if (isConnected) NeonCyan else Color.Gray,
                fontSize = 48.sp,
                fontWeight = FontWeight.Light
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Главная кнопка
            Box(
                modifier = Modifier
                    .size(180.dp)
                    .background(
                        color = if (isConnected) NeonCyan.copy(alpha = 0.2f) else Color.Transparent,
                        shape = RoundedCornerShape(100.dp)
                    )
                    .padding(10.dp)
                    .background(
                        color = if (isConnected) NeonCyan else CardBg,
                        shape = RoundedCornerShape(100.dp)
                    )
                    .clickable {
                        isConnected = !isConnected
                        if (isConnected) timeLeft = 1800
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isConnected) "ОТКЛЮЧИТЬ" else "ВКЛЮЧИТЬ",
                    color = if (isConnected) DarkBlueBg else Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = if (isConnected) "Подключено: $selectedCountry" else "Нажмите для подключения",
                color = Color.Gray,
                fontSize = 14.sp
            )
        }
    }
}
