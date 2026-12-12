package com.example.viewmodel

import android.app.Application
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CovenantDatabase
import com.example.data.local.SessionPreferences
import com.example.data.model.AppLanguage
import com.example.data.model.ApprovalStatus
import com.example.data.model.AudioCategory
import com.example.data.model.AudioRecordingEntity
import com.example.data.model.ExamEntity
import com.example.data.model.ExamQuestionEntity
import com.example.data.model.ExamSecurityViolationEntity
import com.example.data.model.ExamSubmissionEntity
import com.example.data.model.StudyDocumentEntity
import com.example.data.model.StudyTopicEntity
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.data.repository.CovenantRepository
import java.io.File
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ActiveExamSession(
  val exam: ExamEntity,
  val questions: List<ExamQuestionEntity>,
  val selectedAnswers: Map<Int, Int>,
  val remainingSeconds: Int,
)

class CovenantViewModel(application: Application) : AndroidViewModel(application) {
  private val db = CovenantDatabase.getInstance(application)
  private val prefs = SessionPreferences(application)
  private val repository = CovenantRepository(application, db, prefs)

  val language: StateFlow<AppLanguage> =
    repository.appLanguage.stateIn(viewModelScope, SharingStarted.Eagerly, AppLanguage.EN)

  val allUsers: StateFlow<List<UserEntity>> =
    repository.allUsers.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val currentUser: StateFlow<UserEntity?> =
    combine(repository.loggedInEmail, allUsers) { email, users ->
        if (email == null) null else users.firstOrNull { it.email == email }
      }
      .stateIn(viewModelScope, SharingStarted.Eagerly, null)

  val voiceParticipants =
    repository.voiceParticipants.stateIn(
      viewModelScope,
      SharingStarted.WhileSubscribed(5000),
      emptyList(),
    )
  val voiceMessages =
    repository.voiceMessages.stateIn(
      viewModelScope,
      SharingStarted.WhileSubscribed(5000),
      emptyList(),
    )
  val communityMessages =
    repository.communityMessages.stateIn(
      viewModelScope,
      SharingStarted.WhileSubscribed(5000),
      emptyList(),
    )
  val studyDocuments =
    repository.studyDocuments.stateIn(
      viewModelScope,
      SharingStarted.WhileSubscribed(5000),
      emptyList(),
    )
  val audioRecordings =
    repository.audioRecordings.stateIn(
      viewModelScope,
      SharingStarted.WhileSubscribed(5000),
      emptyList(),
    )
  val exams =
    repository.exams.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
  val examQuestions =
    repository.examQuestions.stateIn(
      viewModelScope,
      SharingStarted.WhileSubscribed(5000),
      emptyList(),
    )
  val examSubmissions =
    repository.examSubmissions.stateIn(
      viewModelScope,
      SharingStarted.WhileSubscribed(5000),
      emptyList(),
    )
  val examViolations =
    repository.examViolations.stateIn(
      viewModelScope,
      SharingStarted.WhileSubscribed(5000),
      emptyList(),
    )
  val studyTopics =
    repository.studyTopics.stateIn(
      viewModelScope,
      SharingStarted.WhileSubscribed(5000),
      emptyList(),
    )

  private val _authError = MutableStateFlow<String?>(null)
  val authError: StateFlow<String?> = _authError.asStateFlow()

  private val _isInitialized = MutableStateFlow(false)
  val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

  // Audio Playback State
  private var mediaPlayer: MediaPlayer? = null
  private var playbackProgressJob: Job? = null
  private val _playingAudioId = MutableStateFlow<Int?>(null)
  val playingAudioId: StateFlow<Int?> = _playingAudioId.asStateFlow()

  private val _playbackProgress = MutableStateFlow(0f)
  val playbackProgress: StateFlow<Float> = _playbackProgress.asStateFlow()

  // Audio Recording State
  private var mediaRecorder: MediaRecorder? = null
  private var recordingTimerJob: Job? = null
  private var currentRecordingFile: File? = null
  private val _isRecording = MutableStateFlow(false)
  val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

  private val _recordingSeconds = MutableStateFlow(0)
  val recordingSeconds: StateFlow<Int> = _recordingSeconds.asStateFlow()

  private val _pendingRecordedFile = MutableStateFlow<Pair<File, Int>?>(null)
  val pendingRecordedFile: StateFlow<Pair<File, Int>?> = _pendingRecordedFile.asStateFlow()

