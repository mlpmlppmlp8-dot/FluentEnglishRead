package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.PronunciationPlayer
import com.example.data.remote.TranslationResult
import com.example.data.repository.LexiRepository
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.EditorialSerifFamily
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.IceWhite
import com.example.ui.theme.LexiPulseTheme
import com.example.ui.theme.MidnightObsidian
import com.example.ui.theme.MonoFamily
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.SoftSteel
import com.example.ui.theme.SolarAmber
import kotlinx.coroutines.launch

/**
 * System-wide Android PROCESS_TEXT translucent overlay activity.
 * Lets users highlight English text in Chrome, News, Notes, or any app and tap
 * "LexiPulse 查词翻译" to get instant Youdao + FreeDict + DeepSeek lookup without leaving their app.
 */
class ProcessTextActivity : ComponentActivity() {

    private lateinit var player: PronunciationPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        player = PronunciationPlayer(this)

        val selectedText = intent?.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString()?.trim().orEmpty()
        if (selectedText.isBlank()) {
            finish()
            return
        }

        val repository = LexiRepository.getInstance(this)

        setContent {
            LexiPulseTheme {
                ProcessTextPopupOverlay(
                    query = selectedText,
                    repository = repository,
                    onSpeak = { text, uk -> player.speakWordYoudao(text, uk) },
                    onOpenInReader = {
                        val mainIntent = Intent(this, MainActivity::class.java).apply {
                            action = Intent.ACTION_SEND
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, selectedText)
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        }
                        startActivity(mainIntent)
                        finish()
                    },
                    onDismiss = { finish() }
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::player.isInitialized) {
            player.shutdown()
        }
    }
}

@Composable
private fun ProcessTextPopupOverlay(
    query: String,
    repository: LexiRepository,
    onSpeak: (String, Boolean) -> Unit,
    onOpenInReader: () -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(true) }
    var result by remember { mutableStateOf<TranslationResult?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var saved by remember { mutableStateOf(false) }
    var deepSeekLoading by remember { mutableStateOf(false) }
    var deepSeekResult by remember { mutableStateOf<String?>(null) }
    var deepSeekError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(query) {
        isLoading = true
        val looksChinese = query.any { it in '\u4E00'..'\u9FFF' }
        repository.lookupTranslation(query, enToZh = !looksChinese).fold(
            onSuccess = {
                result = it
                isLoading = false
            },
            onFailure = {
                errorMsg = it.localizedMessage ?: "查词失败"
                isLoading = false
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onDismiss
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(12.dp)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = {}
                ),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = DeepSlate),
            border = BorderStroke(1.5.dp, ElectricCyan.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LexiPulse 系统秒查",
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricCyan
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "关闭", tint = SoftSteel)
                    }
                }

                Text(
                    text = query,
                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = EditorialSerifFamily),
                    color = IceWhite
                )

                if (!result?.phonetic.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = result!!.phonetic,
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFamily),
                        color = ElectricCyan
                    )
                }

                Spacer(Modifier.height(12.dp))

                when {
                    isLoading -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = ElectricCyan)
                            Spacer(Modifier.width(10.dp))
                            Text("网易有道 + MyMemory 正在极速翻译…", color = SoftSteel)
                        }
                    }
                    errorMsg != null -> {
                        Text(errorMsg!!, color = NeonCoral)
                    }
                    result != null -> {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ElevatedSlate,
                            border = BorderStroke(1.dp, GlassBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(result!!.sourceLabel, style = MaterialTheme.typography.labelSmall, color = ElectricLime)
                                Spacer(Modifier.height(4.dp))
                                Text(result!!.primaryTranslation, style = MaterialTheme.typography.titleMedium, color = IceWhite)
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onSpeak(query, false) },
                                shape = CircleShape,
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f))
                            ) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "美音", tint = ElectricCyan, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("美音", color = IceWhite)
                            }
                            OutlinedButton(
                                onClick = { onSpeak(query, true) },
                                shape = CircleShape,
                                border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.5f))
                            ) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "英音", tint = SolarAmber, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("英音", color = IceWhite)
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val res = result ?: return@Button
                                    scope.launch {
                                        repository.saveVocabWord(
                                            word = res.query,
                                            phonetic = res.phonetic,
                                            translation = res.primaryTranslation,
                                            englishDef = res.englishMeanings.firstOrNull()?.definitions?.firstOrNull().orEmpty(),
                                            exampleSentence = res.englishMeanings.firstOrNull()?.examples?.firstOrNull().orEmpty(),
                                            sourceTitle = "系统划词"
                                        )
                                        saved = true
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (saved) ElectricLime else ElectricCyan,
                                    contentColor = MidnightObsidian
                                )
                            ) {
                                Icon(
                                    imageVector = if (saved) Icons.Filled.Check else Icons.Filled.BookmarkAdd,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(if (saved) "已入生词本" else "加入生词本", fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        deepSeekLoading = true
                                        deepSeekError = null
                                        repository.analyzeWithDeepSeek(query).fold(
                                            onSuccess = {
                                                deepSeekResult = it
                                                deepSeekLoading = false
                                            },
                                            onFailure = {
                                                deepSeekError = it.localizedMessage
                                                deepSeekLoading = false
                                            }
                                        )
                                    }
                                },
                                border = BorderStroke(1.dp, SolarAmber)
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = SolarAmber, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("AI", color = SolarAmber)
                            }

                            OutlinedButton(
                                onClick = onOpenInReader,
                                border = BorderStroke(1.dp, GlassBorder)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "打开阅读器", tint = IceWhite, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                if (deepSeekLoading) {
                    Spacer(Modifier.height(10.dp))
                    Text("DeepSeek 正在精析中…", style = MaterialTheme.typography.bodySmall, color = SolarAmber)
                } else if (deepSeekResult != null) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ElevatedSlate,
                        border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = deepSeekResult!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = IceWhite,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else if (deepSeekError != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(deepSeekError!!, style = MaterialTheme.typography.bodySmall, color = SolarAmber)
                }
            }
        }
    }
}
