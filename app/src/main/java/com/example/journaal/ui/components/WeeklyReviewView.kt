package com.example.journaal.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.journaal.viewmodel.JournalViewModel
import com.example.journaal.ui.theme.PrimaryBlue
import com.example.journaal.ui.theme.SuccessGreen

@Composable
fun WeeklyReviewView(viewModel: JournalViewModel) {
    val weeklyCompletion = viewModel.getWeeklyCompletionPercent()
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        item {
            Text(
                text = "WEEKLY PERFORMANCE",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = androidx.compose.ui.graphics.Color.Gray,
                letterSpacing = 2.sp
            )
            Text(
                text = "Week 42 Review",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            ProgressBarCard(
                title = "Overall Consistency",
                progress = weeklyCompletion,
                color = SuccessGreen
            )
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
            SectionTitle("Habit Breakdown")
            // In a real app, we'd calculate this per habit
            ProgressBarCard(title = "Wake up early", progress = 0.85f, color = PrimaryBlue)
            ProgressBarCard(title = "Deep Work", progress = 0.60f, color = PrimaryBlue)
            ProgressBarCard(title = "Gym / Workout", progress = 1.0f, color = SuccessGreen)
            ProgressBarCard(title = "No Junk Food", progress = 0.40f, color = androidx.compose.ui.graphics.Color.Red)
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
            StatCard("BEST DAY", "Tuesday (100%)", backgroundColor = Color(0xFFE8F5E9))
            StatCard("WORST DAY", "Sunday (20%)", backgroundColor = Color(0xFFFFEBEE))
        }
    }
}

private fun Color(color: Long): androidx.compose.ui.graphics.Color {
    return androidx.compose.ui.graphics.Color(color)
}