  // Exam & Focus Security State
  private val _activeExamSession = MutableStateFlow<ActiveExamSession?>(null)
  val activeExamSession: StateFlow<ActiveExamSession?> = _activeExamSession.asStateFlow()
  private var examTimerJob: Job? = null

  private val _violationAlertMessage = MutableStateFlow<String?>(null)
  val violationAlertMessage: StateFlow<String?> = _violationAlertMessage.asStateFlow()

  init {
    viewModelScope.launch {
      repository.ensureSeeded()
      _isInitialized.value = true
    }
  }

  fun toggleLanguage() {
    viewModelScope.launch {
      val next = if (language.value == AppLanguage.EN) AppLanguage.AM else AppLanguage.EN
      repository.setLanguage(next)
    }
  }

  fun clearAuthError() {
    _authError.value = null
  }

  fun login(email: String, password: String) {
    viewModelScope.launch {
      _authError.value = null
      val res = repository.login(email, password)
      if (res.isFailure) {
        _authError.value = res.exceptionOrNull()?.message ?: "INVALID_CREDENTIALS"
      }
    }
  }

  fun loginAsTeacherAdmin() {
    viewModelScope.launch {
      _authError.value = null
      repository.quickLoginTeacher()
    }
  }

  fun loginAsDemoStudent() {
    viewModelScope.launch {
      _authError.value = null
      repository.quickLoginDemoStudent()
    }
  }

  fun registerStudent(fullName: String, email: String, password: String) {
    viewModelScope.launch {
      _authError.value = null
      val res = repository.registerStudent(fullName, email, password)
      if (res.isFailure) {
        _authError.value = res.exceptionOrNull()?.message ?: "EMAIL_EXISTS"
      }
    }
  }

  fun logout() {
    viewModelScope.launch {
      stopPlayback()
      cancelRecordingIfActive()
      _activeExamSession.value = null
      examTimerJob?.cancel()
      repository.logout()
    }
  }

  fun setStudentApproval(email: String, status: ApprovalStatus) {
    viewModelScope.launch { repository.setUserApproval(email, status) }
  }

  // Live Voice Actions
  fun toggleSelfMic() {
    val self = voiceParticipants.value.firstOrNull { it.isSelf } ?: return
    viewModelScope.launch { repository.toggleParticipantMic(self.id, !self.isMuted) }
  }

  fun setParticipantMic(id: Int, muted: Boolean) {
    viewModelScope.launch { repository.toggleParticipantMic(id, muted) }
  }

  fun toggleSelfHand() {
    val self = voiceParticipants.value.firstOrNull { it.isSelf } ?: return
    viewModelScope.launch { repository.toggleParticipantHand(self.id, !self.handRaised) }
  }

  fun sendVoiceMessage(content: String) {
    val user = currentUser.value ?: return
    if (content.isBlank()) return
    viewModelScope.launch { repository.sendVoiceMessage(user.fullName, user.role, content) }
  }

  // General Community Chat Actions
  fun sendCommunityMessage(category: String, content: String, isAnnouncement: Boolean) {
    val user = currentUser.value ?: return
    if (content.isBlank()) return
    viewModelScope.launch {
      repository.sendCommunityMessage(
        senderName = user.fullName,
        senderRole = user.role,
        category = category,
        content = content,
        isPinnedAnnouncement = isAnnouncement && user.role == UserRole.TEACHER.name,
      )
    }
  }

  // Files Library Actions
  fun addDocument(
    title: String,
    category: String,
    fileType: String,
    content: String,
    sizeLabel: String = "24 KB",
    localUriString: String = "",
  ) {
    val user = currentUser.value ?: return
    viewModelScope.launch {
      repository.addDocument(
        StudyDocumentEntity(
          title = title.trim(),
          titleAm = title.trim(),
          category = category,
          fileType = fileType,
          fileSizeLabel = sizeLabel,
          authorName = user.fullName,
          summary = content.trim().take(120),
          summaryAm = content.trim().take(120),
          fullContent = content.trim(),
          localUriString = localUriString,
        )
      )
    }
  }

  fun deleteDocument(id: Int) {
    viewModelScope.launch { repository.deleteDocument(id) }
  }

