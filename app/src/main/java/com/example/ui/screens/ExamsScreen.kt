package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GppMaybe
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Poll
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.AppLanguage
import com.example.data.model.ExamEntity
import com.example.data.model.ExamQuestionEntity
import com.example.data.model.ExamSecurityViolationEntity
import com.example.data.model.ExamSubmissionEntity
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.ui.components.CovenantTopBar
import com.example.ui.components.EmptySanctuaryState
import com.example.ui.components.StatusPillBadge
import com.example.ui.i18n.AppStrings
import com.example.viewmodel.ActiveExamSession
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun ExamsScreen(
  currentUser: UserEntity,
  exams: List<ExamEntity>,
  allQuestions: List<ExamQuestionEntity>,
  submissions: List<ExamSubmissionEntity>,
  violations: List<ExamSecurityViolationEntity>,
  activeSession: ActiveExamSession?,
  violationAlertExamTitle: String?,
  language: AppLanguage,
  strings: AppStrings,
  onToggleLanguage: () -> Unit,
  onBack: () -> Unit,
  onStartExam: (ExamEntity) -> Unit,
  onSelectAnswer: (questionId: Int, optionIndex: Int) -> Unit,
  onSubmitExam: (lockedByViolation: Boolean, reason: String?) -> Unit,
  onFocusLost: (reason: String) -> Unit,
  onClearViolationAlert: () -> Unit,
  onCreateExamOrPoll: (title: String, desc: String, isPoll: Boolean, minutes: Int, questions: List<ExamQuestionEntity>) -> Unit,
) {
  val isTeacher = currentUser.role == UserRole.TEACHER.name
  var showCreateDialog by remember { mutableStateOf(false) }
  var showAuditLogDialog by remember { mutableStateOf(false) }
  var showExitWarningDialog by remember { mutableStateOf(false) }

  // Strict Anti-Cheat Screen-Focus Security during active timed exams
  if (activeSession != null && !activeSession.exam.isPoll) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val windowInfo = LocalWindowInfo.current
    var hadWindowFocus by remember { mutableStateOf(false) }

    BackHandler(enabled = true) { showExitWarningDialog = true }

    DisposableEffect(lifecycleOwner, activeSession.exam.id) {
      val observer = LifecycleEventObserver { _, event ->
        if (event == Lifecycle.Event.ON_STOP) {
          onFocusLost("App minimized or switched away during timed exam")
        }
      }
      lifecycleOwner.lifecycle.addObserver(observer)
      onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(windowInfo.isWindowFocused, showExitWarningDialog, activeSession.exam.id) {
      if (windowInfo.isWindowFocused) {
        hadWindowFocus = true
      } else if (hadWindowFocus && !showExitWarningDialog) {
        // Brief check to distinguish intentional system overlay / app switch from transient layout pass
        delay(350)
        if (!windowInfo.isWindowFocused && !showExitWarningDialog) {
          onFocusLost("Window focus lost (tab/overlay switch) during timed exam")
        }
      }
    }
  }

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      CovenantTopBar(
        title = strings.examsRoomTitle,
        language = language,
        strings = strings,
        onToggleLanguage = onToggleLanguage,
        onBack = {
          if (activeSession != null && !activeSession.exam.isPoll) {
            showExitWarningDialog = true
          } else if (activeSession != null) {
            onSubmitExam(false, null)
          } else {
            onBack()
          }
        },
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      if (activeSession != null) {
        ActiveExamContent(
          session = activeSession,
          language = language,
          strings = strings,
          onSelectAnswer = onSelectAnswer,
          onSubmit = { onSubmitExam(false, null) },
          modifier = Modifier.fillMaxSize().widthIn(max = 840.dp),
        )
      } else {
        Column(
          modifier = Modifier.fillMaxSize().widthIn(max = 840.dp).padding(horizontal = 16.dp),
        ) {
          Spacer(modifier = Modifier.height(12.dp))

          // Security Banner Info
          Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Security,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(strings.focusSecurityBannerTitle, style = MaterialTheme.typography.titleSmall)
                Text(
                  strings.focusSecurityBannerBody,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }

          if (isTeacher) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Button(
                onClick = { showCreateDialog = true },
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.weight(1f).height(44.dp).testTag("create_exam_button"),
              ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.createExamOrPoll, maxLines = 1)
              }
              OutlinedButton(
                onClick = { showAuditLogDialog = true },
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.weight(1f).height(44.dp).testTag("security_audit_button"),
              ) {
                Icon(
                  Icons.Rounded.GppMaybe,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("${strings.securityAuditLog} (${violations.size})", maxLines = 1)
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          if (exams.isEmpty()) {
            EmptySanctuaryState(title = strings.examsRoomTitle)
          } else {
            LazyColumn(
              contentPadding = PaddingValues(bottom = 16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier.fillMaxSize(),
            ) {
              items(exams, key = { it.id }) { exam ->
                val questions = allQuestions.filter { it.examId == exam.id }
                val userSubmission =
                  submissions.firstOrNull {
                    it.examId == exam.id && it.studentEmail == currentUser.email
                  }
                val pollSubmissions =
                  if (exam.isPoll) submissions.filter { it.examId == exam.id } else emptyList()

                ExamListItemCard(
                  exam = exam,
                  questions = questions,
                  userSubmission = userSubmission,
                  pollSubmissions = pollSubmissions,
                  language = language,
                  strings = strings,
                  onBegin = { onStartExam(exam) },
                )
              }
            }
          }
        }
      }
    }
  }

  if (showExitWarningDialog) {
    AlertDialog(
      onDismissRequest = { showExitWarningDialog = false },
      icon = {
        Icon(
          Icons.Rounded.Lock,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.error,
        )
      },
      title = { Text(strings.exitExamWarningTitle) },
      text = { Text(strings.exitExamWarningBody) },
      confirmButton = {
        Button(
          onClick = {
            showExitWarningDialog = false
            onFocusLost("Student exited active timed exam screen")
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
        ) {
          Text(strings.submitAndExit)
        }
      },
      dismissButton = {
        OutlinedButton(onClick = { showExitWarningDialog = false }) {
          Text(strings.stayInExam)
        }
      },
    )
  }

  if (violationAlertExamTitle != null) {
    AlertDialog(
      onDismissRequest = onClearViolationAlert,
      icon = {
        Icon(
          Icons.Rounded.GppMaybe,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.error,
        )
      },
      title = { Text(strings.violationAlertTitle) },
      text = { Text("$violationAlertExamTitle\n\n${strings.violationAlertBody}") },
      confirmButton = {
        Button(onClick = onClearViolationAlert) { Text(strings.close) }
      },
    )
  }

  if (showAuditLogDialog) {
    SecurityAuditLogDialog(
      violations = violations,
      strings = strings,
      onDismiss = { showAuditLogDialog = false },
    )
  }

  if (showCreateDialog) {
    CreateExamDialog(
      strings = strings,
      onCreate = { title, desc, isPoll, min, qs ->
        onCreateExamOrPoll(title, desc, isPoll, min, qs)
        showCreateDialog = false
      },
      onDismiss = { showCreateDialog = false },
    )
  }
}

@Composable
private fun ExamListItemCard(
  exam: ExamEntity,
  questions: List<ExamQuestionEntity>,
  userSubmission: ExamSubmissionEntity?,
  pollSubmissions: List<ExamSubmissionEntity>,
  language: AppLanguage,
  strings: AppStrings,
  onBegin: () -> Unit,
) {
  val title = if (language == AppLanguage.AM) exam.titleAm else exam.title
  val description = if (language == AppLanguage.AM) exam.descriptionAm else exam.description

  Surface(
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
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
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = if (exam.isPoll) Icons.Rounded.Poll else Icons.Rounded.Timer,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
          StatusPillBadge(text = if (exam.isPoll) strings.pollBadge else strings.examBadge)
        }
        StatusPillBadge(
          text =
            if (exam.isPoll) strings.questionsCount(questions.size)
            else "${strings.minutesLabel(exam.durationMinutes)} · ${strings.questionsCount(questions.size)}"
        )
      }

      Text(text = title, style = MaterialTheme.typography.titleMedium)
      Text(
        text = description,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      if (userSubmission != null) {
        if (exam.isPoll && questions.isNotEmpty()) {
          val q = questions.first()
          val opts =
            (if (language == AppLanguage.AM) q.optionsAmPipeSeparated else q.optionsPipeSeparated)
              .split("|")
          val totalVotes = pollSubmissions.size.coerceAtLeast(1)
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            opts.forEachIndexed { idx, optLabel ->
              val count =
                pollSubmissions.count { sub ->
                  sub.selectedAnswersCsv.contains("${q.id}:$idx")
                }
              val pct = count.toFloat() / totalVotes
              Column {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(optLabel, style = MaterialTheme.typography.bodySmall)
                  Text("${(pct * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
                }
                LinearProgressIndicator(
                  progress = { pct },
                  modifier = Modifier.fillMaxWidth().height(6.dp),
                )
              }
            }
          }
        } else {
          Surface(
            shape = MaterialTheme.shapes.small,
            color =
              if (userSubmission.lockedByViolation) MaterialTheme.colorScheme.errorContainer
              else MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector =
                    if (userSubmission.lockedByViolation) Icons.Rounded.Lock
                    else Icons.Rounded.CheckCircle,
                  contentDescription = null,
                  tint =
                    if (userSubmission.lockedByViolation) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text =
                    strings.completedScore(
                      userSubmission.score,
                      userSubmission.totalQuestions,
                    ),
                  style = MaterialTheme.typography.titleSmall,
                )
              }
              if (userSubmission.lockedByViolation) {
                StatusPillBadge(
                  text = strings.lockedViolationBadge,
                  containerColor = MaterialTheme.colorScheme.errorContainer,
                  contentColor = MaterialTheme.colorScheme.onErrorContainer,
                )
              }
            }
          }
        }
      } else {
        Button(
          onClick = onBegin,
          shape = MaterialTheme.shapes.small,
          modifier = Modifier.fillMaxWidth().height(44.dp).testTag("begin_exam_${exam.id}"),
        ) {
          Text(if (exam.isPoll) strings.viewPoll else strings.startExam)
        }
      }
    }
  }
}

