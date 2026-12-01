package com.real.vpn

import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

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
    val context = LocalContext.current
    var isConnected by remember { mutableStateOf(false) }
    var selectedCountry by remember { mutableStateOf("🇷🇺 Москва (RU-1)") }
    var timeLeft by remember { mutableStateOf(1800) }
    var showCountryList by remember { mutableStateOf(false) }
    
    // Фейковые пинг и скорость
    var ping by remember { mutableStateOf("0 ms") }
    var speed by remember { mutableStateOf("0.0 Mbps") }

    // Огромный список стран и серверов
    val countries = listOf(
        "🇷🇺 Москва (RU-1)", "🇷🇺 Санкт-Петербург (RU-2)", 
        "🇺🇸 Нью-Йорк (US-1)", "🇺🇸 Лос-Анджелес (US-2)", 
        "🇩🇪 Франкфурт (DE-1)", "🇯🇵 Токио (JP-1)", 
        "🇰🇿 Алматы (KZ-1)", "🇫🇷 Париж (FR-1)", 
        "🇬🇧 Лондон (UK-1)", "🇳🇱 Амстердам (NL-1)", 
        "🇸🇬 Сингапур (SG-1)", "🇹🇷 Стамбул (TR-1)", 
        "🇦🇪 Дубай (AE-1)", "🇰🇷 Сеул (KR-1)", 
        "🇨🇦 Торонто (CA-1)", "🇦🇺 Сидней (AU-1)", 
        "🇧🇷 Сан-Паулу (BR-1)", "🇮🇳 Мумбаи (IN-1)", 
        "🇭🇰 Гонконг (HK-1)", "🇨🇭 Цюрих (CH-1)"
    )

    fun startVpnService() {
        val intent = Intent(context, FakeVpnService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
        isConnected = true
        timeLeft = 1800
    }

    val vpnPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            startVpnService()
        } else {
            isConnected = false
        }
    }

    // Логика таймера и фейкового пинга
    LaunchedEffect(isConnected) {
        if (isConnected) {
            while (timeLeft > 0) {
                delay(1000L)
                timeLeft--
                
                // Рандомим пинг и скорость каждые 3 секунды
                if (timeLeft % 3 == 0) {
                    ping = "${Random.nextInt(15, 45)} ms"
                    val randomSpeed = String.format("%.1f", Random.nextDouble(45.0, 150.0))
                    speed = "$randomSpeed Mbps"
                }
            }
            isConnected = false
            timeLeft = 1800
            ping = "0 ms"
            speed = "0.0 Mbps"
            context.stopService(Intent(context, FakeVpnService::class.java))
        }
    }

    val minutes = timeLeft / 60
    val seconds = timeLeft % 60
    val timeString = String.format("%02d:%02d", minutes, seconds)
        Box(
        modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(DarkBlueBg, Color(0xFF020617)))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
            
            Text(text = "Real? VPN", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(30.dp))

            // Выпадающий список
            Box {
                Row(
                    modifier = Modifier.background(CardBg, RoundedCornerShape(12.dp))
                        .clickable { showCountryList = true }
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = selectedCountry, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(imageVector = Icons.Default.KeyboardArrowDown, contentDescription = null, tint = NeonCyan)
                }
                DropdownMenu(
                    expanded = showCountryList,
                    onDismissRequest = { showCountryList = false },
                    modifier = Modifier.background(CardBg).heightIn(max = 300.dp) // Ограничиваем высоту, чтобы был скролл
                ) {
                    countries.forEach { country ->
                        DropdownMenuItem(
                            text = { Text(country, color = Color.White) },
                            onClick = { selectedCountry = country; showCountryList = false }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Таймер
            Text(
                text = timeString,
                color = if (isConnected) NeonCyan else Color.Gray,
                fontSize = 56.sp,
                fontWeight = FontWeight.Light
            )
            
            // Пинг и Скорость (появляются только при подключении)
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.height(30.dp)
            ) {
                if (isConnected) {
                    Text(text = "Ping: $ping", color = Color.LightGray, fontSize = 14.sp)
                    Text(text = "Speed: $speed", color = Color.LightGray, fontSize = 14.sp)
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Главная кнопка
            Box(
                modifier = Modifier.size(180.dp)
                    .background(color = if (isConnected) NeonCyan.copy(alpha = 0.2f) else Color.Transparent, shape = RoundedCornerShape(100.dp))
                    .padding(10.dp)
                    .background(color = if (isConnected) NeonCyan else CardBg, shape = RoundedCornerShape(100.dp))
                    .clickable {
                        if (!isConnected) {
                            val intent = VpnService.prepare(context)
                            if (intent != null) {
                                vpnPermissionLauncher.launch(intent)
                            } else {
                                startVpnService()
                            }
                        } else {
                            context.stopService(Intent(context, FakeVpnService::class.java))
                            isConnected = false
                            timeLeft = 1800
                            ping = "0 ms"
                            speed = "0.0 Mbps"
                        }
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
                text = if (isConnected) "Подключено" else "Готово к подключению",
                color = Color.Gray,
                fontSize = 14.sp
            )
        }
    }
}
