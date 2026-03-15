package com.example.journaal.viewmodel

import android.app.AlarmManager
import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import com.example.journaal.model.*
import com.example.journaal.receiver.AlarmReceiver
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.util.UUID

class JournalViewModel(application: Application) : AndroidViewModel(application) {

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _habits = MutableStateFlow<List<Habit>>(
        listOf(
            Habit("1", "Wake up early", HabitCategory.DISCIPLINE, "⏰"),
            Habit("2", "Morning cardio", HabitCategory.HEALTH, "🏃"),
            Habit("3", "Deep work session", HabitCategory.PRODUCTIVITY, "💻"),
            Habit("4", "Read 20 pages", HabitCategory.LEARNING, "📚"),
            Habit("5", "Cold shower", HabitCategory.DISCIPLINE, "🚿"),
            Habit("6", "No junk food", HabitCategory.HEALTH, "🍎"),
            Habit("7", "No useless scrolling", HabitCategory.DOPAMINE_CONTROL, "📱"),
            Habit("8", "Journal entry", HabitCategory.MINDSET, "✍️"),
            Habit("9", "No gambling", HabitCategory.DOPAMINE_CONTROL, "🚫"),
            Habit("10", "Meditation", HabitCategory.MINDSET, "🧘")
        )
    )
    val habits: StateFlow<List<Habit>> = _habits.asStateFlow()

    private val _habitStatus = MutableStateFlow<Map<LocalDate, Map<String, Boolean>>>(emptyMap())
    val habitStatus: StateFlow<Map<LocalDate, Map<String, Boolean>>> = _habitStatus.asStateFlow()

    private val _dailyLogs = MutableStateFlow<Map<LocalDate, DailyLog>>(emptyMap())
    val dailyLogs: StateFlow<Map<LocalDate, DailyLog>> = _dailyLogs.asStateFlow()

    private val _alarms = MutableStateFlow<List<Alarm>>(emptyList())
    val alarms: StateFlow<List<Alarm>> = _alarms.asStateFlow()

    init {
        val today = LocalDate.now()
        val initialStatus = mutableMapOf<LocalDate, Map<String, Boolean>>()
        val initialLogs = mutableMapOf<LocalDate, DailyLog>()
        
        for (i in 0..30) {
            val date = today.minusDays(i.toLong())
            val statusMap = _habits.value.associate { it.id to (Math.random() > 0.4) }
            initialStatus[date] = statusMap
            
            initialLogs[date] = DailyLog(
                date = date,
                whatWentWell = "Sample reflection content for testing...",
                isArchived = i > 0
            )
        }
        _habitStatus.value = initialStatus
        _dailyLogs.value = initialLogs
    }

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun addHabit(name: String, category: HabitCategory, icon: String) {
        val newHabit = Habit(UUID.randomUUID().toString(), name, category, icon)
        _habits.value = _habits.value + newHabit
    }

    fun removeHabit(habitId: String) {
        _habits.value = _habits.value.filter { it.id != habitId }
    }

    fun toggleHabit(date: LocalDate, habitId: String) {
        val currentStatus = _habitStatus.value.toMutableMap()
        val dayStatus = currentStatus[date]?.toMutableMap() ?: mutableMapOf()
        dayStatus[habitId] = !(dayStatus[habitId] ?: false)
        currentStatus[date] = dayStatus
        _habitStatus.value = currentStatus
    }

    fun updateDailyLog(log: DailyLog) {
        val currentLogs = _dailyLogs.value.toMutableMap()
        currentLogs[log.date] = log
        _dailyLogs.value = currentLogs
    }

    fun addStickyNote(date: LocalDate, content: String, color: Long) {
        val log = _dailyLogs.value[date] ?: DailyLog(date)
        val newNote = StickyNote(UUID.randomUUID().toString(), content, color)
        updateDailyLog(log.copy(notes = log.notes + newNote))
    }

    fun removeStickyNote(date: LocalDate, noteId: String) {
        val log = _dailyLogs.value[date] ?: return
        updateDailyLog(log.copy(notes = log.notes.filter { it.id != noteId }))
    }

    fun getDailyCompletionPercent(date: LocalDate): Float {
        val dayStatus = _habitStatus.value[date] ?: return 0f
        if (_habits.value.isEmpty()) return 0f
        return dayStatus.values.count { it }.toFloat() / _habits.value.size
    }

    fun getWeeklyCompletionPercent(): Float {
        val today = LocalDate.now()
        return (0..6).map { getDailyCompletionPercent(today.minusDays(it.toLong())) }.average().toFloat()
    }

    fun getStreak(): Int {
        var streak = 0
        var date = LocalDate.now()
        while (getDailyCompletionPercent(date) >= 0.7f) {
            streak++
            date = date.minusDays(1)
        }
        return streak
    }

    fun getDisciplineScore(): Int = (getWeeklyCompletionPercent() * 100).toInt()

    fun addAlarm(label: String, time: LocalTime) {
        val id = UUID.randomUUID().toString()
        val alarm = Alarm(id, label, time)
        _alarms.value = _alarms.value + alarm
        scheduleAlarm(alarm)
    }

    fun toggleAlarm(id: String) {
        val updatedAlarms = _alarms.value.map {
            if (it.id == id) {
                val newEnabled = !it.isEnabled
                if (newEnabled) scheduleAlarm(it.copy(isEnabled = newEnabled))
                else cancelAlarm(it)
                it.copy(isEnabled = newEnabled)
            } else it
        }
        _alarms.value = updatedAlarms
    }

    fun deleteAlarm(id: String) {
        _alarms.value.find { it.id == id }?.let { cancelAlarm(it) }
        _alarms.value = _alarms.value.filter { it.id != id }
    }

    private fun scheduleAlarm(alarm: Alarm) {
        val context = getApplication<Application>().applicationContext
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("ALARM_LABEL", alarm.label)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarm.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = LocalDateTime.of(LocalDate.now(), alarm.time)
        var triggerTime = calendar.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        if (triggerTime <= System.currentTimeMillis()) {
            triggerTime += 24 * 60 * 60 * 1000 // Next day
        }

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerTime,
            pendingIntent
        )
    }

    private fun cancelAlarm(alarm: Alarm) {
        val context = getApplication<Application>().applicationContext
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarm.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}