@Composable
private fun ActiveExamContent(
  session: ActiveExamSession,
  language: AppLanguage,
  strings: AppStrings,
  onSelectAnswer: (Int, Int) -> Unit,
  onSubmit: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val title = if (language == AppLanguage.AM) session.exam.titleAm else session.exam.title
  val min = session.remainingSeconds / 60
  val sec = session.remainingSeconds % 60
  val formattedTime = String.format("%02d:%02d", min, sec)

  Column(
    modifier = modifier.padding(16.dp).verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    if (!session.exam.isPoll) {
      Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.errorContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f),
          ) {
            Icon(
              imageVector = Icons.Rounded.Security,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.error,
            )
            Column {
              Text(
                text = strings.focusSecurityBannerTitle,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
              )
              Text(
                text = strings.focusSecurityBannerBody,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
              )
            }
          }
          Spacer(modifier = Modifier.width(8.dp))
          StatusPillBadge(
            text = strings.timeRemaining(formattedTime),
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.error,
          )
        }
      }
    }

    Text(text = title, style = MaterialTheme.typography.headlineSmall)

    session.questions.forEachIndexed { qIndex, question ->
      val prompt = if (language == AppLanguage.AM) question.promptAm else question.prompt
      val options =
        (if (language == AppLanguage.AM) question.optionsAmPipeSeparated
          else question.optionsPipeSeparated)
          .split("|")
      val selected = session.selectedAnswers[question.id]

      Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "${qIndex + 1}. $prompt",
            style = MaterialTheme.typography.titleSmall,
          )
          options.forEachIndexed { optIdx, optText ->
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier =
                Modifier.fillMaxWidth()
                  .clip(MaterialTheme.shapes.small)
                  .clickable { onSelectAnswer(question.id, optIdx) }
                  .padding(vertical = 4.dp, horizontal = 4.dp),
            ) {
              RadioButton(
                selected = selected == optIdx,
                onClick = { onSelectAnswer(question.id, optIdx) },
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(text = optText, style = MaterialTheme.typography.bodyMedium)
            }
          }
        }
      }
    }

    Button(
      onClick = onSubmit,
      shape = MaterialTheme.shapes.small,
      modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_active_exam_button"),
    ) {
      Text(if (session.exam.isPoll) strings.submitVote else strings.submitExam)
    }
  }
}

