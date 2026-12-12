package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.ChatCategory
import com.example.data.model.CommunityMessageEntity
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.ui.components.CovenantTopBar
import com.example.ui.components.EmptySanctuaryState
import com.example.ui.components.StatusPillBadge
import com.example.ui.i18n.AppStrings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CommunityChatScreen(
  currentUser: UserEntity,
  messages: List<CommunityMessageEntity>,
  language: AppLanguage,
  strings: AppStrings,
  onToggleLanguage: () -> Unit,
  onBack: () -> Unit,
  onSendMessage: (category: String, content: String, isAnnouncement: Boolean) -> Unit,
) {
  val isTeacher = currentUser.role == UserRole.TEACHER.name
  var selectedFilter by remember { mutableStateOf(ChatCategory.ALL) }
  var composerText by remember { mutableStateOf("") }
  var postAsAnnouncement by remember { mutableStateOf(false) }
  val listState = rememberLazyListState()

  val filteredMessages =
    remember(messages, selectedFilter) {
      if (selectedFilter == ChatCategory.ALL) messages
      else messages.filter { it.category == selectedFilter.name }
    }

  LaunchedEffect(filteredMessages.size) {
    if (filteredMessages.isNotEmpty()) {
      listState.animateScrollToItem(filteredMessages.size - 1)
    }
  }

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      CovenantTopBar(
        title = strings.communityChatTitle,
        language = language,
        strings = strings,
        onToggleLanguage = onToggleLanguage,
        onBack = onBack,
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding).imePadding(),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier.fillMaxSize().widthIn(max = 840.dp).padding(horizontal = 16.dp),
      ) {
        // Category Filter Row
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          contentPadding = PaddingValues(vertical = 10.dp),
        ) {
          items(ChatCategory.entries) { category ->
            val label =
              when (category) {
                ChatCategory.ALL -> strings.catAll
                ChatCategory.FELLOWSHIP -> strings.catFellowship
                ChatCategory.ANNOUNCEMENT -> strings.catAnnouncement
                ChatCategory.QA -> strings.catQA
              }
            FilterChip(
              selected = selectedFilter == category,
              onClick = { selectedFilter = category },
              label = { Text(label) },
            )
          }
        }

        if (filteredMessages.isEmpty()) {
          Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            EmptySanctuaryState(title = strings.communityChatTitle)
          }
        } else {
          LazyColumn(
            state = listState,
            contentPadding = PaddingValues(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f).fillMaxWidth(),
          ) {
            items(filteredMessages, key = { it.id }) { msg ->
              CommunityMessageCard(msg = msg, strings = strings)
            }
          }
        }

        // Composer Card
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            if (isTeacher) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Campaign,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                  )
                  Text(strings.markAsAnnouncement, style = MaterialTheme.typography.labelMedium)
                }
                Switch(
                  checked = postAsAnnouncement,
                  onCheckedChange = { postAsAnnouncement = it },
                )
              }
              HorizontalDivider(
                modifier = Modifier.padding(vertical = 6.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedTextField(
                value = composerText,
                onValueChange = { composerText = it },
                placeholder = {
                  Text(
                    strings.typeCommunityMessageHint,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
                maxLines = 3,
                modifier = Modifier.weight(1f).testTag("community_chat_input"),
              )
              IconButton(
                onClick = {
                  if (composerText.isNotBlank()) {
                    val targetCat =
                      when {
                        postAsAnnouncement -> ChatCategory.ANNOUNCEMENT.name
                        selectedFilter != ChatCategory.ALL -> selectedFilter.name
                        else -> ChatCategory.FELLOWSHIP.name
                      }
                    onSendMessage(targetCat, composerText, postAsAnnouncement)
                    composerText = ""
                    postAsAnnouncement = false
                  }
                },
                modifier =
                  Modifier.minimumInteractiveComponentSize().testTag("community_chat_send"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.Send,
                  contentDescription = strings.send,
                  tint = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CommunityMessageCard(msg: CommunityMessageEntity, strings: AppStrings) {
  val timeText = remember(msg.timestamp) {
    SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(msg.timestamp))
  }
  val catLabel =
    when (msg.category) {
      ChatCategory.ANNOUNCEMENT.name -> strings.catAnnouncement
      ChatCategory.QA.name -> strings.catQA
      else -> strings.catFellowship
    }

  Surface(
    shape = MaterialTheme.shapes.medium,
    color =
      if (msg.isPinnedAnnouncement) MaterialTheme.colorScheme.tertiaryContainer
      else MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = 1.dp,
        color =
          if (msg.isPinnedAnnouncement) MaterialTheme.colorScheme.tertiary
          else MaterialTheme.colorScheme.outlineVariant,
      ),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = msg.senderName,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          StatusPillBadge(
            text =
              if (msg.senderRole == UserRole.TEACHER.name) strings.roleTeacher
              else strings.roleStudent
          )
        }
        StatusPillBadge(
          text = if (msg.isPinnedAnnouncement) strings.pinnedAnnouncement else catLabel
        )
      }

      Text(
        text = msg.content,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Text(
        text = timeText,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
