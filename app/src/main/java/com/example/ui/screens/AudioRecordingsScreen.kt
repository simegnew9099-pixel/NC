package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.AppLanguage
import com.example.data.model.AudioCategory
import com.example.data.model.AudioRecordingEntity
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.ui.components.CovenantTopBar
import com.example.ui.components.EmptySanctuaryState
import com.example.ui.components.StatusPillBadge
import com.example.ui.i18n.AppStrings
import kotlinx.coroutines.launch

@Composable
fun AudioRecordingsScreen(
  currentUser: UserEntity,
  recordings: List<AudioRecordingEntity>,
  playingAudioId: Int?,
  playbackProgress: Float,
  isRecording: Boolean,
  recordingSeconds: Int,
  hasPendingRecording: Boolean,
  language: AppLanguage,
  strings: AppStrings,
  onToggleLanguage: () -> Unit,
  onBack: () -> Unit,
  onTogglePlay: (AudioRecordingEntity) -> Unit,
  onStartRecording: () -> Unit,
  onStopRecording: () -> Unit,
  onSaveRecording: (title: String, category: AudioCategory) -> Unit,
  onDismissPendingRecording: () -> Unit,
  onDeleteRecording: (Int) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }
  val isTeacher = currentUser.role == UserRole.TEACHER.name
  var selectedCategory by remember { mutableStateOf(AudioCategory.ALL) }

  val permissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      if (granted) {
        onStartRecording()
      } else {
        scope.launch { snackbarHostState.showSnackbar(strings.micPermissionNeeded) }
      }
    }

  val filteredRecordings =
    remember(recordings, selectedCategory) {
      if (selectedCategory == AudioCategory.ALL) recordings
      else recordings.filter { it.category == selectedCategory.name }
    }

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    containerColor = MaterialTheme.colorScheme.background,
    snackbarHost = { SnackbarHost(snackbarHostState) },
    topBar = {
      CovenantTopBar(
        title = strings.audioLibraryTitle,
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

        // Built-In Voice Note Recorder Card
        Surface(
          shape = MaterialTheme.shapes.medium,
          color =
            if (isRecording) MaterialTheme.colorScheme.errorContainer
            else MaterialTheme.colorScheme.surfaceContainer,
          border =
            BorderStroke(
              1.dp,
              if (isRecording) MaterialTheme.colorScheme.error
              else MaterialTheme.colorScheme.outline,
            ),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              modifier = Modifier.weight(1f),
            ) {
              Surface(
                shape = CircleShape,
                color =
                  if (isRecording) MaterialTheme.colorScheme.error
                  else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(42.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector =
                      if (isRecording) Icons.Rounded.FiberManualRecord else Icons.Rounded.Mic,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                  )
                }
              }
              Column {
                Text(
                  text = strings.builtInRecorderTitle,
                  style = MaterialTheme.typography.titleSmall,
                )
                Text(
                  text =
                    if (isRecording) {
                      "${strings.recordingInProgress} (${formatDuration(recordingSeconds)})"
                    } else {
                      strings.navAudioRecordingsDesc
                    },
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
              onClick = {
                if (isRecording) {
                  onStopRecording()
                } else {
                  val hasPerm =
                    ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                      PackageManager.PERMISSION_GRANTED
                  if (hasPerm) {
                    onStartRecording()
                  } else {
                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                  }
                }
              },
              colors =
                ButtonDefaults.buttonColors(
                  containerColor =
                    if (isRecording) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.primary
                ),
              shape = MaterialTheme.shapes.small,
              modifier = Modifier.height(44.dp).testTag("voice_recorder_toggle_button"),
            ) {
              Icon(
                imageVector = if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(if (isRecording) strings.stopRecording else strings.recordVoiceNote)
            }
          }
        }

        // Category Chips
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          contentPadding = PaddingValues(vertical = 10.dp),
        ) {
          items(AudioCategory.entries) { cat ->
            val label =
              when (cat) {
                AudioCategory.ALL -> strings.audioAll
                AudioCategory.HOMILIES -> strings.audioHomilies
                AudioCategory.CHANTS -> strings.audioChants
                AudioCategory.VOICE_NOTES -> strings.audioVoiceNotes
              }
            FilterChip(
              selected = selectedCategory == cat,
              onClick = { selectedCategory = cat },
              label = { Text(label) },
            )
          }
        }

        if (filteredRecordings.isEmpty()) {
          EmptySanctuaryState(title = strings.audioLibraryTitle)
        } else {
          LazyColumn(
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize(),
          ) {
            items(filteredRecordings, key = { it.id }) { rec ->
              val isPlaying = playingAudioId == rec.id
              val title = if (language == AppLanguage.AM) rec.titleAm else rec.title
              Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border =
                  BorderStroke(
                    width = if (isPlaying) 1.5.dp else 1.dp,
                    color =
                      if (isPlaying) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.outlineVariant,
                  ),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(
                  modifier = Modifier.padding(14.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                  ) {
                    Surface(
                      shape = CircleShape,
                      color =
                        if (isPlaying) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceContainerHigh,
                      modifier = Modifier.size(44.dp),
                    ) {
                      IconButton(onClick = { onTogglePlay(rec) }) {
                        Icon(
                          imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                          contentDescription = if (isPlaying) strings.pause else strings.play,
                          tint =
                            if (isPlaying) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurface,
                        )
                      }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                      )
                      Spacer(modifier = Modifier.height(2.dp))
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                      ) {
                        Text(
                          text = rec.speakerName,
                          style = MaterialTheme.typography.bodySmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        StatusPillBadge(text = formatDuration(rec.durationSec))
                      }
                    }

                    if (isTeacher || rec.speakerName == currentUser.fullName) {
                      IconButton(onClick = { onDeleteRecording(rec.id) }) {
                        Icon(
                          imageVector = Icons.Rounded.DeleteOutline,
                          contentDescription = strings.deleteLabel,
                          tint = MaterialTheme.colorScheme.error,
                        )
                      }
                    }
                  }

                  if (isPlaying) {
                    LinearProgressIndicator(
                      progress = { playbackProgress },
                      modifier = Modifier.fillMaxWidth().height(4.dp),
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

  if (hasPendingRecording) {
    SaveRecordingDialog(
      isTeacher = isTeacher,
      strings = strings,
      onSave = onSaveRecording,
      onDismiss = onDismissPendingRecording,
    )
  }
}

@Composable
private fun SaveRecordingDialog(
  isTeacher: Boolean,
  strings: AppStrings,
  onSave: (String, AudioCategory) -> Unit,
  onDismiss: () -> Unit,
) {
  var title by remember { mutableStateOf("") }
  var category by remember {
    mutableStateOf(if (isTeacher) AudioCategory.HOMILIES else AudioCategory.VOICE_NOTES)
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(strings.saveVoiceNoteTitle) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text(strings.voiceNoteTitleHint) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(AudioCategory.entries.filter { it != AudioCategory.ALL }) { cat ->
            val label =
              when (cat) {
                AudioCategory.HOMILIES -> strings.audioHomilies
                AudioCategory.CHANTS -> strings.audioChants
                else -> strings.audioVoiceNotes
              }
            FilterChip(
              selected = category == cat,
              onClick = { category = cat },
              label = { Text(label) },
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (title.isNotBlank()) {
            onSave(title, category)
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

private fun formatDuration(totalSec: Int): String {
  val m = totalSec / 60
  val s = totalSec % 60
  return String.format("%02d:%02d", m, s)
}