@Composable
private fun SecurityAuditLogDialog(
  violations: List<ExamSecurityViolationEntity>,
  strings: AppStrings,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(strings.securityAuditLog) },
    text = {
      if (violations.isEmpty()) {
        Text(strings.noViolationsLogged)
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxWidth().height(280.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(violations, key = { it.id }) { v ->
            val timeStr =
              SimpleDateFormat("MMM d, HH:mm:ss", Locale.getDefault()).format(Date(v.timestamp))
            Surface(
              shape = MaterialTheme.shapes.small,
              color = MaterialTheme.colorScheme.errorContainer,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(10.dp)) {
                Text(
                  text = "${v.studentName} (${v.studentEmail})",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                )
                Text(
                  text = v.examTitle,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                )
                Text(
                  text = "${v.reason} · ${v.actionTaken} · $timeStr",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                )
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

@Composable
private fun CreateExamDialog(
  strings: AppStrings,
  onCreate: (String, String, Boolean, Int, List<ExamQuestionEntity>) -> Unit,
  onDismiss: () -> Unit,
) {
  var title by remember { mutableStateOf("") }
  var desc by remember { mutableStateOf("") }
  var isPoll by remember { mutableStateOf(false) }
  var durationMin by remember { mutableIntStateOf(10) }

  var prompt by remember { mutableStateOf("") }
  val options = remember { mutableStateListOf("", "", "") }
  var correctIdx by remember { mutableIntStateOf(0) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(strings.createExamOrPoll) },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text(strings.examTitleHint) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = desc,
          onValueChange = { desc = it },
          label = { Text(strings.examDescHint) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(strings.isPollToggle, style = MaterialTheme.typography.bodySmall)
          Switch(checked = isPoll, onCheckedChange = { isPoll = it })
        }
        if (!isPoll) {
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(5, 10, 20).forEach { m ->
              FilterChip(
                selected = durationMin == m,
                onClick = { durationMin = m },
                label = { Text(strings.minutesLabel(m)) },
              )
            }
          }
        }
        OutlinedTextField(
          value = prompt,
          onValueChange = { prompt = it },
          label = { Text(strings.questionPromptHint) },
          modifier = Modifier.fillMaxWidth(),
        )
        options.forEachIndexed { idx, value ->
          OutlinedTextField(
            value = value,
            onValueChange = { options[idx] = it },
            label = { Text(strings.optionLabel(idx)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        }
        if (!isPoll) {
          Text(strings.correctOptionIndex, style = MaterialTheme.typography.labelMedium)
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            options.indices.forEach { idx ->
              FilterChip(
                selected = correctIdx == idx,
                onClick = { correctIdx = idx },
                label = { Text("${idx + 1}") },
              )
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val validOpts = options.map { it.trim() }.filter { it.isNotBlank() }
          if (title.isNotBlank() && prompt.isNotBlank() && validOpts.size >= 2) {
            val joined = validOpts.joinToString("|")
            val question =
              ExamQuestionEntity(
                examId = 0,
                prompt = prompt.trim(),
                promptAm = prompt.trim(),
                optionsPipeSeparated = joined,
                optionsAmPipeSeparated = joined,
                correctIndex = if (isPoll) -1 else correctIdx.coerceIn(0, validOpts.lastIndex),
              )
            onCreate(
              title,
              desc.ifBlank { title },
              isPoll,
              durationMin,
              listOf(question),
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
