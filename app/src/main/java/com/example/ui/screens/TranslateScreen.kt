package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.remote.TranslationResult
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.EditorialSerifFamily
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MidnightObsidian
import com.example.ui.theme.MonoFamily
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.SoftSteel
import com.example.ui.theme.SolarAmber
import com.example.ui.viewmodel.TranslateUiState

@Composable
fun TranslateScreen(
    state: TranslateUiState,
    onInputChange: (String) -> Unit,
    onSwapDirection: () -> Unit,
    onTranslate: (String?) -> Unit,
    onSpeakWord: (String, Boolean) -> Unit,
    onSaveWord: (TranslationResult) -> Unit,
    onAnalyzeDeepSeek: () -> Unit
) {
    val sampleQueries = remember {
        listOf(
            "serendipity",
            "resilient",
            "break the ice",
            "Stay hungry, stay foolish.",
            "The paradigm shift is accelerating rapidly."
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightObsidian),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "有道词典 · 全能双语翻译",
                    style = MaterialTheme.typography.headlineMedium.copy(fontFamily = EditorialSerifFamily),
                    color = IceWhite
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "网易有道免费释义/美英发音 + FreeDict 权威英英 + MyMemory 长句翻译 + DeepSeek 语法拆解",
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftSteel
                )
            }
        }

        // Language Direction Switcher
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = DeepSlate,
                border = BorderStroke(1.dp, GlassBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (state.enToZh) "English" else "简体中文",
                        style = MaterialTheme.typography.titleMedium,
                        color = ElectricCyan
                    )
                    Surface(
                        onClick = onSwapDirection,
                        shape = CircleShape,
                        color = ElevatedSlate,
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                        modifier = Modifier.testTag("swap_lang_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SwapHoriz,
                            contentDescription = "切换翻译方向",
                            tint = ElectricCyan,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Text(
                        text = if (state.enToZh) "简体中文" else "English",
                        style = MaterialTheme.typography.titleMedium,
                        color = SolarAmber
                    )
                }
            }
        }

        // Input Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DeepSlate),
                border = BorderStroke(1.dp, GlassBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    OutlinedTextField(
                        value = state.inputText,
                        onValueChange = onInputChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                            .testTag("translate_input_field"),
                        placeholder = {
                            Text(
                                text = if (state.enToZh) "输入英文单词、短语或整段句子…" else "输入中文，秒译地道英文…",
                                color = SoftSteel
                            )
                        },
                        trailingIcon = {
                            if (state.inputText.isNotBlank()) {
                                IconButton(onClick = { onInputChange("") }) {
                                    Icon(Icons.Filled.Close, contentDescription = "清空", tint = SoftSteel)
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = GlassBorder,
                            focusedTextColor = IceWhite,
                            unfocusedTextColor = IceWhite,
                            cursorColor = ElectricCyan
                        )
                    )

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        sampleQueries.forEach { sample ->
                            Surface(
                                onClick = { onTranslate(sample) },
                                shape = CircleShape,
                                color = ElevatedSlate,
                                border = BorderStroke(1.dp, GlassBorder)
                            ) {
                                Text(
                                    text = sample,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SoftSteel,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onTranslate(null) },
                            enabled = state.inputText.isNotBlank() && !state.isLoading,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("translate_submit_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricCyan,
                                contentColor = MidnightObsidian
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.Translate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("免费秒查翻译", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = onAnalyzeDeepSeek,
                            enabled = state.inputText.isNotBlank() && !state.deepSeekLoading,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("translate_deepseek_button"),
                            border = BorderStroke(1.dp, SolarAmber),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = SolarAmber, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("DeepSeek", color = SolarAmber, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Loading Indicator
        if (state.isLoading) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(color = ElectricCyan)
                    Spacer(Modifier.width(12.dp))
                    Text("正在聚合网易有道 / FreeDict / MyMemory…", color = SoftSteel)
                }
            }
        }

        // Error Message
        if (state.errorMessage != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NeonCoral.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, NeonCoral.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.errorMessage,
                        color = IceWhite,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        // Translation Result Card
        state.result?.let { res ->
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = DeepSlate),
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = res.sourceLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricLime
                            )
                            Surface(
                                onClick = { onSaveWord(res) },
                                shape = CircleShape,
                                color = ElectricCyan.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                                modifier = Modifier.testTag("translate_save_vocab_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.BookmarkAdd, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("存生词本", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        Text(
                            text = res.primaryTranslation,
                            style = MaterialTheme.typography.headlineSmall,
                            color = IceWhite
                        )

                        if (res.phonetic.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = res.phonetic,
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFamily),
                                color = ElectricCyan
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            val speakTarget = if (state.enToZh) res.query else res.primaryTranslation
                            OutlinedButton(
                                onClick = { onSpeakWord(speakTarget, false) },
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                                shape = CircleShape
                            ) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "美式发音", tint = ElectricCyan, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("有道美音", color = IceWhite)
                            }
                            OutlinedButton(
                                onClick = { onSpeakWord(speakTarget, true) },
                                border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.5f)),
                                shape = CircleShape
                            ) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "英式发音", tint = SolarAmber, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("有道英音", color = IceWhite)
                            }
                        }

                        // Youdao related expressions
                        if (res.youdaoSuggestions.isNotEmpty()) {
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = "网易有道联想与短语",
                                style = MaterialTheme.typography.titleMedium,
                                color = SolarAmber
                            )
                            Spacer(Modifier.height(8.dp))
                            res.youdaoSuggestions.forEach { sug ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = sug.entry,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ElectricCyan,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(0.42f)
                                    )
                                    Text(
                                        text = sug.explain,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SoftSteel,
                                        modifier = Modifier.weight(0.58f)
                                    )
                                }
                            }
                        }

                        // FreeDict English definitions
                        if (res.englishMeanings.isNotEmpty()) {
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = "权威英英释义与例句",
                                style = MaterialTheme.typography.titleMedium,
                                color = ElectricLime
                            )
                            Spacer(Modifier.height(6.dp))
                            res.englishMeanings.forEach { m ->
                                Text(
                                    text = m.partOfSpeech,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SolarAmber,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                                m.definitions.forEach { d ->
                                    Text(
                                        text = "• $d",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = IceWhite.copy(alpha = 0.92f),
                                        modifier = Modifier.padding(top = 3.dp)
                                    )
                                }
                                m.examples.firstOrNull()?.let { ex ->
                                    Text(
                                        text = "e.g. \"$ex\"",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = EditorialSerifFamily),
                                        color = SoftSteel,
                                        modifier = Modifier.padding(top = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // DeepSeek Deep Breakdown Card
        if (state.deepSeekLoading || state.deepSeekAnalysis != null || state.deepSeekError != null) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = ElevatedSlate),
                    border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = SolarAmber, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "DeepSeek AI 深度精析",
                                style = MaterialTheme.typography.titleMedium,
                                color = SolarAmber
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        when {
                            state.deepSeekLoading -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = SolarAmber)
                                    Spacer(Modifier.width(10.dp))
                                    Text("DeepSeek 正在拆解语法结构与地道表达…", color = SoftSteel)
                                }
                            }
                            state.deepSeekAnalysis != null -> {
                                Text(
                                    text = state.deepSeekAnalysis,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = IceWhite
                                )
                            }
                            state.deepSeekError != null -> {
                                Text(
                                    text = state.deepSeekError,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SolarAmber
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
