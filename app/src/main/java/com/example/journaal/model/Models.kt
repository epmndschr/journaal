package com.example.journaal.model

import java.time.LocalDate
import java.time.LocalTime

data class Habit(
    val id: String,
    val name: String,
    val category: HabitCategory,
    val icon: String
)

enum class HabitCategory {
    HEALTH, DISCIPLINE, MINDSET, PRODUCTIVITY, DOPAMINE_CONTROL, LEARNING, LIFESTYLE
}

data class DailyLog(
    val date: LocalDate,
    val priorities: List<PriorityTask> = emptyList(),
    val mood: Int? = null,
    val whatWentWell: String = "",
    val whatToImprove: String = "",
    val isArchived: Boolean = false,
    val notes: List<StickyNote> = emptyList(),
    val media: List<MediaItem> = emptyList()
)

data class PriorityTask(
    val id: String,
    val title: String,
    val isCompleted: Boolean = false
)

data class StickyNote(
    val id: String,
    val content: String,
    val color: Long = 0xFFFFF9C4,
    val reminderTime: LocalTime? = null,
    val isReminderEnabled: Boolean = false
)

data class MediaItem(
    val id: String,
    val url: String,
    val type: MediaType
)

enum class MediaType {
    IMAGE, GIF, DRAWING
}

data class Task(
    val id: String,
    val title: String,
    val isCompleted: Boolean = false
)

data class Alarm(
    val id: String,
    val label: String,
    val time: LocalTime,
    val isEnabled: Boolean = true,
    val daysOfWeek: Set<Int> = emptySet() // 1 for Monday, 7 for Sunday
)
