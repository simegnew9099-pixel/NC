package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.model.ApprovalStatus
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.AppRoute
import com.example.ui.screens.ApprovalGateScreen
import com.example.ui.screens.AudioRecordingsScreen
import com.example.ui.screens.CommunityChatScreen
import com.example.ui.screens.ExamsScreen
import com.example.ui.screens.FilesLibraryScreen
import com.example.ui.screens.HomeHubScreen
import com.example.ui.screens.LiveVoiceScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MyTopicsScreen
import com.example.ui.theme.NewCovenantTheme
import com.example.viewmodel.CovenantViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val vm: CovenantViewModel = viewModel()
      val language by vm.language.collectAsStateWithLifecycle()
      NewCovenantTheme(language = language) { TheNewCovenantApp(vm = vm) }
    }
  }
}

@Composable
fun TheNewCovenantApp(vm: CovenantViewModel) {
  val isInitialized by vm.isInitialized.collectAsStateWithLifecycle()
  val language by vm.language.collectAsStateWithLifecycle()
  val strings = stringsFor(language)
  val currentUser by vm.currentUser.collectAsStateWithLifecycle()
  val authError by vm.authError.collectAsStateWithLifecycle()

  if (!isInitialized) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      CircularProgressIndicator()
    }
    return
  }

  val user = currentUser
  if (user == null) {
    LoginScreen(
      language = language,
      strings = strings,
      authError = authError,
      onToggleLanguage = vm::toggleLanguage,
      onLogin = vm::login,
      onRegisterStudent = vm::registerStudent,
      onTeacherQuickLogin = vm::loginAsTeacherAdmin,
      onDemoStudentQuickLogin = vm::loginAsDemoStudent,
      onClearError = vm::clearAuthError,
    )
    return
  }

  if (user.approvalStatus != ApprovalStatus.APPROVED.name) {
    ApprovalGateScreen(
      user = user,
      language = language,
      strings = strings,
      onToggleLanguage = vm::toggleLanguage,
      onSignOut = vm::logout,
    )
    return
  }

  val navController = rememberNavController()
  val allUsers by vm.allUsers.collectAsStateWithLifecycle()
  val voiceParticipants by vm.voiceParticipants.collectAsStateWithLifecycle()
  val voiceMessages by vm.voiceMessages.collectAsStateWithLifecycle()
  val communityMessages by vm.communityMessages.collectAsStateWithLifecycle()
  val documents by vm.studyDocuments.collectAsStateWithLifecycle()
  val recordings by vm.audioRecordings.collectAsStateWithLifecycle()
  val playingAudioId by vm.playingAudioId.collectAsStateWithLifecycle()
  val playbackProgress by vm.playbackProgress.collectAsStateWithLifecycle()
  val isRecording by vm.isRecording.collectAsStateWithLifecycle()
  val recordingSeconds by vm.recordingSeconds.collectAsStateWithLifecycle()
  val pendingRecordedFile by vm.pendingRecordedFile.collectAsStateWithLifecycle()
  val exams by vm.exams.collectAsStateWithLifecycle()
  val examQuestions by vm.examQuestions.collectAsStateWithLifecycle()
  val examSubmissions by vm.examSubmissions.collectAsStateWithLifecycle()
  val examViolations by vm.examViolations.collectAsStateWithLifecycle()
  val activeExamSession by vm.activeExamSession.collectAsStateWithLifecycle()
  val violationAlertExamTitle by vm.violationAlertMessage.collectAsStateWithLifecycle()
  val studyTopics by vm.studyTopics.collectAsStateWithLifecycle()

  NavHost(navController = navController, startDestination = AppRoute.HOME.route) {
    composable(AppRoute.HOME.route) {
      HomeHubScreen(
        user = user,
        allUsers = allUsers,
        language = language,
        strings = strings,
        voiceParticipantsCount = voiceParticipants.size,
        communityMessagesCount = communityMessages.size,
        documentsCount = documents.size,
        recordingsCount = recordings.size,
        examsCount = exams.size,
        topicsCount = studyTopics.size,
        onToggleLanguage = vm::toggleLanguage,
        onSignOut = vm::logout,
        onNavigate = { target -> navController.navigate(target.route) },
        onUpdateStudentApproval = vm::setStudentApproval,
      )
    }

    composable(AppRoute.LIVE_VOICE.route) {
      LiveVoiceScreen(
        currentUser = user,
        participants = voiceParticipants,
        voiceMessages = voiceMessages,
        language = language,
        strings = strings,
        onToggleLanguage = vm::toggleLanguage,
        onBack = { navController.popBackStack() },
        onToggleSelfMic = vm::toggleSelfMic,
        onToggleSelfHand = vm::toggleSelfHand,
        onTeacherSetParticipantMic = vm::setParticipantMic,
        onSendVoiceMessage = vm::sendVoiceMessage,
      )
    }

    composable(AppRoute.CHAT.route) {
      CommunityChatScreen(
        currentUser = user,
        messages = communityMessages,
        language = language,
        strings = strings,
        onToggleLanguage = vm::toggleLanguage,
        onBack = { navController.popBackStack() },
        onSendMessage = vm::sendCommunityMessage,
      )
    }

    composable(AppRoute.FILES_LIBRARY.route) {
      FilesLibraryScreen(
        currentUser = user,
        documents = documents,
        language = language,
        strings = strings,
        onToggleLanguage = vm::toggleLanguage,
        onBack = { navController.popBackStack() },
        onAddDocument = vm::addDocument,
        onDeleteDocument = vm::deleteDocument,
      )
    }

    composable(AppRoute.AUDIO_RECORDINGS.route) {
      AudioRecordingsScreen(
        currentUser = user,
        recordings = recordings,
        playingAudioId = playingAudioId,
        playbackProgress = playbackProgress,
        isRecording = isRecording,
        recordingSeconds = recordingSeconds,
        hasPendingRecording = pendingRecordedFile != null,
        language = language,
        strings = strings,
        onToggleLanguage = vm::toggleLanguage,
        onBack = { navController.popBackStack() },
        onTogglePlay = vm::togglePlayRecording,
        onStartRecording = vm::startRecording,
        onStopRecording = vm::stopRecordingForSave,
        onSaveRecording = vm::saveRecordedVoiceNote,
        onDismissPendingRecording = vm::dismissPendingRecording,
        onDeleteRecording = vm::deleteRecording,
      )
    }

    composable(AppRoute.EXAMS.route) {
      ExamsScreen(
        currentUser = user,
        exams = exams,
        allQuestions = examQuestions,
        submissions = examSubmissions,
        violations = examViolations,
        activeSession = activeExamSession,
        violationAlertExamTitle = violationAlertExamTitle,
        language = language,
        strings = strings,
        onToggleLanguage = vm::toggleLanguage,
        onBack = { navController.popBackStack() },
        onStartExam = vm::startExam,
        onSelectAnswer = vm::selectExamAnswer,
        onSubmitExam = vm::submitActiveExam,
        onFocusLost = vm::onExamFocusLost,
        onClearViolationAlert = vm::clearViolationAlert,
        onCreateExamOrPoll = vm::createExamOrPoll,
      )
    }

    composable(AppRoute.MY_TOPICS.route) {
      MyTopicsScreen(
        currentUser = user,
        topics = studyTopics,
        language = language,
        strings = strings,
        onToggleLanguage = vm::toggleLanguage,
        onBack = { navController.popBackStack() },
        onSaveTopic = vm::saveStudyTopic,
        onDeleteTopic = vm::deleteStudyTopic,
      )
    }
  }
}
