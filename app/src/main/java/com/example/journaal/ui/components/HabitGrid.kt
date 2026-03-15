package com.example.journaal.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.journaal.model.Habit
import com.example.journaal.ui.theme.PrimaryBlue
import com.example.journaal.ui.theme.PrimaryYellow
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.*

@Composable
fun HabitTrackerGrid(
    habits: List<Habit>,
    currentMonth: LocalDate,
    habitStatus: Map<LocalDate, Map<String, Boolean>>,
    onToggleHabit: (LocalDate, String) -> Unit
) {
    val daysInMonth = currentMonth.lengthOfMonth()
    val days = (1..daysInMonth).map { currentMonth.withDayOfMonth(it) }

    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text(
            text = "${currentMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${currentMonth.year}",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Row(modifier = Modifier.fillMaxWidth()) {
            // Habit Names Column
            Column(modifier = Modifier.width(120.dp)) {
                Spacer(modifier = Modifier.height(40.dp)) // Space for date header
                habits.forEach { habit ->
                    Box(
                        modifier = Modifier
                            .height(50.dp)
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(text = "${habit.icon} ${habit.name}", fontSize = 12.sp, maxLines = 1)
                    }
                }
            }

            // Days Scrollable Row
            LazyRow(modifier = Modifier.weight(1f)) {
                items(days) { date ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        // Date Header
                        Box(
                            modifier = Modifier
                                .width(40.dp)
                                .height(40.dp)
                                .background(
                                    if (date == LocalDate.now()) PrimaryYellow else Color.Transparent,
                                    RoundedCornerShape(4.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = date.dayOfMonth.toString(),
                                fontSize = 12.sp,
                                fontWeight = if (date == LocalDate.now()) FontWeight.Bold else FontWeight.Normal
                            )
                        }

                        // Checkboxes for each habit
                        habits.forEach { habit ->
                            val isCompleted = habitStatus[date]?.get(habit.id) ?: false
                            Box(
                                modifier = Modifier
                                    .width(40.dp)
                                    .height(50.dp)
                                    .padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Checkbox(
                                    checked = isCompleted,
                                    onCheckedChange = { onToggleHabit(date, habit.id) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = PrimaryBlue,
                                        uncheckedColor = Color.LightGray
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
