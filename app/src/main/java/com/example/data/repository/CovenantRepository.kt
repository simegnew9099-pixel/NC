package com.example.data.repository

import android.content.Context
import com.example.data.local.CovenantDatabase
import com.example.data.local.DatabaseSeeder
import com.example.data.local.SessionPreferences
import com.example.data.model.AppLanguage
import com.example.data.model.ApprovalStatus
import com.example.data.model.AudioRecordingEntity
import com.example.data.model.CommunityMessageEntity
import com.example.data.model.ExamEntity
import com.example.data.model.ExamQuestionEntity
import com.example.data.model.ExamSecurityViolationEntity
import com.example.data.model.ExamSubmissionEntity
import com.example.data.model.StudyDocumentEntity
import com.example.data.model.StudyTopicEntity
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.data.model.VoiceParticipantEntity
import com.example.data.model.VoiceRoomMessageEntity
import kotlinx.coroutines.flow.Flow

class CovenantRepository(
  private val context: Context,
  private val db: CovenantDatabase,
  private val prefs: SessionPreferences,
) {
  val loggedInEmail: Flow<String?> = prefs.loggedInEmail
  val appLanguage: Flow<AppLanguage> = prefs.appLanguage

  val allUsers: Flow<List<UserEntity>> = db.userDao().observeAllUsers()
  val voiceParticipants: Flow<List<VoiceParticipantEntity>> = db.voiceRoomDao().observeParticipants()
  val voiceMessages: Flow<List<VoiceRoomMessageEntity>> = db.voiceRoomDao().observeVoiceMessages()
  val communityMessages: Flow<List<CommunityMessageEntity>> = db.communityChatDao().observeMessages()
  val studyDocuments: Flow<List<StudyDocumentEntity>> = db.documentDao().observeDocuments()
  val audioRecordings: Flow<List<AudioRecordingEntity>> = db.audioDao().observeRecordings()
  val exams: Flow<List<ExamEntity>> = db.examDao().observeExams()
  val examQuestions: Flow<List<ExamQuestionEntity>> = db.examDao().observeAllQuestions()
  val examSubmissions: Flow<List<ExamSubmissionEntity>> = db.examDao().observeSubmissions()
  val examViolations: Flow<List<ExamSecurityViolationEntity>> = db.examDao().observeViolations()
  val studyTopics: Flow<List<StudyTopicEntity>> = db.topicDao().observeAllTopics()

  suspend fun ensureSeeded() {
    DatabaseSeeder.seedIfEmpty(context, db)
  }

  suspend fun setLanguage(language: AppLanguage) {
    prefs.setAppLanguage(language)
  }

  suspend fun login(email: String, password: String): Result<UserEntity> {
    val cleanEmail = email.trim().lowercase()
    val user = db.userDao().findByEmail(cleanEmail)
    return when {
      user == null -> Result.failure(IllegalArgumentException("INVALID_CREDENTIALS"))
      user.password != password -> Result.failure(IllegalArgumentException("INVALID_CREDENTIALS"))
      else -> {
        prefs.setLoggedInEmail(user.email)
        syncSelfVoiceParticipant(user)
        Result.success(user)
      }
    }
  }

  suspend fun quickLoginTeacher(): Result<UserEntity> {
    val teacher =
      db.userDao().findByEmail("teacher@newcovenant.org")
        ?: UserEntity(
          email = "teacher@newcovenant.org",
          fullName = "Fr. Tewodros Abebe",
          password = "Covenant2026!",
          role = UserRole.TEACHER.name,
          approvalStatus = ApprovalStatus.APPROVED.name,
        ).also { db.userDao().upsert(it) }
    prefs.setLoggedInEmail(teacher.email)
    syncSelfVoiceParticipant(teacher)
    return Result.success(teacher)
  }

  suspend fun quickLoginDemoStudent(): Result<UserEntity> {
    val student =
      db.userDao().findByEmail("samuel@newcovenant.org")
        ?: UserEntity(
          email = "samuel@newcovenant.org",
          fullName = "Samuel Tesfaye",
          password = "Student2026!",
          role = UserRole.STUDENT.name,
          approvalStatus = ApprovalStatus.APPROVED.name,
        ).also { db.userDao().upsert(it) }
    prefs.setLoggedInEmail(student.email)
    syncSelfVoiceParticipant(student)
    return Result.success(student)
  }

  suspend fun registerStudent(
    fullName: String,
    email: String,
    password: String,
  ): Result<UserEntity> {
    val cleanEmail = email.trim().lowercase()
    val existing = db.userDao().findByEmail(cleanEmail)
    if (existing != null) {
      return Result.failure(IllegalStateException("EMAIL_EXISTS"))
    }
    val newUser =
      UserEntity(
        email = cleanEmail,
        fullName = fullName.trim(),
        password = password,
        role = UserRole.STUDENT.name,
        approvalStatus = ApprovalStatus.PENDING.name,
      )
    db.userDao().upsert(newUser)
    prefs.setLoggedInEmail(newUser.email)
    return Result.success(newUser)
  }

  suspend fun logout() {
    db.voiceRoomDao().removeSelfParticipant()
    prefs.setLoggedInEmail(null)
  }

  suspend fun setUserApproval(email: String, status: ApprovalStatus) {
    db.userDao().updateApprovalStatus(email, status.name)
  }

  suspend fun syncSelfVoiceParticipant(user: UserEntity) {
    db.voiceRoomDao().removeSelfParticipant()
    if (user.approvalStatus == ApprovalStatus.APPROVED.name) {
      db.voiceRoomDao()
        .insertParticipant(
          VoiceParticipantEntity(
            name = user.fullName,
            role = user.role,
            isMuted = user.role != UserRole.TEACHER.name,
            isSpeaking = false,
            handRaised = false,
            isSelf = true,
          )
        )
    }
  }

  suspend fun toggleParticipantMic(id: Int, muted: Boolean) {
    db.voiceRoomDao().updateParticipantMic(id = id, muted = muted, speaking = !muted)
  }

  suspend fun toggleParticipantHand(id: Int, raised: Boolean) {
    db.voiceRoomDao().updateParticipantHand(id = id, raised = raised)
  }

  suspend fun sendVoiceMessage(senderName: String, senderRole: String, content: String) {
    db.voiceRoomDao()
      .insertVoiceMessage(
        VoiceRoomMessageEntity(
          senderName = senderName,
          senderRole = senderRole,
          content = content.trim(),
        )
      )
  }

  suspend fun sendCommunityMessage(
    senderName: String,
    senderRole: String,
    category: String,
    content: String,
    isPinnedAnnouncement: Boolean,
  ) {
    db.communityChatDao()
      .insertMessage(
        CommunityMessageEntity(
          senderName = senderName,
          senderRole = senderRole,
          category = category,
          content = content.trim(),
          isPinnedAnnouncement = isPinnedAnnouncement,
        )
      )
  }

  suspend fun addDocument(doc: StudyDocumentEntity) {
    db.documentDao().insertDocument(doc)
  }

  suspend fun deleteDocument(id: Int) {
    db.documentDao().deleteDocument(id)
  }

  suspend fun addRecording(recording: AudioRecordingEntity) {
    db.audioDao().insertRecording(recording)
  }

  suspend fun deleteRecording(id: Int) {
    db.audioDao().deleteRecording(id)
  }

  suspend fun createExamWithQuestions(
    exam: ExamEntity,
    questions: List<ExamQuestionEntity>,
  ) {
    val newId = db.examDao().insertExam(exam).toInt()
    db.examDao().insertQuestions(questions.map { it.copy(examId = newId) })
  }

  suspend fun submitExam(submission: ExamSubmissionEntity) {
    db.examDao().insertSubmission(submission)
  }

  suspend fun logSecurityViolation(violation: ExamSecurityViolationEntity) {
    db.examDao().insertViolation(violation)
  }

  suspend fun saveTopic(topic: StudyTopicEntity) {
    if (topic.id == 0) {
      db.topicDao().insertTopic(topic)
    } else {
      db.topicDao().updateTopic(topic.copy(updatedAt = System.currentTimeMillis()))
    }
  }

  suspend fun deleteTopic(id: Int) {
    db.topicDao().deleteTopic(id)
  }
}
