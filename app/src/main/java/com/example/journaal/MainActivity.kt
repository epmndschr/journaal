package com.example.journaal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.journaal.model.HabitCategory
import com.example.journaal.ui.components.*
import com.example.journaal.ui.theme.JournaalTheme
import com.example.journaal.ui.theme.PrimaryBlue
import com.example.journaal.ui.theme.PrimaryYellow
import com.example.journaal.ui.theme.SuccessGreen
import com.example.journaal.viewmodel.JournalViewModel
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: JournalViewModel = viewModel()
            val isDarkMode by viewModel.isDarkMode.collectAsState()
            
            JournaalTheme(darkTheme = isDarkMode) {
                MainScreen(viewModel)
            }
        }
    }
}

@Composable
fun MainScreen(viewModel: JournalViewModel) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedArchiveDate by remember { mutableStateOf<LocalDate?>(null) }
    
    val today = LocalDate.now()
    val habits by viewModel.habits.collectAsState()
    val habitStatus by viewModel.habitStatus.collectAsState()

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard") },
                    label = { Text("DASHBOARD", fontSize = 8.sp, fontWeight = FontWeight.Bold) }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.DateRange, contentDescription = "Tracker") },
                    label = { Text("TRACKER", fontSize = 8.sp, fontWeight = FontWeight.Bold) }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Edit, contentDescription = "Journal") },
                    label = { Text("JOURNAL", fontSize = 8.sp, fontWeight = FontWeight.Bold) }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Alarm, contentDescription = "Alarms") },
                    label = { Text("ALARMS", fontSize = 8.sp, fontWeight = FontWeight.Bold) }
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { 
                        selectedTab = 4
                        selectedArchiveDate = null 
                    },
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Archive") },
                    label = { Text("ARCHIVE", fontSize = 8.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier
            .padding(innerPadding)
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
        ) {
            when (selectedTab) {
                0 -> DashboardScreen(viewModel, habits, habitStatus)
                1 -> HabitTrackerGrid(
                    habits = habits,
                    currentMonth = today,
                    habitStatus = habitStatus,
                    onToggleHabit = { date, id -> viewModel.toggleHabit(date, id) }
                )
                2 -> DailyJournalView(date = today, viewModel = viewModel)
                3 -> AlarmsScreen(viewModel)
                4 -> {
                    if (selectedArchiveDate == null) {
                        ArchiveMainScreen(viewModel, onDateSelected = { selectedArchiveDate = it })
                    } else {
                        Box {
                            DailyJournalView(date = selectedArchiveDate!!, viewModel = viewModel)
                            IconButton(
                                onClick = { selectedArchiveDate = null },
                                modifier = Modifier.padding(16.dp).align(Alignment.TopEnd)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = PrimaryBlue)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardScreen(
    viewModel: JournalViewModel,
    habits: List<com.example.journaal.model.Habit>,
    habitStatus: Map<LocalDate, Map<String, Boolean>>
) {
    val today = LocalDate.now()
    val dailyCompletion = viewModel.getDailyCompletionPercent(today)
    val streak = viewModel.getStreak()
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    var showAddHabitDialog by remember { mutableStateOf(false) }

    val quotes = listOf(
        "\"The only way to do great work is to love what you do.\"" to "Steve Jobs",
        "\"Believe you can and you're halfway there.\"" to "Theodore Roosevelt",
        "\"Your time is limited, don't waste it living someone else's life.\"" to "Steve Jobs",
        "\"Success is not final, failure is not fatal: it is the courage to continue that counts.\"" to "Winston Churchill",
        "\"Hardships often prepare ordinary people for an extraordinary destiny.\"" to "C.S. Lewis",
        "\"The secret of getting ahead is getting started.\"" to "Mark Twain",
        "\"Don't watch the clock; do what it does. Keep going.\"" to "Sam Levenson"
    )
    val randomQuote = remember { quotes.random() }

    if (showAddHabitDialog) {
        AddHabitDialog(
            onDismiss = { showAddHabitDialog = false },
            onAdd = { name, category, icon ->
                viewModel.addHabit(name, category, icon)
                showAddHabitDialog = false
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SYSTEM STATUS: ACTIVE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = SuccessGreen,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "Operational Overview",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
                IconButton(
                    onClick = { viewModel.toggleDarkMode() },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(
                        imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = "Toggle Theme",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        item {
            Row(modifier = Modifier.fillMaxWidth()) {
                CircularProgressCard(
                    title = "DAILY GOAL", 
                    progress = dailyCompletion, 
                    modifier = Modifier.weight(1.2f)
                )
                Column(modifier = Modifier.weight(1f)) {
                    StatCard("CURRENT STREAK", "$streak DAYS", backgroundColor = PrimaryYellow)
                    StatCard("WEEKLY SCORE", "${viewModel.getDisciplineScore()}%", backgroundColor = MaterialTheme.colorScheme.surface)
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.1f))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.FormatQuote, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("EMPOWERING THOUGHT", fontWeight = FontWeight.Black, fontSize = 10.sp, letterSpacing = 1.sp, color = PrimaryBlue)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = randomQuote.first,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        fontStyle = FontStyle.Italic,
                        lineHeight = 22.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "— ${randomQuote.second}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "DAILY REVIEWS", fontWeight = FontWeight.Black, fontSize = 14.sp, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = { showAddHabitDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Habit", tint = PrimaryBlue)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        items(habits.size) { index ->
            val habit = habits[index]
            val isCompleted = habitStatus[today]?.get(habit.id) ?: false
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isCompleted) PrimaryBlue.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.dp, 
                    color = if (isCompleted) PrimaryBlue.copy(alpha = 0.5f) else Color.LightGray.copy(alpha = 0.3f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Surface(
                            modifier = Modifier.size(32.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = if (isCompleted) PrimaryBlue else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = habit.icon, fontSize = 16.sp)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = habit.name, 
                            fontWeight = FontWeight.Bold, 
                            fontSize = 14.sp,
                            color = if (isCompleted) PrimaryBlue else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { viewModel.removeHabit(habit.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.LightGray.copy(alpha = 0.5f))
                        }
                        IconButton(onClick = { viewModel.toggleHabit(today, habit.id) }) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Complete",
                                tint = if (isCompleted) PrimaryBlue else Color.LightGray
                            )
                        }
                    }
                }
            }
        }
        
        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun ArchiveMainScreen(viewModel: JournalViewModel, onDateSelected: (LocalDate) -> Unit) {
    var viewMode by remember { mutableStateOf("CALENDAR") } // "CALENDAR", "TIMELINE", "BOARD"
    
    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = when(viewMode) {
                "CALENDAR" -> 0
                "TIMELINE" -> 1
                else -> 2
            },
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = PrimaryBlue,
            edgePadding = 16.dp
        ) {
            Tab(selected = viewMode == "CALENDAR", onClick = { viewMode = "CALENDAR" }) {
                Text("CALENDAR", modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
            Tab(selected = viewMode == "TIMELINE", onClick = { viewMode = "TIMELINE" }) {
                Text("TIMELINE", modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
            Tab(selected = viewMode == "BOARD", onClick = { viewMode = "BOARD" }) {
                Text("STICKY BOARD", modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }
        
        when (viewMode) {
            "CALENDAR" -> JournalCalendarScreen(viewModel, onDateSelected)
            "TIMELINE" -> JournalTimelineScreen(viewModel, onDateSelected)
            "BOARD" -> JournalNotesBoardScreen(viewModel)
        }
    }
}

@Composable
fun JournalNotesBoardScreen(viewModel: JournalViewModel) {
    val dailyLogs by viewModel.dailyLogs.collectAsState()
    val allNotes = dailyLogs.flatMap { (date, log) -> 
        log.notes.map { it to date } 
    }.sortedByDescending { it.second }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        item {
            Text("Sticky Board", fontSize = 24.sp, fontWeight = FontWeight.Black)
            Text("All your reminders and notes in one place", fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(24.dp))
        }
        
        items(allNotes.chunked(2)) { pair ->
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                pair.forEach { (note, date) ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(note.color)),
                        modifier = Modifier.weight(1f).padding(4.dp).height(140.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(10.dp), tint = Color.Black.copy(alpha = 0.2f))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    date.format(java.time.format.DateTimeFormatter.ofPattern("MMM d")), 
                                    fontSize = 10.sp, 
                                    fontWeight = FontWeight.Black,
                                    color = Color.Black.copy(alpha = 0.4f)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                note.content, 
                                fontSize = 12.sp, 
                                maxLines = 5,
                                lineHeight = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.Black
                            )
                        }
                    }
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
        
        if (allNotes.isEmpty()) {
            item {
                Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No sticky notes found", color = Color.LightGray)
                }
            }
        }
    }
}

@Composable
fun JournalTimelineScreen(viewModel: JournalViewModel, onDateSelected: (LocalDate) -> Unit) {
    val dailyLogs by viewModel.dailyLogs.collectAsState()
    val sortedDates = dailyLogs.keys.sortedDescending()
    
    LazyColumn(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        item {
            Text("Activity Stream", fontSize = 24.sp, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        items(sortedDates) { date ->
            val log = dailyLogs[date] ?: return@items
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .clickable { onDateSelected(date) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = date.format(java.time.format.DateTimeFormatter.ofPattern("EEEE, MMM d")),
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        if (log.isArchived) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Archived", tint = SuccessGreen, modifier = Modifier.size(16.dp))
                        }
                    }
                    if (log.whatWentWell.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = log.whatWentWell,
                            fontSize = 12.sp,
                            color = Color.Gray,
                            maxLines = 2
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun JournalCalendarScreen(viewModel: JournalViewModel, onDateSelected: (LocalDate) -> Unit) {
    val dailyLogs by viewModel.dailyLogs.collectAsState()
    var currentMonth by remember { mutableStateOf(LocalDate.now().withDayOfMonth(1)) }
    
    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = currentMonth.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy")).uppercase(),
                fontWeight = FontWeight.Black,
                fontSize = 18.sp
            )
            Row {
                IconButton(onClick = { currentMonth = currentMonth.minusMonths(1) }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Prev")
                }
                IconButton(onClick = { currentMonth = currentMonth.plusMonths(1) }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next")
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        val daysInMonth = currentMonth.lengthOfMonth()
        val firstDayOfMonth = currentMonth.dayOfWeek.value % 7
        
        // Weekday headers
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            listOf("S", "M", "T", "W", "T", "F", "S").forEach { day ->
                Text(
                    text = day,
                    modifier = Modifier.weight(1f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.LightGray,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
        
        LazyColumn {
            item {
                for (i in 0 until (daysInMonth + firstDayOfMonth + 6) / 7) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (j in 0 until 7) {
                            val dayIndex = i * 7 + j - firstDayOfMonth + 1
                            if (dayIndex in 1..daysInMonth) {
                                val date = currentMonth.withDayOfMonth(dayIndex)
                                val log = dailyLogs[date]
                                val isArchived = log?.isArchived == true
                                val hasLog = log != null
                                
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .padding(4.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (isArchived) SuccessGreen.copy(alpha = 0.2f) 
                                            else if (hasLog) PrimaryBlue.copy(alpha = 0.2f) 
                                            else MaterialTheme.colorScheme.surface
                                        )
                                        .clickable { onDateSelected(date) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = dayIndex.toString(),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isArchived) SuccessGreen else MaterialTheme.colorScheme.onSurface
                                        )
                                        if (isArchived) {
                                            Box(modifier = Modifier.size(4.dp).background(SuccessGreen, CircleShape))
                                        }
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddHabitDialog(onDismiss: () -> Unit, onAdd: (String, HabitCategory, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var icon by remember { mutableStateOf("⭐") }
    var category by remember { mutableStateOf(HabitCategory.LIFESTYLE) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("ADD NEW HABIT", fontWeight = FontWeight.Black, fontSize = 18.sp, color = PrimaryBlue)
                Spacer(modifier = Modifier.height(16.dp))
                
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Habit Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                OutlinedTextField(
                    value = icon,
                    onValueChange = { icon = it },
                    label = { Text("Icon (Emoji)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                Text("Category", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.align(Alignment.Start))
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                    HabitCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.name, fontSize = 10.sp) },
                            modifier = Modifier.padding(end = 4.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Button(
                    onClick = { if (name.isNotBlank()) onAdd(name, category, icon) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("ADD HABIT", fontWeight = FontWeight.Black)
                }
            }
        }
    }
}
