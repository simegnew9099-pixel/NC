package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.AppLanguage
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.data.model.VoiceParticipantEntity
import com.example.data.model.VoiceRoomMessageEntity
import com.example.ui.components.CovenantTopBar
import com.example.ui.components.OrthodoxCrossIcon
import com.example.ui.components.SectionAccentHeader
import com.example.ui.components.StatusPillBadge
import com.example.ui.i18n.AppStrings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LiveVoiceScreen(
  currentUser: UserEntity,
  participants: List<VoiceParticipantEntity>,
  voiceMessages: List<VoiceRoomMessageEntity>,
  language: AppLanguage,
  strings: AppStrings,
  onToggleLanguage: () -> Unit,
  onBack: () -> Unit,
  onToggleSelfMic: () -> Unit,
  onToggleSelfHand: () -> Unit,
  onTeacherSetParticipantMic: (Int, Boolean) -> Unit,
  onSendVoiceMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  val isTeacher = currentUser.role == UserRole.TEACHER.name
  val self = participants.firstOrNull { it.isSelf }
  var messageDraft by remember { mutableStateOf("") }
  val chatListState = rememberLazyListState()

  val micPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { _ ->
      onToggleSelfMic()
    }

  LaunchedEffect(voiceMessages.size) {
    if (voiceMessages.isNotEmpty()) {
      chatListState.animateScrollToItem(voiceMessages.size - 1)
    }
  }

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      CovenantTopBar(
        title = strings.liveVoiceRoomTitle,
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
        Spacer(modifier = Modifier.height(12.dp))

        // Live Session Topic Header
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            OrthodoxCrossIcon(size = 20.dp, contentDescription = null)
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = strings.liveTopicBanner,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
              Spacer(modifier = Modifier.height(4.dp))
              StatusPillBadge(text = strings.participantsCount(participants.size))
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Participants Stage (Horizontal adaptive row so built-in live chat below stays spacious)
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          contentPadding = PaddingValues(vertical = 2.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          items(participants, key = { it.id }) { participant ->
            VoiceParticipantCard(
              participant = participant,
              isTeacherViewer = isTeacher,
              strings = strings,
              onTeacherToggleMic = {
                onTeacherSetParticipantMic(participant.id, !participant.isMuted)
              },
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Mic & Raise Hand Action Bar
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          val isMuted = self?.isMuted ?: true
          val handRaised = self?.handRaised ?: false

          Button(
            onClick = {
              val hasAudioPerm =
                ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                  PackageManager.PERMISSION_GRANTED
              if (isMuted && !hasAudioPerm) {
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
              } else {
                onToggleSelfMic()
              }
            },
            colors =
              ButtonDefaults.buttonColors(
                containerColor =
                  if (isMuted) MaterialTheme.colorScheme.surfaceContainerHigh
                  else MaterialTheme.colorScheme.primary,
                contentColor =
                  if (isMuted) MaterialTheme.colorScheme.onSurface
                  else MaterialTheme.colorScheme.onPrimary,
              ),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.weight(1f).height(48.dp).testTag("voice_mute_toggle_button"),
          ) {
            Icon(
              imageVector = if (isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (isMuted) strings.unmuteMic else strings.muteMic)
          }

          OutlinedButton(
            onClick = onToggleSelfHand,
            colors =
              ButtonDefaults.outlinedButtonColors(
                containerColor =
                  if (handRaised) MaterialTheme.colorScheme.primaryContainer
                  else MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
              ),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.weight(1f).height(48.dp).testTag("voice_raise_hand_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.PanTool,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (handRaised) strings.lowerHand else strings.raiseHand)
          }
        }

        Spacer(modifier = Modifier.height(14.dp))
        SectionAccentHeader(title = strings.liveVoiceChatHeader)
        Spacer(modifier = Modifier.height(8.dp))

        // Built-in Live Text Chat Box inside this exact Live Voice Room
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier.weight(1f).fillMaxWidth(),
        ) {
          Column(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
              state = chatListState,
              contentPadding = PaddingValues(12.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.weight(1f).fillMaxWidth(),
            ) {
              items(voiceMessages, key = { it.id }) { msg ->
                VoiceChatBubble(msg = msg, strings = strings)
              }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
              modifier = Modifier.fillMaxWidth().padding(8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedTextField(
                value = messageDraft,
                onValueChange = { messageDraft = it },
                placeholder = {
                  Text(
                    strings.typeVoiceMessageHint,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("voice_chat_input"),
              )
              IconButton(
                onClick = {
                  if (messageDraft.isNotBlank()) {
                    onSendVoiceMessage(messageDraft)
                    messageDraft = ""
                  }
                },
                modifier =
                  Modifier.minimumInteractiveComponentSize().testTag("voice_chat_send_button"),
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

        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }
}

@Composable
private fun VoiceParticipantCard(
  participant: VoiceParticipantEntity,
  isTeacherViewer: Boolean,
  strings: AppStrings,
  onTeacherToggleMic: () -> Unit,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "speaker_pulse")
  val pulseScale by
    infiniteTransition.animateFloat(
      initialValue = 1f,
      targetValue = if (participant.isSpeaking) 1.09f else 1f,
      animationSpec =
        infiniteRepeatable(animation = tween(750), repeatMode = RepeatMode.Reverse),
      label = "pulse_scale",
    )

  Surface(
    shape = MaterialTheme.shapes.medium,
    color =
      if (participant.isSpeaking) MaterialTheme.colorScheme.primaryContainer
      else MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = if (participant.isSpeaking) 1.5.dp else 1.dp,
        color =
          if (participant.isSpeaking) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.outlineVariant,
      ),
    modifier = Modifier.width(156.dp),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Surface(
        shape = CircleShape,
        color =
          if (participant.isSpeaking) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.size(46.dp).scale(pulseScale),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector =
              when {
                participant.isSpeaking -> Icons.Rounded.GraphicEq
                participant.isMuted -> Icons.Rounded.MicOff
                else -> Icons.Rounded.Mic
              },
            contentDescription = participant.name,
            tint =
              if (participant.isSpeaking) MaterialTheme.colorScheme.onPrimary
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Text(
        text = participant.name,
        style = MaterialTheme.typography.titleSmall,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )

      Text(
        text =
          if (participant.role == UserRole.TEACHER.name) strings.roleTeacher
          else strings.roleStudent,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        StatusPillBadge(
          text =
            when {
              participant.handRaised -> strings.handRaisedBadge
              participant.isSpeaking -> strings.speakingNow
              else -> strings.mutedBadge
            },
          containerColor =
            if (participant.handRaised) MaterialTheme.colorScheme.tertiaryContainer
            else MaterialTheme.colorScheme.surfaceContainer,
        )
      }

      if (isTeacherViewer && !participant.isSelf) {
        TextButton(
          onClick = onTeacherToggleMic,
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
          modifier = Modifier.height(30.dp),
        ) {
          Text(
            text = if (participant.isMuted) strings.grantMic else strings.muteUser,
            style = MaterialTheme.typography.labelSmall,
          )
        }
      }
    }
  }
}

@Composable
private fun VoiceChatBubble(msg: VoiceRoomMessageEntity, strings: AppStrings) {
  val timeText = remember(msg.timestamp) {
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(msg.timestamp))
  }
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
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
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          if (msg.senderRole == UserRole.TEACHER.name) {
            StatusPillBadge(text = strings.roleTeacher)
          }
        }
        Text(
          text = timeText,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Text(
        text = msg.content,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}
