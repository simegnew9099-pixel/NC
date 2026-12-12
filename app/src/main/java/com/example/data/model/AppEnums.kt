package com.example.data.model

enum class AppLanguage(val code: String) {
  EN("en"),
  AM("am"),
}

enum class UserRole {
  TEACHER,
  STUDENT,
}

enum class ApprovalStatus {
  APPROVED,
  PENDING,
  DECLINED,
}

enum class ChatCategory {
  ALL,
  FELLOWSHIP,
  ANNOUNCEMENT,
  QA,
}

enum class DocCategory {
  ALL,
  SCRIPTURE,
  LITURGY,
  PATRISTICS,
  CATECHISM,
}

enum class AudioCategory {
  ALL,
  HOMILIES,
  CHANTS,
  VOICE_NOTES,
}

enum class TopicStatus {
  IN_PROGRESS,
  NEEDS_GUIDANCE,
  COMPLETED,
}
