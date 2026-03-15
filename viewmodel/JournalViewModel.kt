package com.example.journaal.viewmodel

import androidx.lifecycle.ViewModel
import com.example.journaal.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate

class JournalViewModel : ViewModel() {

    private val _habits = MutableStateFlow<List<Habit>>(
        listOf(
            Habit("1", "Wake up early", HabitCategory.DISCIPLINE, "⏰"),
            Habit("2", "Morning cardio", HabitCategory.HEALTH, "🏃"),
            Habit("3", "Deep work session", HabitCategory.PRODUCTIVITY, "💻"),
            Habit("4", "Read 20 pages", HabitCategory.LEARNING, "📚"),
            Habit("5", "Cold shower", HabitCategory.DISCIPLINE, "🚿"),
            Habit("6", "No junk food", HabitCategory.HEALTH, "🍎"),
            Habit("7", "No useless scrolling", HabitCategory.DOPAMINE_CONTROL, "📱"),
            Habit("8", "Journal entry", HabitCategory.MINDSET, "✍️")
        )
    )
    val habits: StateFlow<List<Habit>> = _habits.asStateFlow()

    private val _habitStatus = MutableStateFlow<Map<LocalDate, Map<String, Boolean>>>(emptyMap())
    val habitStatus: StateFlow<Map<LocalDate, Map<String, Boolean>>> = _habitStatus.asStateFlow()

    private val _dailyLogs = MutableStateFlow<Map<LocalDate, DailyLog>>(emptyMap())
    val dailyLogs: StateFlow<Map<LocalDate, DailyLog>> = _dailyLogs.asStateFlow()

    init {
        val today = LocalDate.now()
        val monthStart = today.withDayOfMonth(1)
        val initialStatus = mutableMapOf<LocalDate, Map<String, Boolean>>()
        
        // Populate last 30 days with some data
        for (i in 0..30) {
            val date = today.minusDays(i.toLong())
            val statusMap = _habits.value.associate { it.id to (Math.random() > 0.4) }
            initialStatus[date] = statusMap
        }
        _habitStatus.value = initialStatus
    }

    fun toggleHabit(date: LocalDate, habitId: String) {
        val currentStatus = _habitStatus.value.toMutableMap()
        val dayStatus = currentStatus[date]?.toMutableMap() ?: mutableMapOf()
        val currentVal = dayStatus[habitId] ?: false
        dayStatus[habitId] = !currentVal
        currentStatus[date] = dayStatus
        _habitStatus.value = currentStatus
    }

    fun getDailyCompletionPercent(date: LocalDate): Float {
        val dayStatus = _habitStatus.value[date] ?: return 0f
        if (_habits.value.isEmpty()) return 0f
        val completedCount = dayStatus.values.count { it }
        return completedCount.toFloat() / _habits.value.size
    }

    fun getWeeklyCompletionPercent(): Float {
        val today = LocalDate.now()
        var totalPercent = 0f
        for (i in 0..6) {
            totalPercent += getDailyCompletionPercent(today.minusDays(i.toLong()))
        }
        return totalPercent / 7f
    }

    fun getStreak(habitId: String? = null): Int {
        val today = LocalDate.now()
        var streak = 0
        var date = today
        
        while (true) {
            val dayStatus = _habitStatus.value[date] ?: break
            val isCompleted = if (habitId == null) {
                // If habitId is null, streak is "at least one habit done" or "all habits done"? 
                // Let's say "at least 80% completion" for a "perfect day" streak
                getDailyCompletionPercent(date) >= 0.8f
            } else {
                dayStatus[habitId] ?: false
            }
            
            if (isCompleted) {
                streak++
                date = date.minusDays(1)
            } else {
                break
            }
        }
        return streak
    }
}
