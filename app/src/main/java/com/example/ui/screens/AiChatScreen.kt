package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ai.ChatMessageUi
import com.example.data.ai.ChatTurnState
import com.example.data.ai.GeminiChatRole
import com.example.ui.components.GlassCard
import com.example.ui.i18n.AiFeatureStrings
import com.example.ui.i18n.LocalAiStrings
import com.example.ui.theme.LocalGigExtraColors
import com.example.ui.viewmodel.ChatTabUiState
import com.example.ui.viewmodel.GigDashboardData

@Composable
fun AiChatScreen(
    chatState: ChatTabUiState,
    dashboardData: GigDashboardData,
    onSelectRole: (GeminiChatRole) -> Unit,
    onSendMessage: (String) -> Unit,
    onClearChat: () -> Unit
) {
    val aiStrings = LocalAiStrings.current
    val extra = LocalGigExtraColors.current
    var inputText by rememberSaveable { mutableStateOf("") }
    var lastSentPrompt by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()

    val messages = chatState.activeMessages
    val isBusy = chatState.turnState is ChatTurnState.Loading || chatState.turnState is ChatTurnState.Streaming

    LaunchedEffect(messages.size, chatState.turnState) {
        val totalItems = messages.size + if (chatState.turnState !is ChatTurnState.Idle) 1 else 0
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Role & Model Selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = aiStrings.aiCoachSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (messages.isNotEmpty()) {
                OutlinedButton(
                    onClick = onClearChat,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("ai_clear_chat_btn"),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(aiStrings.clearChatLabel, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(GeminiChatRole.entries) { role ->
                val selected = chatState.selectedRole == role
                FilterChip(
                    selected = selected,
                    onClick = { onSelectRole(role) },
                    label = {
                        Column {
                            Text(
                                text = roleLabel(role, aiStrings),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                            Text(
                                text = role.badgeTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = roleIcon(role),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier.testTag("ai_role_${role.name}")
                )
            }
        }

        // Scrollable Multi-turn Message Thread
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (messages.isEmpty() && chatState.turnState is ChatTurnState.Idle) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    item {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            accentBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                                ) {
                                    Icon(
                                        imageVector = roleIcon(chatState.selectedRole),
                                        contentDescription = aiStrings.navAiCoach,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = aiStrings.chatEmptyTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${roleLabel(chatState.selectedRole, aiStrings)} • ${chatState.selectedRole.modelId}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = aiStrings.chatEmptySubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    val quickPrompts = listOf(
                        aiStrings.quickPromptProfit to GeminiChatRole.DEEP_REASONING,
                        aiStrings.quickPromptShift to GeminiChatRole.INTERACTIVE,
                        aiStrings.quickPromptFuel to GeminiChatRole.GENERAL,
                        aiStrings.quickPromptTax to GeminiChatRole.FAST
                    )
                    items(quickPrompts) { (promptText, targetRole) ->
                        GlassCard(
                            onClick = {
                                onSelectRole(targetRole)
                                lastSentPrompt = promptText
                                onSendMessage(promptText)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = 14.dp
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = roleIcon(targetRole),
                                    contentDescription = null,
                                    tint = extra.accentCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = promptText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "${roleLabel(targetRole, aiStrings)} (${targetRole.modelId})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 6.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        ChatBubble(message = msg)
                    }

                    when (val turn = chatState.turnState) {
                        is ChatTurnState.Loading -> {
                            item("loading_turn") {
                                GlassCard(
                                    modifier = Modifier.widthIn(max = 260.dp),
                                    contentPadding = 12.dp
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp
                                        )
                                        Text(
                                            text = aiStrings.thinkingLabel,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        is ChatTurnState.Streaming -> {
                            item("streaming_turn") {
                                ChatBubble(
                                    message = ChatMessageUi(
                                        id = "streaming",
                                        isUser = false,
                                        text = turn.partialText,
                                        role = chatState.selectedRole
                                    )
                                )
                            }
                        }
                        is ChatTurnState.Error -> {
                            item("error_turn") {
                                GlassCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    accentBorder = MaterialTheme.colorScheme.error
                                ) {
                                    Text(
                                        text = turn.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                    if (lastSentPrompt.isNotBlank()) {
                                        Spacer(Modifier.height(8.dp))
                                        Button(
                                            onClick = { onSendMessage(lastSentPrompt) },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Text(aiStrings.retryLabel)
                                        }
                                    }
                                }
                            }
                        }
                        is ChatTurnState.Idle -> Unit
                    }
                }
            }
        }

        // Composer Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text(aiStrings.chatInputPlaceholder, maxLines = 1) },
                maxLines = 4,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_chat_input")
            )
            IconButton(
                onClick = {
                    val prompt = inputText.trim()
                    if (prompt.isNotEmpty() && !isBusy) {
                        lastSentPrompt = prompt
                        inputText = ""
                        onSendMessage(prompt)
                    }
                },
                enabled = inputText.isNotBlank() && !isBusy,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .size(50.dp)
                    .testTag("ai_chat_send_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = aiStrings.sendLabel
                )
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessageUi) {
    val isUser = message.isUser
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp
            ),
            color = if (isUser) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
            },
            modifier = Modifier.widthIn(max = 520.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                if (!isUser) {
                    Text(
                        text = message.role.modelId,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                }
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

private fun roleLabel(role: GeminiChatRole, strings: AiFeatureStrings): String = when (role) {
    GeminiChatRole.GENERAL -> strings.roleGeneralLabel
    GeminiChatRole.DEEP_REASONING -> strings.roleDeepLabel
    GeminiChatRole.INTERACTIVE -> strings.roleInteractiveLabel
    GeminiChatRole.FAST -> strings.roleFastLabel
}

private fun roleIcon(role: GeminiChatRole): ImageVector = when (role) {
    GeminiChatRole.GENERAL -> Icons.Rounded.AutoAwesome
    GeminiChatRole.DEEP_REASONING -> Icons.Rounded.Psychology
    GeminiChatRole.INTERACTIVE -> Icons.Rounded.Route
    GeminiChatRole.FAST -> Icons.Rounded.Bolt
}