  // Audio Playback & Recording
  fun togglePlayRecording(recording: AudioRecordingEntity) {
    if (_playingAudioId.value == recording.id) {
      stopPlayback()
      return
    }
    stopPlayback()
    try {
      val file = File(recording.filePath)
      if (!file.exists()) return
      val mp =
        MediaPlayer().apply {
          setDataSource(file.absolutePath)
          prepare()
          setOnCompletionListener { stopPlayback() }
          start()
        }
      mediaPlayer = mp
      _playingAudioId.value = recording.id
      playbackProgressJob =
        viewModelScope.launch {
          while (_playingAudioId.value == recording.id) {
            val player = mediaPlayer ?: break
            val duration = player.duration.coerceAtLeast(1)
            _playbackProgress.value = (player.currentPosition.toFloat() / duration).coerceIn(0f, 1f)
            delay(150)
          }
        }
    } catch (_: Exception) {
      stopPlayback()
    }
  }

  fun stopPlayback() {
    playbackProgressJob?.cancel()
    playbackProgressJob = null
    try {
      mediaPlayer?.stop()
    } catch (_: Exception) {}
    try {
      mediaPlayer?.release()
    } catch (_: Exception) {}
    mediaPlayer = null
    _playingAudioId.value = null
    _playbackProgress.value = 0f
  }

  fun startRecording() {
    if (_isRecording.value) return
    val app = getApplication<Application>()
    val dir = File(app.filesDir, "recordings").apply { mkdirs() }
    val outFile = File(dir, "voice_note_${System.currentTimeMillis()}.m4a")
    currentRecordingFile = outFile
    _recordingSeconds.value = 0
    _isRecording.value = true

    try {
      val recorder =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
          MediaRecorder(app)
        } else {
          @Suppress("DEPRECATION") MediaRecorder()
        }
      recorder.apply {
        setAudioSource(MediaRecorder.AudioSource.MIC)
        setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
        setOutputFile(outFile.absolutePath)
        prepare()
        start()
      }
      mediaRecorder = recorder
    } catch (_: Exception) {
      // If emulator audio input is unavailable, still track elapsed voice note fallback cleanly
      mediaRecorder = null
    }

