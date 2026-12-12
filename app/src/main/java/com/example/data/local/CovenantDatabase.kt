package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.ApprovalStatus
import com.example.data.model.AudioCategory
import com.example.data.model.AudioRecordingEntity
import com.example.data.model.ChatCategory
import com.example.data.model.CommunityMessageEntity
import com.example.data.model.DocCategory
import com.example.data.model.ExamEntity
import com.example.data.model.ExamQuestionEntity
import com.example.data.model.ExamSecurityViolationEntity
import com.example.data.model.ExamSubmissionEntity
import com.example.data.model.StudyDocumentEntity
import com.example.data.model.StudyTopicEntity
import com.example.data.model.TopicStatus
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.data.model.VoiceParticipantEntity
import com.example.data.model.VoiceRoomMessageEntity
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Database(
  entities =
    [
      UserEntity::class,
      VoiceParticipantEntity::class,
      VoiceRoomMessageEntity::class,
      CommunityMessageEntity::class,
      StudyDocumentEntity::class,
      AudioRecordingEntity::class,
      ExamEntity::class,
      ExamQuestionEntity::class,
      ExamSubmissionEntity::class,
      ExamSecurityViolationEntity::class,
      StudyTopicEntity::class,
    ],
  version = 1,
  exportSchema = false,
)
abstract class CovenantDatabase : RoomDatabase() {
  abstract fun userDao(): UserDao

  abstract fun voiceRoomDao(): VoiceRoomDao

  abstract fun communityChatDao(): CommunityChatDao

  abstract fun documentDao(): DocumentDao

  abstract fun audioDao(): AudioDao

  abstract fun examDao(): ExamDao

  abstract fun topicDao(): TopicDao

  companion object {
    @Volatile private var INSTANCE: CovenantDatabase? = null

    fun getInstance(context: Context): CovenantDatabase {
      return INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                context.applicationContext,
                CovenantDatabase::class.java,
                "new_covenant_db",
              )
              .build()
              .also { INSTANCE = it }
        }
    }
  }
}

