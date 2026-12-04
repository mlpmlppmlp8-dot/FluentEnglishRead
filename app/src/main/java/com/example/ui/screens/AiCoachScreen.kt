package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Key
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.EditorialSerifFamily
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MidnightObsidian
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.SoftSteel
import com.example.ui.theme.SolarAmber
import com.example.ui.viewmodel.CoachScenario
import com.example.ui.viewmodel.CoachUiState

@Composable
fun AiCoachScreen(
    state: CoachUiState,
    scenarios: List<CoachScenario>,
    onSelectScenario: (CoachScenario) -> Unit,
    onDraftChange: (String) -> Unit,
    onSendMessage: (String?) -> Unit,
    onSpeakText: (String) -> Unit
) {
    val listState = rememberLazyListState()

    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightObsidian)
    ) {
        // Header + DeepSeek Status Pill
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "DeepSeek AI 口语与语法教练",
                        style = MaterialTheme.typography.headlineSmall.copy(fontFamily = EditorialSerifFamily),
                        color = IceWhite
                    )
                    Text(
                        text = "沉浸式场景对话 · 实时地道润色 · 一键跟读发音",
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftSteel
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = if (state.isDeepSeekConfigured) ElectricLime.copy(alpha = 0.16f) else SolarAmber.copy(alpha = 0.16f),
                    border = BorderStroke(
                        1.dp,
                        if (state.isDeepSeekConfigured) ElectricLime.copy(alpha = 0.55f) else SolarAmber.copy(alpha = 0.55f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (state.isDeepSeekConfigured) Icons.Filled.AutoAwesome else Icons.Filled.Key,
                            contentDescription = null,
                            tint = if (state.isDeepSeekConfigured) ElectricLime else SolarAmber,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (state.isDeepSeekConfigured) "DeepSeek 就绪" else "待配置密钥",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.isDeepSeekConfigured) ElectricLime else SolarAmber
                        )
                    }
                }
            }

            if (!state.isDeepSeekConfigured) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SolarAmber.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "提示：为保障密钥安全，应用未硬编码 API Key。请在 AI Studio 的 Secrets 面板中添加 DEEPSEEK_API_KEY 并重新构建即可激活实时 DeepSeek 对话与语法精析。",
                        style = MaterialTheme.typography.bodySmall,
                        color = IceWhite.copy(alpha = 0.9f),
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Roleplay Scenarios Carousel
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                scenarios.forEach { scenario ->
                    val selected = scenario.id == state.selectedScenario.id
                    Surface(
                        onClick = { onSelectScenario(scenario) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) DeepCyanContainer else DeepSlate,
                        border = BorderStroke(
                            1.dp,
                            if (selected) ElectricCyan else GlassBorder
                        ),
                        modifier = Modifier.testTag("coach_scenario_${scenario.id}")
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Text(
                                text = scenario.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) ElectricCyan else IceWhite
                            )
                            Text(
                                text = scenario.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftSteel
                            )
                        }
                    }
                }
            }
        }

        // Chat Stream
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(state.messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (msg.isUser) 18.dp else 4.dp,
                            bottomEnd = if (msg.isUser) 4.dp else 18.dp
                        ),
                        color = if (msg.isUser) ElectricCyan else ElevatedSlate,
                        border = if (msg.isUser) null else BorderStroke(1.dp, GlassBorder),
                        modifier = Modifier.widthIn(max = 310.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = msg.content,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (msg.isUser) MidnightObsidian else IceWhite,
                                fontWeight = if (msg.isUser) FontWeight.Medium else FontWeight.Normal
                            )
                            if (!msg.isUser) {
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Surface(
                                        onClick = { onSpeakText(msg.content) },
                                        shape = CircleShape,
                                        color = DeepSlate
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                contentDescription = "朗读此消息",
                                                tint = ElectricCyan,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text("朗读", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (state.isSending) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = ElectricCyan)
                        Spacer(Modifier.width(8.dp))
                        Text("Lexi (DeepSeek) 正在思考回复…", style = MaterialTheme.typography.bodySmall, color = SoftSteel)
                    }
                }
            }

            if (state.errorMessage != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = NeonCoral.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, NeonCoral.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = state.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = IceWhite,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        // Quick Reply Suggestions
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            state.selectedScenario.quickReplies.forEach { reply ->
                Surface(
                    onClick = { onSendMessage(reply) },
                    shape = CircleShape,
                    color = DeepSlate,
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = reply,
                        style = MaterialTheme.typography.bodySmall,
                        color = ElectricCyan,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // Input Composer
        Surface(
            color = DeepSlate,
            border = BorderStroke(1.dp, GlassBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 92.dp),
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = state.inputDraft,
                    onValueChange = onDraftChange,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("coach_input_field"),
                    placeholder = { Text("用英语和 DeepSeek 教练聊聊吧…", color = SoftSteel) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = androidx.compose.ui.graphics.Color.Transparent,
                        unfocusedBorderColor = androidx.compose.ui.graphics.Color.Transparent,
                        focusedTextColor = IceWhite,
                        unfocusedTextColor = IceWhite,
                        cursorColor = ElectricCyan
                    )
                )
                IconButton(
                    onClick = { onSendMessage(null) },
                    enabled = state.inputDraft.isNotBlank() && !state.isSending,
                    modifier = Modifier.testTag("coach_send_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                if (state.inputDraft.isNotBlank()) ElectricCyan else ElevatedSlate,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "发送消息",
                            tint = if (state.inputDraft.isNotBlank()) MidnightObsidian else SoftSteel,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
