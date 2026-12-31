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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.AppStrings
import com.example.model.AiMessage
import com.example.model.AiStreamState
import com.example.ui.components.GlassCard
import com.example.ui.components.NexoraTopBar
import com.example.ui.components.StatusPill
import com.example.ui.theme.NexoraTheme
import com.example.viewmodel.NexoraViewModel

private data class AiQuickPrompt(val label: String, val topic: String, val prompt: String)

private val QUICK_PROMPTS = listOf(
    AiQuickPrompt(
        "Startup Idea PK",
        "Business Ideas",
        "Suggest 3 profitable online export businesses to launch from Pakistan to UAE and UK under $1,000 capital."
    ),
    AiQuickPrompt(
        "Product Copy",
        "Product Copy",
        "Write a high-converting e-commerce product description for full-grain Sialkot leather laptop sleeves targeting UK professionals."
    ),
    AiQuickPrompt(
        "Ad Campaign",
        "Marketing",
        "Create a 7-day Meta & TikTok ad campaign plan for launching wireless ANC headphones in Pakistan and Dubai."
    ),
    AiQuickPrompt(
        "Pricing Plan",
        "Pricing",
        "Help me set optimal retail and wholesale MOQ pricing in PKR, USD, and AED for Himalayan pink salt lamps with a 35% margin."
    ),
    AiQuickPrompt(
        "Business Plan",
        "Business Plan",
        "Generate a lean 90-day business plan for scaling a B2B textile wholesale brand on Nexora AI."
    ),
    AiQuickPrompt(
        "Sales Audit",
        "Analytics",
        "What KPIs and conversion levers should I track weekly to double my online store's repeat customer revenue?"
    )
)

@Composable
fun AiAssistantScreen(
    vm: NexoraViewModel,
    strings: AppStrings,
    onBack: () -> Unit
) {
    val history by vm.aiHistory.collectAsStateWithLifecycle()
    val streamState by vm.aiStreamState.collectAsStateWithLifecycle()
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(history.size, streamState) {
        val total = history.size + if (streamState is AiStreamState.Streaming || streamState is AiStreamState.Loading) 1 else 0
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        NexoraTopBar(
            title = strings.aiAssistant,
            subtitle = "GEMINI STREAMING • BUSINESS STRATEGIST",
            onBack = onBack,
            trailing = {
                IconButton(
                    onClick = { vm.clearAiConversation() },
                    modifier = Modifier.testTag("ai_clear_history_button")
                ) {
                    Icon(
                        Icons.Filled.DeleteOutline,
                        contentDescription = "Clear AI conversation",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )

        // Prompt Template Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QUICK_PROMPTS.forEach { qp ->
                AssistChip(
                    onClick = { vm.askAi(qp.prompt, qp.topic) },
                    label = { Text(qp.label, style = MaterialTheme.typography.labelLarge) },
                    leadingIcon = {
                        Icon(
                            Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = NexoraTheme.extras.cyan,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.testTag("ai_chip_${qp.label.lowercase().replace(" ", "_")}")
                )
            }
        }

        // Chat Feed
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (history.isEmpty() && streamState is AiStreamState.Idle) {
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = NexoraTheme.extras.cyan.copy(alpha = 0.5f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(NexoraTheme.extras.primaryGradient),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color.White)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Meet Your AI Business Partner", style = MaterialTheme.typography.titleLarge)
                                Text(
                                    "Powered by Firebase AI Logic • Zero API Key Required",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NexoraTheme.extras.cyan
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "Ask me to generate business ideas, product descriptions, ad campaigns, pricing in PKR/USD/GBP/AED/SAR, wholesale strategies, or complete launch plans. Urdu and English both supported!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NexoraTheme.extras.subtleText
                        )
                    }
                }
            }

            items(history, key = { it.id.ifBlank { "${it.role}_${it.text.hashCode()}" } }) { msg ->
                AiChatBubble(msg)
            }

            when (val s = streamState) {
                is AiStreamState.Loading -> item {
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = NexoraTheme.extras.cyan)
                        Spacer(Modifier.width(10.dp))
                        Text("Nexora AI is strategizing...", style = MaterialTheme.typography.bodySmall, color = NexoraTheme.extras.cyan)
                    }
                }
                is AiStreamState.Streaming -> item {
                    AiChatBubble(AiMessage(role = "model", text = s.text, topic = "Live"))
                }
                is AiStreamState.Error -> item {
                    Surface(
                        color = NexoraTheme.extras.rose.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, NexoraTheme.extras.rose.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = NexoraTheme.extras.rose, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(s.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
                AiStreamState.Idle -> Unit
            }
        }

        // Composer
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text(strings.askAiHint, style = MaterialTheme.typography.bodyMedium) },
                    maxLines = 4,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NexoraTheme.extras.cyan,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_prompt_input")
                )
                Spacer(Modifier.width(8.dp))
                val canSend = input.isNotBlank() && streamState !is AiStreamState.Loading && streamState !is AiStreamState.Streaming
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(
                            if (canSend) NexoraTheme.extras.primaryGradient
                            else androidx.compose.ui.graphics.Brush.linearGradient(
                                listOf(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.surfaceVariant)
                            )
                        )
                ) {
                    IconButton(
                        onClick = {
                            val prompt = input.trim()
                            input = ""
                            vm.askAi(prompt)
                        },
                        enabled = canSend,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("ai_send_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send prompt",
                            tint = if (canSend) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AiChatBubble(msg: AiMessage) {
    val isUser = msg.role == "user"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp
            ),
            color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            border = if (isUser) null else BorderStroke(1.dp, NexoraTheme.extras.cyan.copy(alpha = 0.35f)),
            modifier = Modifier.widthIn(max = 320.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                if (!isUser) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = NexoraTheme.extras.cyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("NEXORA AI", style = MaterialTheme.typography.labelSmall, color = NexoraTheme.extras.cyan, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(8.dp))
                        if (msg.topic.isNotBlank()) {
                            StatusPill(text = msg.topic, color = NexoraTheme.extras.violet)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }
                Text(
                    text = msg.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