object DatabaseSeeder {
  suspend fun seedIfEmpty(context: Context, db: CovenantDatabase) =
    withContext(Dispatchers.IO) {
      if (db.userDao().countUsers() > 0) return@withContext

      val now = System.currentTimeMillis()
      val userDao = db.userDao()
      userDao.upsert(
        UserEntity(
          email = "teacher@newcovenant.org",
          fullName = "Fr. Tewodros Abebe",
          password = "Covenant2026!",
          role = UserRole.TEACHER.name,
          approvalStatus = ApprovalStatus.APPROVED.name,
          createdAt = now - 86_400_000L * 5,
        )
      )
      userDao.upsert(
        UserEntity(
          email = "samuel@newcovenant.org",
          fullName = "Samuel Tesfaye",
          password = "Student2026!",
          role = UserRole.STUDENT.name,
          approvalStatus = ApprovalStatus.APPROVED.name,
          createdAt = now - 86_400_000L * 3,
        )
      )
      userDao.upsert(
        UserEntity(
          email = "marta@newcovenant.org",
          fullName = "Marta Bekele",
          password = "Student2026!",
          role = UserRole.STUDENT.name,
          approvalStatus = ApprovalStatus.PENDING.name,
          createdAt = now - 3_600_000L * 2,
        )
      )

      val voiceDao = db.voiceRoomDao()
      voiceDao.insertParticipant(
        VoiceParticipantEntity(
          name = "Fr. Tewodros Abebe",
          role = UserRole.TEACHER.name,
          isMuted = false,
          isSpeaking = true,
          handRaised = false,
          isSelf = false,
        )
      )
      voiceDao.insertParticipant(
        VoiceParticipantEntity(
          name = "Deacon Dawit Girma",
          role = UserRole.TEACHER.name,
          isMuted = true,
          isSpeaking = false,
          handRaised = false,
          isSelf = false,
        )
      )
      voiceDao.insertParticipant(
        VoiceParticipantEntity(
          name = "Hanna Solomon",
          role = UserRole.STUDENT.name,
          isMuted = true,
          isSpeaking = false,
          handRaised = true,
          isSelf = false,
        )
      )
      voiceDao.insertVoiceMessage(
        VoiceRoomMessageEntity(
          senderName = "Fr. Tewodros Abebe",
          senderRole = UserRole.TEACHER.name,
          content = "Peace be with you all. Please open to John chapter 1 as we begin.",
          timestamp = now - 420_000L,
        )
      )
      voiceDao.insertVoiceMessage(
        VoiceRoomMessageEntity(
          senderName = "Hanna Solomon",
          senderRole = UserRole.STUDENT.name,
          content = "Thank you Father. I raised my hand to ask about the Logos commentary.",
          timestamp = now - 180_000L,
        )
      )

      val chatDao = db.communityChatDao()
      chatDao.insertMessage(
        CommunityMessageEntity(
          senderName = "Fr. Tewodros Abebe",
          senderRole = UserRole.TEACHER.name,
          category = ChatCategory.ANNOUNCEMENT.name,
          content =
            "Announcement: Our Saturday Patristic Theology exam opens this evening. Please review the Nicene Creed study notes in the Files Library beforehand.",
          isPinnedAnnouncement = true,
          timestamp = now - 7_200_000L,
        )
      )
      chatDao.insertMessage(
        CommunityMessageEntity(
          senderName = "Samuel Tesfaye",
          senderRole = UserRole.STUDENT.name,
          category = ChatCategory.FELLOWSHIP.name,
          content = "Blessed morning everyone! May our study today strengthen our faith.",
          isPinnedAnnouncement = false,
          timestamp = now - 3_600_000L,
        )
      )
      chatDao.insertMessage(
        CommunityMessageEntity(
          senderName = "Deacon Dawit Girma",
          senderRole = UserRole.TEACHER.name,
          category = ChatCategory.QA.name,
          content =
            "Feel free to post any questions on the Seven Sacraments here before tomorrow's discussion.",
          isPinnedAnnouncement = false,
          timestamp = now - 1_800_000L,
        )
      )

      val docDao = db.documentDao()
      docDao.insertDocument(
        StudyDocumentEntity(
          title = "Commentary on the Prologue of St. John",
          titleAm = "የቅዱስ ዮሐንስ ወንጌል መቅድም ትርጓሜ",
          category = DocCategory.SCRIPTURE.name,
          fileType = "PDF",
          fileSizeLabel = "1.4 MB",
          authorName = "Fr. Tewodros Abebe",
          summary =
            "Patristic exposition of John 1:1–18 exploring the eternal Logos and Incarnation.",
          summaryAm = "ስለ ዘላለማዊው ቃል እና ስለ ሥጋዌ የሚያብራራ የዮሐንስ 1:1–18 የአባቶች ትርጓሜ።",
          fullContent =
            "In the beginning was the Word (Logos), and the Word was with God, and the Word was God.\n\n1. Eternal Pre-existence: The Evangelist opens not with temporal genealogy, but with eternity itself.\n2. Consubstantiality: 'With God' reveals personal distinction within the Holy Trinity; 'was God' affirms unity of essence.\n3. The Incarnation (v.14): The Word became flesh and dwelt ('tabernacled') among us, renewing creation through the New Covenant.",
          createdAt = now - 86_400_000L * 4,
        )
      )
      docDao.insertDocument(
        StudyDocumentEntity(
          title = "Structure of the Divine Liturgy (Anaphora)",
          titleAm = "የቅዳሴ ሥርዓትና የፍሬ ቅዳሴ መዋቅር",
          category = DocCategory.LITURGY.name,
          fileType = "DOCX",
          fileSizeLabel = "820 KB",
          authorName = "Deacon Dawit Girma",
          summary =
            "Guide to the Liturgy of the Catechumens, Trisagion, and Anaphora prayers.",
          summaryAm = "የንኡሰ ክርስቲያን ሥርዓት፣ ቅዱስ እግዚአብሔር እና የአናፎራ ጸሎቶች መመሪያ።",
          fullContent =
            "The Divine Liturgy unfolds in three sacred movements:\n\nI. Enarxis & Preparation (Prothesis): Offering of the bread and wine.\nII. Liturgy of the Word: Readings from the Pauline Epistles, Catholic Epistles, Acts, Psalms, and the Holy Gospel.\nIII. Liturgy of the Faithful (Anaphora): The Great Entrance, Creed, Sursum Corda ('Lift up your hearts'), Epiclesis, and Holy Communion.",
          createdAt = now - 86_400_000L * 2,
        )
      )
      docDao.insertDocument(
        StudyDocumentEntity(
          title = "St. Athanasius — On the Incarnation (Study Notes)",
          titleAm = "ቅዱስ አትናቴዎስ — ስለ ሥጋዌ (የጥናት ማስታወሻ)",
          category = DocCategory.PATRISTICS.name,
          fileType = "TXT",
          fileSizeLabel = "310 KB",
          authorName = "Fr. Tewodros Abebe",
          summary =
            "Key excerpts from chapters 1–16 on creation, corruption, and divine renewal.",
          summaryAm = "ስለ ፍጥረት፣ ውድቀትና በክርስቶስ ስለተገኘው መታደስ ከምዕራፍ 1–16 የተወሰዱ ቁልፍ ነጥቦች።",
          fullContent =
            "Key Themes in St. Athanasius's On the Incarnation:\n• God created humanity out of nothing in His own image.\n• Sin introduced corruption and death; mere repentance could not undo ontological corruption.\n• Only the Creator Logos Himself could recreate and restore humanity by uniting divine life with human nature.",
          createdAt = now - 86_400_000L,
        )
      )

      // Generate real playable devotional chime/teaching WAV files in filesDir for seeded audio items
      val audioDir = File(context.filesDir, "teachings").apply { mkdirs() }
      val file1 = File(audioDir, "homily_new_covenant.wav")
      val file2 = File(audioDir, "chant_trisagion_reflection.wav")
      val file3 = File(audioDir, "voice_note_psalm_23.wav")
      generateGentleChimeWav(file1, baseFreq = 261.63, seconds = 6)
      generateGentleChimeWav(file2, baseFreq = 293.66, seconds = 5)
      generateGentleChimeWav(file3, baseFreq = 329.63, seconds = 4)

      val audioDao = db.audioDao()
      audioDao.insertRecording(
        AudioRecordingEntity(
          title = "Homily: Living Under the New Covenant",
          titleAm = "ስብከት፡ በአዲሱ ኪዳን መኖር",
          speakerName = "Fr. Tewodros Abebe",
          speakerRole = UserRole.TEACHER.name,
          category = AudioCategory.HOMILIES.name,
          durationSec = 6,
          filePath = file1.absolutePath,
          createdAt = now - 86_400_000L * 2,
        )
      )
      audioDao.insertRecording(
        AudioRecordingEntity(
          title = "Hymn Study: Trisagion Meditation",
          titleAm = "የመዝሙር ጥናት፡ ቅዱስ እግዚአብሔር",
          speakerName = "Deacon Dawit Girma",
          speakerRole = UserRole.TEACHER.name,
          category = AudioCategory.CHANTS.name,
          durationSec = 5,
          filePath = file2.absolutePath,
          createdAt = now - 86_400_000L,
        )
      )
      audioDao.insertRecording(
        AudioRecordingEntity(
          title = "Student Reflection on Psalm 23",
          titleAm = "የተማሪ አስተያየት በመዝሙር 23 ላይ",
          speakerName = "Samuel Tesfaye",
          speakerRole = UserRole.STUDENT.name,
          category = AudioCategory.VOICE_NOTES.name,
          durationSec = 4,
          filePath = file3.absolutePath,
          createdAt = now - 14_400_000L,
        )
      )

      val examDao = db.examDao()
      val examId =
        examDao
          .insertExam(
            ExamEntity(
              title = "Foundations of Orthodox Theology & Scripture",
              titleAm = "የኦርቶዶክስ ሥነ መለኮትና የቅዱሳት መጻሕፍት መሠረቶች",
              description =
                "Timed assessment covering the Nicene Creed, New Covenant sacraments, and Gospel of John.",
              descriptionAm = "ስለ ኒቂያ ጸሎተ ሃይማኖት፣ ምሥጢራተ ቤተ ክርስቲያንና የዮሐንስ ወንጌል የሚፈትሽ የጊዜ ገደብ ያለው ፈተና።",
              isPoll = false,
              durationMinutes = 10,
              createdBy = "Fr. Tewodros Abebe",
              createdAt = now - 86_400_000L,
            )
          )
          .toInt()
      examDao.insertQuestions(
        listOf(
          ExamQuestionEntity(
            examId = examId,
            prompt = "Which Gospel opens with 'In the beginning was the Word (Logos)'?",
            promptAm = "'በመጀመሪያው ቃል ነበረ' በሚለው ቃል የሚጀምረው የትኛው ወንጌል ነው?",
            optionsPipeSeparated =
              "Gospel of Matthew|Gospel of Mark|Gospel of Luke|Gospel of John",
            optionsAmPipeSeparated = "የማቴዎስ ወንጌል|የማርቆስ ወንጌል|የሉቃስ ወንጌል|የዮሐንስ ወንጌል",
            correctIndex = 3,
          ),
          ExamQuestionEntity(
            examId = examId,
            prompt = "What does the First Ecumenical Council (Nicaea, 325 AD) affirm about the Son?",
            promptAm = "የመጀመሪያው የኒቂያ ጉባኤ (325 ዓ.ም.) ስለ ወልድ ምን ያረጋግጣል?",
            optionsPipeSeparated =
              "Consubstantial (Homoousios) with the Father|Created in time|Only a prophet|Separate essence",
            optionsAmPipeSeparated = "ከአብ ጋር በባሕርይ አንድ (ዋሕድ) መሆኑን|በጊዜ የተፈጠረ መሆኑን|ነቢይ ብቻ መሆኑን|የተለየ ባሕርይ ያለው",
            correctIndex = 0,
          ),
          ExamQuestionEntity(
            examId = examId,
            prompt = "In the Divine Liturgy, what is the Epiclesis?",
            promptAm = "በቅዳሴ ሥርዓት ውስጥ ኤጲክሌሲስ (ጸሎተ መንፈስ ቅዱስ) ምንድን ነው?",
            optionsPipeSeparated =
              "Opening blessing|Invocation of the Holy Spirit upon the gifts|Dismissal prayer|Reading of the Psalms",
            optionsAmPipeSeparated =
              "የመጀመሪያ ቡራኬ|መንፈስ ቅዱስ በኅብስቱና በጽዋው ላይ እንዲወርድ የሚደረግ ጸሎት|የስንብት ጸሎት|የመዝሙረ ዳዊት ንባብ",
            correctIndex = 1,
          ),
        )
      )

      val pollId =
        examDao
          .insertExam(
            ExamEntity(
              title = "Next Live Voice Study Focus Poll",
              titleAm = "የቀጣዩ ቀጥታ የድምፅ ጥናት ርዕስ ምርጫ",
              description = "Vote on which book we will study together in Saturday's Live Voice Room.",
              descriptionAm = "ቅዳሜ በሚካሄደው የቀጥታ የድምፅ ክፍል የምናጠናውን መጽሐፍ ይምረጡ።",
              isPoll = true,
              durationMinutes = 0,
              createdBy = "Fr. Tewodros Abebe",
              createdAt = now - 43_200_000L,
            )
          )
          .toInt()
      examDao.insertQuestions(
        listOf(
          ExamQuestionEntity(
            examId = pollId,
            prompt = "Which topic should we focus on next Saturday?",
            promptAm = "በሚቀጥለው ቅዳሜ በየትኛው ርዕስ ላይ እናተኩር?",
            optionsPipeSeparated =
              "Epistle to the Hebrews (New Covenant)|Desert Fathers Sayings|Liturgical Year & Fasting",
            optionsAmPipeSeparated = "ወደ ዕብራውያን ሰዎች መልእክት|የበረሃ አባቶች አባባሎች|የቤተ ክርስቲያን አጽዋማትና በዓላት",
            correctIndex = -1,
          )
        )
      )

      val topicDao = db.topicDao()
      topicDao.insertTopic(
        StudyTopicEntity(
          studentEmail = "samuel@newcovenant.org",
          studentName = "Samuel Tesfaye",
          title = "Melchizedek & Christ's High Priesthood in Hebrews 7",
          scriptureRef = "Hebrews 7:1–28",
          notes =
            "I am comparing the Levitical priesthood with Christ's eternal priesthood according to the order of Melchizedek. How did St. John Chrysostom explain 'without genealogy'?",
          status = TopicStatus.NEEDS_GUIDANCE.name,
          teacherGuidance =
            "Fr. Tewodros: Excellent focus, Samuel. St. John Chrysostom notes that Scripture omits Melchizedek's lineage purposefully as a prophetic type of Christ's eternal, unbegotten divinity and unending priesthood.",
          updatedAt = now - 7_200_000L,
        )
      )
      topicDao.insertTopic(
        StudyTopicEntity(
          studentEmail = "samuel@newcovenant.org",
          studentName = "Samuel Tesfaye",
          title = "Daily Prayer Rule & The Jesus Prayer",
          scriptureRef = "Luke 18:13; 1 Thess. 5:17",
          notes =
            "Practicing attentive stillness during evening prayer and journaling brief reflections.",
          status = TopicStatus.IN_PROGRESS.name,
          teacherGuidance = "",
          updatedAt = now - 86_400_000L,
        )
      )
    }