    recordingTimerJob =
      viewModelScope.launch {
        while (_isRecording.value) {
          delay(1000)
          _recordingSeconds.value += 1
        }
      }
  }

  fun stopRecordingForSave() {
    if (!_isRecording.value) return
    recordingTimerJob?.cancel()
    recordingTimerJob = null
    _isRecording.value = false
    val seconds = _recordingSeconds.value.coerceAtLeast(1)
    try {
      mediaRecorder?.stop()
    } catch (_: Exception) {}
    try {
      mediaRecorder?.release()
    } catch (_: Exception) {}
    mediaRecorder = null

    val file = currentRecordingFile
    if (file != null && file.exists() && file.length() > 0) {
      _pendingRecordedFile.value = file to seconds
    } else if (file != null) {
      // Create minimal fallback WAV if hardware mic produced no bytes in virtual preview
      createSilentPlaceholderWav(file, seconds)
      _pendingRecordedFile.value = file to seconds
    }
  }

  fun dismissPendingRecording() {
    _pendingRecordedFile.value = null
  }

  fun saveRecordedVoiceNote(title: String, category: AudioCategory) {
    val user = currentUser.value ?: return
    val (file, sec) = _pendingRecordedFile.value ?: return
    _pendingRecordedFile.value = null
    viewModelScope.launch {
      repository.addRecording(
        AudioRecordingEntity(
          title = title.trim(),
          titleAm = title.trim(),
          speakerName = user.fullName,
          speakerRole = user.role,
          category = category.name,
          durationSec = sec,
          filePath = file.absolutePath,
        )
      )
    }
  }

  fun deleteRecording(id: Int) {
    if (_playingAudioId.value == id) stopPlayback()
    viewModelScope.launch { repository.deleteRecording(id) }
  }

  private fun cancelRecordingIfActive() {
    recordingTimerJob?.cancel()
    _isRecording.value = false
    try {
      mediaRecorder?.stop()
    } catch (_: Exception) {}
    try {
      mediaRecorder?.release()
    } catch (_: Exception) {}
    mediaRecorder = null
    _pendingRecordedFile.value = null
  }

  private fun createSilentPlaceholderWav(target: File, seconds: Int) {
    try {
      val sampleRate = 8000
      val samples = sampleRate * seconds.coerceAtMost(5)
      target.writeBytes(ByteArray(samples))
    } catch (_: Exception) {}
  }

  // Exams & Anti-Cheat Focus Security
  fun startExam(exam: ExamEntity) {
    val questions = examQuestions.value.filter { it.examId == exam.id }
    if (questions.isEmpty()) return
    _violationAlertMessage.value = null
    examTimerJob?.cancel()
    val totalSec = if (exam.isPoll) 0 else exam.durationMinutes.coerceAtLeast(1) * 60
    _activeExamSession.value =
      ActiveExamSession(
        exam = exam,
        questions = questions,
        selectedAnswers = emptyMap(),
        remainingSeconds = totalSec,
      )
    if (!exam.isPoll && totalSec > 0) {
      examTimerJob =
        viewModelScope.launch {
          while (true) {
            delay(1000)
            val current = _activeExamSession.value ?: break
            val nextSec = current.remainingSeconds - 1
            if (nextSec <= 0) {
              submitActiveExam(lockedByViolation = false, reason = null)
              break
            } else {
              _activeExamSession.value = current.copy(remainingSeconds = nextSec)
            }
          }
        }
    }
  }

  fun selectExamAnswer(questionId: Int, optionIndex: Int) {
    val current = _activeExamSession.value ?: return
    val updated = current.selectedAnswers.toMutableMap().apply { put(questionId, optionIndex) }
    _activeExamSession.value = current.copy(selectedAnswers = updated)
  }

  fun submitActiveExam(lockedByViolation: Boolean = false, reason: String? = null) {
    val session = _activeExamSession.value ?: return
    val user = currentUser.value ?: return
    examTimerJob?.cancel()
    examTimerJob = null
    _activeExamSession.value = null

    val score =
      if (session.exam.isPoll) 0
      else
        session.questions.count { q ->
          session.selectedAnswers[q.id] == q.correctIndex
        }
    val answersCsv =
      session.questions.joinToString(",") { q ->
        "${q.id}:${session.selectedAnswers[q.id] ?: -1}"
      }

    viewModelScope.launch {
      repository.submitExam(
        ExamSubmissionEntity(
          examId = session.exam.id,
          studentEmail = user.email,
          studentName = user.fullName,
          score = score,
          totalQuestions = session.questions.size,
          selectedAnswersCsv = answersCsv,
          lockedByViolation = lockedByViolation,
        )
      )
      if (lockedByViolation && reason != null) {
        repository.logSecurityViolation(
          ExamSecurityViolationEntity(
            examId = session.exam.id,
            examTitle = session.exam.title,
            studentEmail = user.email,
            studentName = user.fullName,
            reason = reason,
            actionTaken = "Auto-Submitted & Locked",
          )
        )
        _violationAlertMessage.value = session.exam.title
      }
    }
  }

  fun onExamFocusLost(reason: String) {
    val session = _activeExamSession.value ?: return
    if (session.exam.isPoll) return // Polls do not enforce anti-cheat lock
    submitActiveExam(lockedByViolation = true, reason = reason)
  }

  fun clearViolationAlert() {
    _violationAlertMessage.value = null
  }

  fun createExamOrPoll(
    title: String,
    description: String,
    isPoll: Boolean,
    durationMinutes: Int,
    questions: List<ExamQuestionEntity>,
  ) {
    val user = currentUser.value ?: return
    viewModelScope.launch {
      repository.createExamWithQuestions(
        exam =
          ExamEntity(
            title = title.trim(),
            titleAm = title.trim(),
            description = description.trim(),
            descriptionAm = description.trim(),
            isPoll = isPoll,
            durationMinutes = if (isPoll) 0 else durationMinutes.coerceAtLeast(1),
            createdBy = user.fullName,
          ),
        questions = questions,
      )
    }
  }

  // My Topics Actions
  fun saveStudyTopic(topic: StudyTopicEntity) {
    viewModelScope.launch { repository.saveTopic(topic) }
  }

  fun deleteStudyTopic(id: Int) {
    viewModelScope.launch { repository.deleteTopic(id) }
  }

  override fun onCleared() {
    super.onCleared()
    stopPlayback()
    cancelRecordingIfActive()
    examTimerJob?.cancel()
  }
}
