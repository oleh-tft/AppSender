package ua.tft.appsender

import android.content.ComponentName
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val ACTION_SIGNAL = "ua.tft.ACTION_RADIO_SIGNAL"
private const val RECEIVER_PACKAGE = "ua.tft.appreceiver"
private const val RECEIVER_CLASS = "ua.tft.appreceiver.SignalReceiver"

private const val EXTRA_SIGNAL_ID = "EXTRA_SIGNAL_ID"
private const val EXTRA_PAYLOAD = "EXTRA_PAYLOAD"
private const val VALID_ID = "TFT-404"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                AppSenderScreen()
            }
        }
    }
}

@Composable
fun AppSenderScreen() {
    val context = LocalContext.current

    var signalId by remember { mutableStateOf(VALID_ID) }
    var payload by remember { mutableStateOf("Перевірка зв'язку. Прийом!") }
    var sentCounter by remember { mutableIntStateOf(0) }

    val bg = Color(0xFF0B0E14)
    val cardBg = Color(0xFF131822)
    val inputBg = Color(0xFF0E121B)
    val border = Color(0xFF242D3F)
    val amber = Color(0xFFF59E0B)
    val textPrimary = Color(0xFFF3F4F6)
    val textMuted = Color(0xFF8B95A8)

    fun transmit(id: String, text: String) {
        val intent = Intent(ACTION_SIGNAL).apply {
            component = ComponentName(RECEIVER_PACKAGE, RECEIVER_CLASS)
            putExtra(EXTRA_SIGNAL_ID, id)
            putExtra(EXTRA_PAYLOAD, text)
            addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES)
        }
        context.sendBroadcast(intent)
        sentCounter++
        Toast.makeText(context, "Передано пакет [$id]", Toast.LENGTH_SHORT).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Верхній бейдж передавача
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(amber)
                )
                Text(
                    text = "UA.TFT // TRANSMITTER",
                    fontFamily = FontFamily.Monospace,
                    color = amber,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = cardBg,
                border = BorderStroke(1.dp, border)
            ) {
                Text(
                    text = "TX: $sentCounter",
                    fontFamily = FontFamily.Monospace,
                    color = textMuted,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        // Головна панель керування сигналом
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = cardBg,
            border = BorderStroke(1.dp, border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "AppSender",
                    color = textPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = "Обери ID частоти або введи свій. Отримувач реагує лише на $VALID_ID.",
                    color = textMuted,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )

                // Швидкі пресети ID
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(VALID_ID, "TFT-999", "ERR-001").forEach { preset ->
                        val active = signalId == preset
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) amber else inputBg)
                                .clickable { signalId = preset }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = preset,
                                fontFamily = FontFamily.Monospace,
                                color = if (active) bg else textMuted,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = signalId,
                    onValueChange = { signalId = it },
                    label = { Text("ID сигналу") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = amber,
                        unfocusedBorderColor = border,
                        focusedLabelColor = amber,
                        unfocusedLabelColor = textMuted,
                        focusedContainerColor = inputBg,
                        unfocusedContainerColor = inputBg
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = payload,
                    onValueChange = { payload = it },
                    label = { Text("Повідомлення") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = amber,
                        unfocusedBorderColor = border,
                        focusedLabelColor = amber,
                        unfocusedLabelColor = textMuted,
                        focusedContainerColor = inputBg,
                        unfocusedContainerColor = inputBg
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = { transmit(signalId.trim(), payload.trim()) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = amber,
                        contentColor = bg
                    )
                ) {
                    Text(
                        text = "ВІДПРАВИТИ В СИСТЕМУ",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        // Нижній підпис
        Text(
            text = "Target: $RECEIVER_PACKAGE",
            fontFamily = FontFamily.Monospace,
            color = textMuted.copy(alpha = 0.7f),
            fontSize = 11.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}