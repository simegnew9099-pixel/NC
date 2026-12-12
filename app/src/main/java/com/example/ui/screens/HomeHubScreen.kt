package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.ApprovalStatus
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.ui.components.CovenantTopBar
import com.example.ui.components.OrthodoxCrossIcon
import com.example.ui.components.SectionAccentHeader
import com.example.ui.components.StatusPillBadge
import com.example.ui.i18n.AppStrings

enum class AppRoute(val route: String) {
  HOME("home"),
  LIVE_VOICE("live_voice"),
  CHAT("chat"),
  FILES_LIBRARY("files_library"),
  AUDIO_RECORDINGS("audio_recordings"),
  EXAMS("exams"),
  MY_TOPICS("my_topics"),
}

private data class SanctuaryNavItem(
  val route: AppRoute,
  val label: String,
  val description: String,
  val icon: ImageVector,
  val countBadge: String,
  val testTag: String,
)

@Composable
fun HomeHubScreen(
  user: UserEntity,
  allUsers: List<UserEntity>,
  language: AppLanguage,
  strings: AppStrings,
  voiceParticipantsCount: Int,
  communityMessagesCount: Int,
  documentsCount: Int,
  recordingsCount: Int,
  examsCount: Int,
  topicsCount: Int,
  onToggleLanguage: () -> Unit,
  onSignOut: () -> Unit,
  onNavigate: (AppRoute) -> Unit,
  onUpdateStudentApproval: (String, ApprovalStatus) -> Unit,
) {
  val isTeacher = user.role == UserRole.TEACHER.name
  val studentUsers =
    remember(allUsers) { allUsers.filter { it.role == UserRole.STUDENT.name } }
  val pendingCount =
    remember(studentUsers) {
      studentUsers.count { it.approvalStatus == ApprovalStatus.PENDING.name }
    }
  var showApprovalsDialog by remember { mutableStateOf(false) }

  val navItems =
    listOf(
      SanctuaryNavItem(
        route = AppRoute.LIVE_VOICE,
        label = strings.navLiveVoice,
        description = strings.navLiveVoiceDesc,
        icon = Icons.Rounded.Mic,
        countBadge = "$voiceParticipantsCount",
        testTag = "nav_btn_live_voice",
      ),
      SanctuaryNavItem(
        route = AppRoute.CHAT,
        label = strings.navChat,
        description = strings.navChatDesc,
        icon = Icons.Rounded.Forum,
        countBadge = "$communityMessagesCount",
        testTag = "nav_btn_chat",
      ),
      SanctuaryNavItem(
        route = AppRoute.FILES_LIBRARY,
        label = strings.navFilesLibrary,
        description = strings.navFilesLibraryDesc,
        icon = Icons.Rounded.MenuBook,
        countBadge = "$documentsCount",
        testTag = "nav_btn_files_library",
      ),
      SanctuaryNavItem(
        route = AppRoute.AUDIO_RECORDINGS,
        label = strings.navAudioRecordings,
        description = strings.navAudioRecordingsDesc,
        icon = Icons.Rounded.GraphicEq,
        countBadge = "$recordingsCount",
        testTag = "nav_btn_audio_recordings",
      ),
      SanctuaryNavItem(
        route = AppRoute.EXAMS,
        label = strings.navExams,
        description = strings.navExamsDesc,
        icon = Icons.Rounded.VerifiedUser,
        countBadge = "$examsCount",
        testTag = "nav_btn_exams",
      ),
      SanctuaryNavItem(
        route = AppRoute.MY_TOPICS,
        label = strings.navMyTopics,
        description = strings.navMyTopicsDesc,
        icon = Icons.Rounded.EditNote,
        countBadge = "$topicsCount",
        testTag = "nav_btn_my_topics",
      ),
    )

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      CovenantTopBar(
        title = strings.appName,
        language = language,
        strings = strings,
        onToggleLanguage = onToggleLanguage,
        extraActions = {
          IconButton(
            onClick = onSignOut,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("sign_out_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.Logout,
              contentDescription = strings.signOut,
            )
          }
        },
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .widthIn(max = 840.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Reverent Welcome Banner
        Surface(
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column {
            Box(modifier = Modifier.fillMaxWidth().height(148.dp)) {
              Image(
                painter = painterResource(id = R.drawable.img_orthodox_welcome_banner),
                contentDescription = strings.appName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
              Box(
                modifier =
                  Modifier.fillMaxSize()
                    .background(
                      Brush.verticalGradient(
                        colors = listOf(Color(0x38191C20), Color(0xD91D2127))
                      )
                    )
              )
              Column(
                modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  StatusPillBadge(
                    text = if (isTeacher) strings.roleTeacher else strings.roleStudent,
                    containerColor = Color(0xCC2D333B),
                    contentColor = Color(0xFFF3F4F6),
                    borderColor = Color(0x66D0D5DD),
                  )
                }
                Text(
                  text = "${strings.welcomeBack}, ${user.fullName}",
                  style = MaterialTheme.typography.headlineSmall,
                  color = Color(0xFFF8F9FA),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
            Text(
              text = strings.scriptureQuote,
              style = MaterialTheme.typography.bodySmall,
              fontStyle = FontStyle.Italic,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
          }
        }

        // Teacher Admin Controls Card (Student Approval Controls)
        if (isTeacher) {
          Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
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
                  shape = RoundedCornerShape(10.dp),
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(40.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      imageVector = Icons.Rounded.AdminPanelSettings,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onPrimary,
                    )
                  }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(
                    text = strings.teacherControlsTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = strings.pendingStudentsCount(pendingCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Spacer(modifier = Modifier.width(8.dp))
              Button(
                onClick = { showApprovalsDialog = true },
                shape = MaterialTheme.shapes.small,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.height(42.dp).testTag("open_approvals_button"),
              ) {
                Text(
                  text =
                    if (pendingCount > 0) "${strings.manageApprovals} ($pendingCount)"
                    else strings.manageApprovals
                )
              }
            }
          }
        }

        SectionAccentHeader(title = strings.studySanctuary)

        // 6 Strictly Separate, Clearly Labeled Navigation Buttons -> Dedicated Pages
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
          val columns = if (maxWidth >= 640.dp) 3 else 2
          val rows = navItems.chunked(columns)
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            rows.forEach { rowItems ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                rowItems.forEach { item ->
                  SanctuaryNavCard(
                    item = item,
                    onClick = { onNavigate(item.route) },
                    modifier = Modifier.weight(1f),
                  )
                }
                if (rowItems.size < columns) {
                  repeat(columns - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }

  if (showApprovalsDialog) {
    StudentApprovalsDialog(
      students = studentUsers,
      strings = strings,
      onUpdateApproval = onUpdateStudentApproval,
      onDismiss = { showApprovalsDialog = false },
    )
  }
}

@Composable
private fun SanctuaryNavCard(
  item: SanctuaryNavItem,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    tonalElevation = 1.dp,
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(MaterialTheme.shapes.medium)
        .clickable(onClick = onClick)
        .testTag(item.testTag),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.size(42.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = item.icon,
              contentDescription = item.label,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(22.dp),
            )
          }
        }
        StatusPillBadge(text = item.countBadge)
      }

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          OrthodoxCrossIcon(
            size = 12.dp,
            color = MaterialTheme.colorScheme.tertiary,
            contentDescription = null,
          )
          Text(
            text = item.label,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Text(
          text = item.description,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          minLines = 2,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun StudentApprovalsDialog(
  students: List<UserEntity>,
  strings: AppStrings,
  onUpdateApproval: (String, ApprovalStatus) -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OrthodoxCrossIcon(size = 18.dp, contentDescription = null)
        Text(strings.studentApprovalsTitle, style = MaterialTheme.typography.titleLarge)
      }
    },
    text = {
      if (students.isEmpty()) {
        Text(strings.noUsersFound, style = MaterialTheme.typography.bodyMedium)
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxWidth().height(320.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(students, key = { it.email }) { student ->
            val status =
              ApprovalStatus.entries.firstOrNull { it.name == student.approvalStatus }
                ?: ApprovalStatus.PENDING
            Surface(
              shape = MaterialTheme.shapes.small,
              color = MaterialTheme.colorScheme.surfaceContainer,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(student.fullName, style = MaterialTheme.typography.titleSmall)
                    Text(
                      student.email,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  StatusPillBadge(
                    text =
                      when (status) {
                        ApprovalStatus.APPROVED -> strings.statusApproved
                        ApprovalStatus.PENDING -> strings.statusPending
                        ApprovalStatus.DECLINED -> strings.statusDeclined
                      }
                  )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  if (status != ApprovalStatus.APPROVED) {
                    Button(
                      onClick = { onUpdateApproval(student.email, ApprovalStatus.APPROVED) },
                      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                      modifier =
                        Modifier.height(36.dp).testTag("approve_student_${student.email}"),
                    ) {
                      Icon(
                        Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                      )
                      Spacer(modifier = Modifier.width(4.dp))
                      Text(strings.approveBtn, style = MaterialTheme.typography.labelMedium)
                    }
                  }
                  if (status != ApprovalStatus.DECLINED) {
                    OutlinedButton(
                      onClick = { onUpdateApproval(student.email, ApprovalStatus.DECLINED) },
                      colors =
                        ButtonDefaults.outlinedButtonColors(
                          contentColor = MaterialTheme.colorScheme.error
                        ),
                      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                      modifier =
                        Modifier.height(36.dp).testTag("decline_student_${student.email}"),
                    ) {
                      Icon(
                        Icons.Rounded.Close,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                      )
                      Spacer(modifier = Modifier.width(4.dp))
                      Text(
                        if (status == ApprovalStatus.APPROVED) strings.revokeBtn
                        else strings.declineBtn,
                        style = MaterialTheme.typography.labelMedium,
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text(strings.close) }
    },
  )
}
