package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.StudyTopicEntity
import com.example.data.model.TopicStatus
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.ui.components.CovenantTopBar
import com.example.ui.components.EmptySanctuaryState
import com.example.ui.components.OrthodoxCrossIcon
import com.example.ui.components.StatusPillBadge
import com.example.ui.i18n.AppStrings

@Composable
fun MyTopicsScreen(
  currentUser: UserEntity,
  topics: List<StudyTopicEntity>,
  language: AppLanguage,
  strings: AppStrings,
  onToggleLanguage: () -> Unit,
  onBack: () -> Unit,
  onSaveTopic: (StudyTopicEntity) -> Unit,
  onDeleteTopic: (Int) -> Unit,
) {
  val isTeacher = currentUser.role == UserRole.TEACHER.name
  var selectedTopic by remember { mutableStateOf<StudyTopicEntity?>(null) }
  var showNewTopicDialog by remember { mutableStateOf(false) }

  val visibleTopics =
    remember(topics, currentUser, isTeacher) {
      if (isTeacher) topics else topics.filter { it.studentEmail == currentUser.email }
    }

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      CovenantTopBar(
        title = strings.myTopicsTitle,
        language = language,
        strings = strings,
        onToggleLanguage = onToggleLanguage,
        onBack = onBack,
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier.fillMaxSize().widthIn(max = 840.dp).padding(horizontal = 16.dp),
      ) {
        Spacer(modifier = Modifier.height(12.dp))

        Button(
          onClick = { showNewTopicDialog = true },
          shape = MaterialTheme.shapes.small,
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("new_study_topic_button"),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(strings.newStudyTopic)
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (visibleTopics.isEmpty()) {
          EmptySanctuaryState(title = strings.myTopicsTitle)
        } else {
          LazyColumn(
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize(),
          ) {
            items(visibleTopics, key = { it.id }) { topic ->
              val statusLabel =
                when (topic.status) {
                  TopicStatus.NEEDS_GUIDANCE.name -> strings.topicNeedsGuidance
                  TopicStatus.COMPLETED.name -> strings.topicCompleted
                  else -> strings.topicInProgress
                }

              Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { selectedTopic = topic },
              ) {
                Column(
                  modifier = Modifier.padding(14.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                      modifier = Modifier.weight(1f),
                    ) {
                      OrthodoxCrossIcon(size = 14.dp, contentDescription = null)
                      Text(
                        text = topic.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                    StatusPillBadge(text = statusLabel)
                  }

                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.MenuBook,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(15.dp),
                    )
                    Text(
                      text = "${topic.scriptureRef} · ${topic.studentName}",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }

                  Text(
                    text = topic.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )

                  if (topic.teacherGuidance.isNotBlank()) {
                    Surface(
                      shape = MaterialTheme.shapes.small,
                      color = MaterialTheme.colorScheme.surfaceContainer,
                      modifier = Modifier.fillMaxWidth(),
                    ) {
                      Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                          text = strings.teacherGuidanceLabel,
                          style = MaterialTheme.typography.labelSmall,
                          color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                          text = topic.teacherGuidance,
                          style = MaterialTheme.typography.bodySmall,
                          maxLines = 3,
                          overflow = TextOverflow.Ellipsis,
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  if (showNewTopicDialog) {
    CreateTopicDialog(
      currentUser = currentUser,
      strings = strings,
      onSave = {
        onSaveTopic(it)
        showNewTopicDialog = false
      },
      onDismiss = { showNewTopicDialog = false },
    )
  }

  selectedTopic?.let { topic ->
    TopicDetailDialog(
      topic = topic,
      isTeacher = isTeacher,
      strings = strings,
      onSave = { updated ->
        onSaveTopic(updated)
        selectedTopic = null
      },
      onDelete = {
        onDeleteTopic(topic.id)
        selectedTopic = null
      },
      onDismiss = { selectedTopic = null },
    )
  }
}

@Composable
private fun CreateTopicDialog(
  currentUser: UserEntity,
  strings: AppStrings,
  onSave: (StudyTopicEntity) -> Unit,
  onDismiss: () -> Unit,
) {
  var title by remember { mutableStateOf("") }
  var ref by remember { mutableStateOf("") }
  var notes by remember { mutableStateOf("") }
  var status by remember { mutableStateOf(TopicStatus.NEEDS_GUIDANCE) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(strings.newStudyTopic) },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text(strings.topicTitleHint) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = ref,
          onValueChange = { ref = it },
          label = { Text(strings.scriptureRefHint) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it },
          label = { Text(strings.personalNotesHint) },
          minLines = 3,
          modifier = Modifier.fillMaxWidth(),
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(TopicStatus.entries) { st ->
            val label =
              when (st) {
                TopicStatus.IN_PROGRESS -> strings.topicInProgress
                TopicStatus.NEEDS_GUIDANCE -> strings.topicNeedsGuidance
                TopicStatus.COMPLETED -> strings.topicCompleted
              }
            FilterChip(
              selected = status == st,
              onClick = { status = st },
              label = { Text(label) },
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (title.isNotBlank() && notes.isNotBlank()) {
            onSave(
              StudyTopicEntity(
                studentEmail = currentUser.email,
                studentName = currentUser.fullName,
                title = title.trim(),
                scriptureRef = ref.trim().ifBlank { "Holy Scripture" },
                notes = notes.trim(),
                status = status.name,
              )
            )
          }
        }
      ) {
        Text(strings.save)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(strings.cancel) }
    },
  )
}

@Composable
private fun TopicDetailDialog(
  topic: StudyTopicEntity,
  isTeacher: Boolean,
  strings: AppStrings,
  onSave: (StudyTopicEntity) -> Unit,
  onDelete: () -> Unit,
  onDismiss: () -> Unit,
) {
  var notes by remember { mutableStateOf(topic.notes) }
  var guidance by remember { mutableStateOf(topic.teacherGuidance) }
  var status by remember {
    mutableStateOf(
      TopicStatus.entries.firstOrNull { it.name == topic.status } ?: TopicStatus.IN_PROGRESS
    )
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = topic.title,
          style = MaterialTheme.typography.titleMedium,
          modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onDelete) {
          Icon(
            imageVector = Icons.Rounded.DeleteOutline,
            contentDescription = strings.deleteLabel,
            tint = MaterialTheme.colorScheme.error,
          )
        }
      }
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "${topic.scriptureRef} · ${topic.studentName}",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it },
          label = { Text(strings.personalNotesHint) },
          minLines = 3,
          modifier = Modifier.fillMaxWidth(),
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(TopicStatus.entries) { st ->
            val label =
              when (st) {
                TopicStatus.IN_PROGRESS -> strings.topicInProgress
                TopicStatus.NEEDS_GUIDANCE -> strings.topicNeedsGuidance
                TopicStatus.COMPLETED -> strings.topicCompleted
              }
            FilterChip(
              selected = status == st,
              onClick = { status = st },
              label = { Text(label) },
            )
          }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text(strings.teacherGuidanceLabel, style = MaterialTheme.typography.titleSmall)
        if (isTeacher) {
          OutlinedTextField(
            value = guidance,
            onValueChange = { guidance = it },
            label = { Text(strings.writeGuidanceHint) },
            minLines = 3,
            modifier = Modifier.fillMaxWidth(),
          )
        } else {
          Text(
            text = guidance.ifBlank { strings.noGuidanceYet },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(
            topic.copy(
              notes = notes.trim(),
              teacherGuidance = guidance.trim(),
              status = status.name,
            )
          )
        }
      ) {
        Text(strings.save)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(strings.close) }
    },
  )
}