  private fun generateGentleChimeWav(file: File, baseFreq: Double, seconds: Int) {
    val sampleRate = 16000
    val numSamples = sampleRate * seconds
    val pcmData = ByteArray(numSamples * 2)
    for (i in 0 until numSamples) {
      val t = i.toDouble() / sampleRate
      // Gentle harmonic bell-like meditation tone
      val env = kotlin.math.exp(-t * 0.45) * (if (t < 0.05) t / 0.05 else 1.0)
      val wave =
        (0.55 * sin(2.0 * PI * baseFreq * t) +
          0.25 * sin(2.0 * PI * (baseFreq * 1.5) * t) +
          0.15 * sin(2.0 * PI * (baseFreq * 2.0) * t)) * env
      val sample = (wave * 11000).toInt().coerceIn(-32768, 32767)
      pcmData[i * 2] = (sample and 0xFF).toByte()
      pcmData[i * 2 + 1] = ((sample shr 8) and 0xFF).toByte()
    }
    FileOutputStream(file).use { out ->
      val byteRate = sampleRate * 2
      val totalDataLen = pcmData.size + 36
      val header =
        byteArrayOf(
          'R'.code.toByte(),
          'I'.code.toByte(),
          'F'.code.toByte(),
          'F'.code.toByte(),
          (totalDataLen and 0xff).toByte(),
          ((totalDataLen shr 8) and 0xff).toByte(),
          ((totalDataLen shr 16) and 0xff).toByte(),
          ((totalDataLen shr 24) and 0xff).toByte(),
          'W'.code.toByte(),
          'A'.code.toByte(),
          'V'.code.toByte(),
          'E'.code.toByte(),
          'f'.code.toByte(),
          'm'.code.toByte(),
          't'.code.toByte(),
          ' '.code.toByte(),
          16,
          0,
          0,
          0,
          1,
          0,
          1,
          0,
          (sampleRate and 0xff).toByte(),
          ((sampleRate shr 8) and 0xff).toByte(),
          ((sampleRate shr 16) and 0xff).toByte(),
          ((sampleRate shr 24) and 0xff).toByte(),
          (byteRate and 0xff).toByte(),
          ((byteRate shr 8) and 0xff).toByte(),
          ((byteRate shr 16) and 0xff).toByte(),
          ((byteRate shr 24) and 0xff).toByte(),
          2,
          0,
          16,
          0,
          'd'.code.toByte(),
          'a'.code.toByte(),
          't'.code.toByte(),
          'a'.code.toByte(),
          (pcmData.size and 0xff).toByte(),
          ((pcmData.size shr 8) and 0xff).toByte(),
          ((pcmData.size shr 16) and 0xff).toByte(),
          ((pcmData.size shr 24) and 0xff).toByte(),
        )
      out.write(header)
      out.write(pcmData)
    }
  }
}
