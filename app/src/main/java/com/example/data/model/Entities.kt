package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
  @PrimaryKey val email: String,
  val fullName: String,
  val password: String,
  val role: String, // UserRole.name
  val approvalStatus: String, // ApprovalStatus.name
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "voice_participants")
data class VoiceParticipantEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val name: String,
  val role: String,
  val isMuted: Boolean,
  val isSpeaking: Boolean,
  val handRaised: Boolean,
  val isSelf: Boolean = false,
)

@Entity(tableName = "voice_room_messages")
data class VoiceRoomMessageEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val senderName: String,
  val senderRole: String,
  val content: String,
  val timestamp: Long = System.currentTimeMillis(),
)

@Entity(tableName = "community_messages")
data class CommunityMessageEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val senderName: String,
  val senderRole: String,
  val category: String, // ChatCategory.name
  val content: String,
  val isPinnedAnnouncement: Boolean = false,
  val timestamp: Long = System.currentTimeMillis(),
)

@Entity(tableName = "study_documents")
data class StudyDocumentEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val title: String,
  val titleAm: String,
  val category: String, // DocCategory.name
  val fileType: String, // PDF, DOCX, TXT
  val fileSizeLabel: String,
  val authorName: String,
  val summary: String,
  val summaryAm: String,
  val fullContent: String,
  val localUriString: String = "",
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "audio_recordings")
data class AudioRecordingEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val title: String,
  val titleAm: String,
  val speakerName: String,
  val speakerRole: String,
  val category: String, // AudioCategory.name
  val durationSec: Int,
  val filePath: String,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "exams")
data class ExamEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val title: String,
  val titleAm: String,
  val description: String,
  val descriptionAm: String,
  val isPoll: Boolean,
  val durationMinutes: Int,
  val createdBy: String,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "exam_questions")
data class ExamQuestionEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val examId: Int,
  val prompt: String,
  val promptAm: String,
  val optionsPipeSeparated: String,
  val optionsAmPipeSeparated: String,
  val correctIndex: Int, // -1 for poll
)

@Entity(tableName = "exam_submissions")
data class ExamSubmissionEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val examId: Int,
  val studentEmail: String,
  val studentName: String,
  val score: Int,
  val totalQuestions: Int,
  val selectedAnswersCsv: String,
  val lockedByViolation: Boolean,
  val submittedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "exam_security_violations")
data class ExamSecurityViolationEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val examId: Int,
  val examTitle: String,
  val studentEmail: String,
  val studentName: String,
  val reason: String,
  val actionTaken: String,
  val timestamp: Long = System.currentTimeMillis(),
)

@Entity(tableName = "study_topics")
data class StudyTopicEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val studentEmail: String,
  val studentName: String,
  val title: String,
  val scriptureRef: String,
  val notes: String,
  val status: String, // TopicStatus.name
  val teacherGuidance: String = "",
  val updatedAt: Long = System.currentTimeMillis(),
)
