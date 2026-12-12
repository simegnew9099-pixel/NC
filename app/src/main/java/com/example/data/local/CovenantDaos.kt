package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AudioRecordingEntity
import com.example.data.model.CommunityMessageEntity
import com.example.data.model.ExamEntity
import com.example.data.model.ExamQuestionEntity
import com.example.data.model.ExamSecurityViolationEntity
import com.example.data.model.ExamSubmissionEntity
import com.example.data.model.StudyDocumentEntity
import com.example.data.model.StudyTopicEntity
import com.example.data.model.UserEntity
import com.example.data.model.VoiceParticipantEntity
import com.example.data.model.VoiceRoomMessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
  @Query("SELECT * FROM users ORDER BY createdAt DESC")
  fun observeAllUsers(): Flow<List<UserEntity>>

  @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
  suspend fun findByEmail(email: String): UserEntity?

  @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
  fun observeByEmail(email: String): Flow<UserEntity?>

  @Query("SELECT COUNT(*) FROM users")
  suspend fun countUsers(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(user: UserEntity)

  @Query("UPDATE users SET approvalStatus = :status WHERE email = :email")
  suspend fun updateApprovalStatus(email: String, status: String)
}

@Dao
interface VoiceRoomDao {
  @Query("SELECT * FROM voice_participants ORDER BY isSelf DESC, id ASC")
  fun observeParticipants(): Flow<List<VoiceParticipantEntity>>

  @Query("SELECT * FROM voice_room_messages ORDER BY timestamp ASC")
  fun observeVoiceMessages(): Flow<List<VoiceRoomMessageEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertParticipant(participant: VoiceParticipantEntity)

  @Query("UPDATE voice_participants SET isMuted = :muted, isSpeaking = :speaking WHERE id = :id")
  suspend fun updateParticipantMic(id: Int, muted: Boolean, speaking: Boolean)

  @Query("UPDATE voice_participants SET handRaised = :raised WHERE id = :id")
  suspend fun updateParticipantHand(id: Int, raised: Boolean)

  @Query("DELETE FROM voice_participants WHERE isSelf = 1")
  suspend fun removeSelfParticipant()

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertVoiceMessage(message: VoiceRoomMessageEntity)
}

@Dao
interface CommunityChatDao {
  @Query("SELECT * FROM community_messages ORDER BY isPinnedAnnouncement DESC, timestamp ASC")
  fun observeMessages(): Flow<List<CommunityMessageEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertMessage(message: CommunityMessageEntity)
}

@Dao
interface DocumentDao {
  @Query("SELECT * FROM study_documents ORDER BY createdAt DESC")
  fun observeDocuments(): Flow<List<StudyDocumentEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertDocument(doc: StudyDocumentEntity)

  @Query("DELETE FROM study_documents WHERE id = :id")
  suspend fun deleteDocument(id: Int)
}

@Dao
interface AudioDao {
  @Query("SELECT * FROM audio_recordings ORDER BY createdAt DESC")
  fun observeRecordings(): Flow<List<AudioRecordingEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertRecording(recording: AudioRecordingEntity)

  @Query("DELETE FROM audio_recordings WHERE id = :id")
  suspend fun deleteRecording(id: Int)
}

@Dao
interface ExamDao {
  @Query("SELECT * FROM exams ORDER BY createdAt DESC")
  fun observeExams(): Flow<List<ExamEntity>>

  @Query("SELECT * FROM exam_questions ORDER BY id ASC")
  fun observeAllQuestions(): Flow<List<ExamQuestionEntity>>

  @Query("SELECT * FROM exam_submissions ORDER BY submittedAt DESC")
  fun observeSubmissions(): Flow<List<ExamSubmissionEntity>>

  @Query("SELECT * FROM exam_security_violations ORDER BY timestamp DESC")
  fun observeViolations(): Flow<List<ExamSecurityViolationEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertExam(exam: ExamEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertQuestions(questions: List<ExamQuestionEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSubmission(submission: ExamSubmissionEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertViolation(violation: ExamSecurityViolationEntity)
}

@Dao
interface TopicDao {
  @Query("SELECT * FROM study_topics ORDER BY updatedAt DESC")
  fun observeAllTopics(): Flow<List<StudyTopicEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTopic(topic: StudyTopicEntity)

  @Update
  suspend fun updateTopic(topic: StudyTopicEntity)

  @Query("DELETE FROM study_topics WHERE id = :id")
  suspend fun deleteTopic(id: Int)
}
