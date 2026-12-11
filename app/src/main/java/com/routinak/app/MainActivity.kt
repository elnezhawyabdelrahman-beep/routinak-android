package com.routinak.app

import android.os.Bundle
import android.Manifest
import android.os.Build
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.foundation.isSystemInDarkTheme
import com.routinak.app.data.RoutineRepository
import com.routinak.app.data.RoutineTask
import com.routinak.app.data.Habit
import com.routinak.app.data.PrayerLog
import com.routinak.app.data.routinakDataStore
import com.routinak.app.data.PreferenceKeys
import com.routinak.app.assistant.LocalCommand
import com.routinak.app.assistant.LocalCommandParser
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.TextStyle

private data class MainTab(val title: String, val icon: String)
private val tabs = listOf(
    MainTab("عبادة", "☾"),
    MainTab("تطوير ولياقة", "✦"),
    MainTab("روتيني", "⌂"),
    MainTab("تايمر", "◷"),
    MainTab("اختبار", "✓")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = (application as RoutinakApplication).routineRepository
        setContent { RoutinakApp(repository) }
    }
}

@Composable
private fun RoutinakApp(repository: RoutineRepository) {
    val systemDark = isSystemInDarkTheme()
    var selectedTab by remember { mutableIntStateOf(2) }
    var showSettings by remember { mutableStateOf(false) }
    var darkMode by remember { mutableStateOf(systemDark) }
    var english by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val notificationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    val appScope = rememberCoroutineScope()
    val onboardingDone by produceState(initialValue = false, context) {
        context.routinakDataStore.data.collect { prefs ->
            value = prefs[PreferenceKeys.ONBOARDING_DONE] ?: false
        }
    }
    LaunchedEffect(context) {
        context.routinakDataStore.data.collect { prefs ->
            darkMode = prefs[PreferenceKeys.DARK_MODE] ?: darkMode
            english = prefs[PreferenceKeys.ENGLISH_LANGUAGE] ?: english
        }
    }

    val colors = if (darkMode) darkColorScheme(
        primary = Color(0xFF91B8A8),
        secondary = Color(0xFFB9A58A),
        background = Color(0xFF101815),
        surface = Color(0xFF19231F),
        surfaceVariant = Color(0xFF26342E)
    ) else lightColorScheme(
        primary = Color(0xFF426D5D),
        secondary = Color(0xFF9A7952),
        background = Color(0xFFF5F7F4),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFE9F0EB)
    )

    MaterialTheme(colorScheme = colors) {
        if (!onboardingDone) {
            OnboardingScreen(english = english) { answers ->
                appScope.launch {
                    context.routinakDataStore.edit { prefs ->
                        prefs[PreferenceKeys.ONBOARDING_DONE] = true
                        prefs[PreferenceKeys.ONBOARDING_ANSWERS] = answers.joinToString("|")
                    }
                }
            }
        } else CompositionLocalProvider(LocalLayoutDirection provides if (english) LayoutDirection.Ltr else LayoutDirection.Rtl) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    if (!showSettings) {
                        NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                            tabs.forEachIndexed { index, tab ->
                                NavigationBarItem(
                                    selected = selectedTab == index,
                                    onClick = { selectedTab = index },
                                    icon = { Text(tab.icon, fontSize = 19.sp) },
                                    label = { Text(if (english) listOf("Worship", "Growth", "Routine", "Timer", "Quiz")[index] else tab.title, maxLines = 1) }
                                )
                            }
                        }
                    }
                }
            ) { padding ->
                Column(Modifier.fillMaxSize().padding(padding)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(if (english) "ROUTINAK" else "روتينك", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(if (english) "Plan your day with intention" else "نظّم يومك وخلّي لكل حاجة وقتها", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { showSettings = !showSettings }) {
                            Icon(Icons.Default.Settings, contentDescription = if (english) "Settings" else "الإعدادات")
                        }
                    }
                    when {
                        showSettings -> SettingsScreen(
                            darkMode = darkMode,
                            onDarkMode = {
                                darkMode = it
                                appScope.launch { context.routinakDataStore.edit { prefs -> prefs[PreferenceKeys.DARK_MODE] = it } }
                            },
                            english = english,
                            onLanguage = {
                                english = it
                                appScope.launch { context.routinakDataStore.edit { prefs -> prefs[PreferenceKeys.ENGLISH_LANGUAGE] = it } }
                            },
                            onBack = { showSettings = false },
                            onRequestNotifications = {
                                if (Build.VERSION.SDK_INT >= 33) notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        )
                        selectedTab == 2 -> HomeScreen(repository, english)
                        selectedTab == 3 -> TimerScreen(english)
                        selectedTab == 0 -> WorshipScreen(repository, english)
                        selectedTab == 1 -> GrowthScreen(repository, english)
                        else -> FeatureScreen(
                            title = if (english) "Self-check quizzes" else "اختبارات وتقييم ذاتي",
                            subtitle = if (english) "Reflect on your habits and priorities." else "أسئلة تساعدك تراجع عاداتك وأولوياتك.",
                            items = if (english) listOf("Discipline check-in", "Priorities check-in", "Lifestyle reflection") else listOf("تقييم الانضباط", "مراجعة الأولويات", "تأمل نمط الحياة"),
                            note = if (english) "Results are reflective prompts, not psychological diagnoses or validated personality tests." else "النتائج للتأمل وتطوير الذات، وليست تشخيصًا نفسيًا أو اختبار شخصية معتمدًا."
                        )
                    }
                }
            }
        }
    }
}

private fun scopeAction(repository: RoutineRepository) {
    // Intentionally no destructive action is performed from a settings toggle.
}

@Composable
private fun HomeScreen(repository: RoutineRepository, english: Boolean) {
    val tasks by produceState(initialValue = emptyList<RoutineTask>(), repository) {
        repository.tasks.collect { value = it }
    }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var selectedDay by remember { mutableStateOf(LocalDate.now()) }
    var addDialog by remember { mutableStateOf(false) }
    var coachDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<RoutineTask?>(null) }
    var addParentId by remember { mutableStateOf<Long?>(null) }
    val date = remember {
        SimpleDateFormat("EEEE، d MMMM", Locale("ar")).format(Date())
    }
    val completed = tasks.count { it.completed }
    val open = tasks.count { !it.completed }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (english) "Welcome back" else "أهلاً بيك 👋", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(if (english) "Make today count, one step at a time." else "خلي يومك له هدف، وابدأ بخطوة واحدة.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(if (english) SimpleDateFormat("EEEE, d MMMM", Locale.ENGLISH).format(Date()) else date, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            item {
                val week = remember { (0L..6L).map { LocalDate.now().plusDays(it) } }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    items(week) { day ->
                        val active = day == selectedDay
                        Card(
                            onClick = { selectedDay = day },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                        ) {
                            Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(day.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale("ar")), style = MaterialTheme.typography.labelSmall)
                                Text(day.dayOfMonth.toString(), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    SummaryCard(if (english) "To do" else "متبقي", open.toString(), Modifier.weight(1f))
                    SummaryCard(if (english) "Completed" else "مكتمل", completed.toString(), Modifier.weight(1f))
                    SummaryCard(if (english) "Total" else "الإجمالي", tasks.size.toString(), Modifier.weight(1f))
                }
            }
            item {
                val progress = if (tasks.isEmpty()) 0f else completed.toFloat() / tasks.size.toFloat()
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        CircularProgressIndicator(progress = { progress }, modifier = Modifier.size(76.dp), strokeWidth = 8.dp)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(if (english) "Daily progress" else "إنجازك اليوم", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Text(if (english) "${(progress * 100).toInt()}% completed" else "أنجزت ${(progress * 100).toInt()}٪ من مهامك", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                            Text(if (english) "Every completed step counts." else "كل خطوة بتنجزها بتفرق.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (english) "Today's routine" else "روتينك اليوم", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    FilledTonalButton(onClick = { addParentId = null; addDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(5.dp))
                        Text(if (english) "Add task" else "أضف مهمة")
                    }
                }
            }
            if (tasks.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("✦", fontSize = 34.sp, color = MaterialTheme.colorScheme.primary)
                            Text(if (english) "Your routine starts here" else "لسه مفيش مهام مضافة", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Text(if (english) "Add only the tasks you choose. Nothing is added automatically." else "ضيف المهام اللي أنت عايزها بنفسك. مش هنضيف أي مهام تلقائيًا.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Button(onClick = { addParentId = null; addDialog = true }) { Text(if (english) "Create first task" else "أضف أول مهمة") }
                        }
                    }
                }
            } else {
                items(tasks, key = { it.id }) { task ->
                    TaskCard(
                        task = task,
                        english = english,
                        onToggle = { scope.launch { repository.toggle(task); if (!task.completed) com.routinak.app.notifications.ReminderScheduler.cancel(context, task.id.toString()) } },
                        onDelete = { scope.launch { repository.delete(task); com.routinak.app.notifications.ReminderScheduler.cancel(context, task.id.toString()) } },
                        onEdit = { editingTask = task },
                        onAddSubtask = { addParentId = task.id; addDialog = true }
                    )
                }
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(if (english) "Your coach" else "كوتش روتينك", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text(if (english) "Add, complete, postpone or remove tasks using everyday phrases." else "اكتب للمساعد كلام عادي: ضيف مهمة، خلصت مهمة، أو أجلها لبكرة.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Button(onClick = { coachDialog = true }) { Text(if (english) "Open coach" else "افتح المساعد") }
                    }
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }
    }

    editingTask?.let { task ->
        EditTaskDialog(
            task = task,
            english = english,
            onDismiss = { editingTask = null },
            onSave = { title, details, category, priority, dueAt, repeatRule ->
                scope.launch {
                    repository.update(task.copy(title = title.trim(), details = details.trim(), category = category, priority = priority, dueAt = dueAt, repeatRule = repeatRule))
                    com.routinak.app.notifications.ReminderScheduler.cancel(context, task.id.toString())
                    if (dueAt != null) {
                        val delayMinutes = ((dueAt - System.currentTimeMillis()) / 60_000L).coerceAtLeast(1)
                        com.routinak.app.notifications.ReminderScheduler.schedule(context, task.id.toString(), title, "حان وقت مهمتك: $title", delayMinutes, repeatRule)
                    }
                }
                editingTask = null
            }
        )
    }

    if (coachDialog) {
        CoachDialog(
            english = english,
            tasks = tasks,
            onDismiss = { coachDialog = false },
            onExecute = { command ->
                scope.launch {
                    when (command) {
                        is LocalCommand.Add -> repository.add(command.title)
                        is LocalCommand.Delete -> tasks.firstOrNull { it.title.contains(command.title, ignoreCase = true) }?.let { repository.delete(it) }
                        is LocalCommand.Complete -> tasks.firstOrNull { it.title.contains(command.title, ignoreCase = true) && !it.completed }?.let { repository.toggle(it) }
                        is LocalCommand.PostponeToTomorrow -> tasks.firstOrNull { it.title.contains(command.title, ignoreCase = true) }?.let {
                            repository.update(it.copy(dueAt = (it.dueAt ?: System.currentTimeMillis()) + 86_400_000L))
                        }
                        LocalCommand.Unknown -> Unit
                    }
                }
                coachDialog = false
            }
        )
    }

    if (addDialog) {
        AddTaskDialog(
            english = english,
            onDismiss = { addDialog = false },
            onSave = { title, details, category, priority, dueAt, repeatRule ->
                scope.launch {
                    val taskId = repository.add(title, details, category, priority, addParentId, dueAt, repeatRule)
                    if (taskId != null && dueAt != null) {
                        val delayMinutes = ((dueAt - System.currentTimeMillis()) / 60_000L).coerceAtLeast(1)
                        com.routinak.app.notifications.ReminderScheduler.schedule(
                            context, taskId.toString(), title, "حان وقت مهمتك: $title", delayMinutes, repeatRule
                        )
                    }
                }
                addParentId = null
                addDialog = false
            }
        )
    }
}

@Composable
private fun SummaryCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(vertical = 15.dp, horizontal = 10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun TaskCard(task: RoutineTask, english: Boolean, onToggle: () -> Unit, onDelete: () -> Unit, onEdit: () -> Unit, onAddSubtask: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = if (task.parentId != null) 26.dp else 10.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = task.completed, onCheckedChange = { onToggle() })
            Column(Modifier.weight(1f).padding(horizontal = 8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(task.title, fontWeight = FontWeight.SemiBold, color = if (task.completed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
                if (task.details.isNotBlank()) Text(task.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(task.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                task.dueAt?.let { due ->
                    val repeatLabel = when (task.repeatRule) {
                        "daily" -> if (english) " · Daily" else " · يومي"
                        "weekly" -> if (english) " · Weekly" else " · أسبوعي"
                        else -> ""
                    }
                    Text(SimpleDateFormat("dd/MM  HH:mm", Locale.getDefault()).format(Date(due)) + repeatLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                }
            }
            IconButton(onClick = onAddSubtask) { Icon(Icons.Default.Add, contentDescription = if (english) "Add subtask" else "إضافة مهمة فرعية", tint = MaterialTheme.colorScheme.primary) }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = if (english) "Edit task" else "تعديل المهمة", tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.DeleteOutline, contentDescription = if (english) "Delete task" else "حذف المهمة", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun AddTaskDialog(
    english: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Int, Long?, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("عام") }
    var priority by remember { mutableIntStateOf(2) }
    var dateText by remember { mutableStateOf("") }
    var timeText by remember { mutableStateOf("09:00") }
    var repeatRule by remember { mutableStateOf("none") }
    val dueAt = remember(dateText, timeText) {
        runCatching {
            if (dateText.isBlank()) null
            else LocalDate.parse(dateText.trim()).atTime(LocalTime.parse(timeText.trim()))
                .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }.getOrNull()
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (english) "New task" else "مهمة جديدة", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(if (english) "Task name" else "اسم المهمة") }, singleLine = true, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences))
                OutlinedTextField(value = details, onValueChange = { details = it }, label = { Text(if (english) "Notes (optional)" else "تفاصيل (اختياري)") }, minLines = 2)
                Text(if (english) "Category" else "التصنيف", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("عام", "دراسة", "عبادة", "صحة").forEach { item ->
                        FilterChoice(item, category == item) { category = item }
                    }
                }
                Text(if (english) "Priority" else "الأولوية", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("منخفضة", "متوسطة", "عالية").forEachIndexed { index, item ->
                        FilterChoice(item, priority == index) { priority = index }
                    }
                }
                Text(if (english) "Date (optional, YYYY-MM-DD)" else "موعد المهمة (اختياري: سنة-شهر-يوم)", fontWeight = FontWeight.SemiBold)
                OutlinedTextField(value = dateText, onValueChange = { dateText = it }, label = { Text("2026-12-31") }, singleLine = true)
                OutlinedTextField(value = timeText, onValueChange = { timeText = it }, label = { Text(if (english) "Time (HH:MM)" else "الوقت (ساعة:دقيقة)") }, singleLine = true)
                Text(if (english) "Repeat" else "التكرار", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("none" to if (english) "Never" else "بدون", "daily" to if (english) "Daily" else "يومي", "weekly" to if (english) "Weekly" else "أسبوعي").forEach { (key, label) ->
                        FilterChoice(label, repeatRule == key) { repeatRule = key }
                    }
                }
            }
        },
        confirmButton = { Button(onClick = { onSave(title, details, category, priority, dueAt, repeatRule) }, enabled = title.isNotBlank() && (dateText.isBlank() || dueAt != null)) { Text(if (english) "Save" else "حفظ") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(if (english) "Cancel" else "إلغاء") } }
    )
}

@Composable
private fun FilterChoice(label: String, selected: Boolean, onClick: () -> Unit) {
    if (selected) FilledTonalButton(onClick = onClick, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)) { Text(label, fontSize = 11.sp) }
    else OutlinedButton(onClick = onClick, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)) { Text(label, fontSize = 11.sp) }
}

@Composable
private fun FeatureScreen(title: String, subtitle: String, items: List<String>, note: String) {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        items(items) { item ->
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(38.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape), contentAlignment = Alignment.Center) {
                        Text("✦", color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(item, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        item {
            Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(8.dp))
        }
    }
}

@Composable
private fun TimerScreen(english: Boolean) {
    var minutes by remember { mutableIntStateOf(25) }
    var secondsLeft by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }
    LaunchedEffect(running, secondsLeft) {
        if (running && secondsLeft > 0) {
            delay(1000)
            secondsLeft -= 1
        } else if (secondsLeft == 0) {
            running = false
        }
    }
    val time = "%02d:%02d".format(secondsLeft / 60, secondsLeft % 60)
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text(if (english) "Focus timer" else "مؤقت التركيز", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(26.dp))
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.size(240.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Text(time, fontSize = 48.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
        }
        Spacer(Modifier.height(22.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(15, 25, 45).forEach { value ->
                FilterChoice("${value}m", minutes == value) {
                    minutes = value
                    secondsLeft = value * 60
                    running = false
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = { running = !running }, enabled = secondsLeft > 0) { Text(if (running) if (english) "Pause" else "إيقاف مؤقت" else if (english) "Start" else "ابدأ") }
            OutlinedButton(onClick = { running = false; secondsLeft = minutes * 60 }) { Text(if (english) "Reset" else "إعادة") }
        }
        Spacer(Modifier.height(12.dp))
        Text(if (english) "Keep this screen open while testing. Background timer notifications will be added with the timer service." else "للتجربة الحالية اترك الشاشة مفتوحة. سيتم ربط إشعار المؤقت المستمر وخدمة الخلفية في المرحلة التالية.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SettingsScreen(
    darkMode: Boolean,
    onDarkMode: (Boolean) -> Unit,
    english: Boolean,
    onLanguage: (Boolean) -> Unit,
    onBack: () -> Unit,
    onRequestNotifications: () -> Unit
) {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (english) "Settings" else "الإعدادات", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                TextButton(onClick = onBack) { Text(if (english) "Back" else "رجوع") }
            }
        }
        item {
            SettingRow(if (english) "Dark appearance" else "الوضع الداكن", if (english) "Switch between light and dark" else "التبديل بين المظهر الفاتح والداكن", darkMode, onDarkMode)
        }
        item {
            SettingRow(if (english) "English language" else "اللغة الإنجليزية", if (english) "Switch app labels to English" else "تغيير لغة الواجهة إلى الإنجليزية", english, onLanguage)
        }
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (english) "Notifications" else "الإشعارات", fontWeight = FontWeight.Bold)
                    Text(if (english) "Allow reminders from your routines." else "اسمح للتطبيق بإرسال تذكيرات المهام التي تحددها.")
                    Button(onClick = onRequestNotifications) { Text(if (english) "Enable notifications" else "تفعيل الإشعارات") }
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (english) "Privacy & data" else "الخصوصية والبيانات", fontWeight = FontWeight.Bold)
                    Text(if (english) "Your tasks are stored locally on this device." else "مهامك محفوظة محليًا على هذا الجهاز باستخدام قاعدة بيانات داخلية.")
                    Text(if (english) "Export, backup, app lock and data deletion controls are planned for the next settings stage." else "التصدير والنسخ الاحتياطي وقفل التطبيق وإدارة حذف البيانات سيتم استكمالها في مرحلة الإعدادات التالية.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Routinak", fontWeight = FontWeight.Bold)
                    Text("Version 0.2.0", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(if (english) "Plan Smart. Stay Focused. Achieve More." else "خطّط بذكاء، ركّز، وحقق اللي بتسعى له.", color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun SettingRow(title: String, subtitle: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = checked, onCheckedChange = onChecked)
        }
    }
}

@Composable
private fun CoachDialog(
    english: Boolean,
    tasks: List<RoutineTask>,
    onDismiss: () -> Unit,
    onExecute: (LocalCommand) -> Unit
) {
    var commandText by remember { mutableStateOf("") }
    val speechLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!spoken.isNullOrBlank()) commandText = spoken
    }
    val command = remember(commandText) { LocalCommandParser.parse(commandText) }
    val target = when (command) {
        is LocalCommand.Delete -> tasks.firstOrNull { it.title.contains(command.title, ignoreCase = true) }
        is LocalCommand.Complete -> tasks.firstOrNull { it.title.contains(command.title, ignoreCase = true) && !it.completed }
        is LocalCommand.PostponeToTomorrow -> tasks.firstOrNull { it.title.contains(command.title, ignoreCase = true) }
        else -> null
    }
    val supported = command !is LocalCommand.Unknown
    val confirmationText = when (command) {
        is LocalCommand.Add -> if (english) "Add task: ${command.title}" else "إضافة مهمة: ${command.title}"
        is LocalCommand.Delete -> if (english) "Delete task: ${command.title}" else "حذف المهمة: ${command.title}"
        is LocalCommand.Complete -> if (english) "Mark as completed: ${command.title}" else "تحديد كمكتملة: ${command.title}"
        is LocalCommand.PostponeToTomorrow -> if (english) "Move to tomorrow: ${command.title}" else "تأجيل لبكرة: ${command.title}"
        LocalCommand.Unknown -> if (english) "I couldn't understand this command yet." else "مش قادر أفهم الأمر ده حاليًا. جرّب صيغة أبسط."
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (english) "Routinak coach" else "مساعد روتينك", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (english) "Try: add a task, complete a task, delete a task, or postpone a task until tomorrow." else "جرّب: ضيف مهمة مذاكرة، خلصت مهمة المذاكرة، احذف مهمة المذاكرة، أو أجل مهمة المذاكرة لبكرة.")
                OutlinedTextField(
                    value = commandText,
                    onValueChange = { commandText = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(if (english) "Write your command" else "اكتب أمرك هنا") },
                    minLines = 2
                )
                OutlinedButton(onClick = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (english) "en-US" else "ar-EG")
                        putExtra(RecognizerIntent.EXTRA_PROMPT, if (english) "Speak your task command" else "اتكلم مع روتينك")
                    }
                    runCatching { speechLauncher.launch(intent) }
                }) { Text(if (english) "🎙 Speak" else "🎙 اتكلم") }
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(if (english) "Action preview" else "المساعد فهم إيه؟", fontWeight = FontWeight.Bold)
                        Text(confirmationText)
                        if (command is LocalCommand.Delete && target == null || command is LocalCommand.Complete && target == null || command is LocalCommand.PostponeToTomorrow && target == null) {
                            Text(if (english) "No matching task was found." else "مش لاقي مهمة بالاسم ده في قائمتك.", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onExecute(command) },
                enabled = supported && (command is LocalCommand.Add || target != null)
            ) {
                Text(when (command) {
                    is LocalCommand.Delete -> if (english) "Confirm delete" else "تأكيد الحذف"
                    else -> if (english) "Confirm" else "تأكيد التنفيذ"
                })
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(if (english) "Cancel" else "إلغاء") } }
    )
}

@Composable
private fun OnboardingScreen(english: Boolean, onFinish: (List<String>) -> Unit) {
    val selections = remember { mutableStateListOf(0, 0, 0, 0, 0) }
    var page by remember { mutableIntStateOf(0) }
    val questions = if (english) listOf(
        "What would you most like to improve?",
        "What does your usual week look like?",
        "How much flexible time do you usually have?",
        "Which area matters most right now?",
        "How often should reminders appear?"
    ) else listOf(
        "إيه أهم حاجة حابب تحسنها؟",
        "شكل أسبوعك غالبًا عامل إزاي؟",
        "قد إيه عندك وقت مرن في اليوم؟",
        "إيه المجال الأهم بالنسبة لك حاليًا؟",
        "تحب التذكيرات تكون عاملة إزاي؟"
    )
    val options = if (english) listOf(
        listOf("Organize my day", "Study", "Worship", "Fitness"),
        listOf("School", "University", "Work", "Flexible"),
        listOf("Less than 1 hour", "1–2 hours", "3+ hours", "It varies"),
        listOf("Worship", "Learning", "Health", "Personal goals"),
        listOf("Minimal", "Balanced", "Frequent", "I'll decide later")
    ) else listOf(
        listOf("تنظيم يومي", "الدراسة", "العبادة", "اللياقة"),
        listOf("مدرسة", "جامعة", "عمل", "جدولي متغير"),
        listOf("أقل من ساعة", "ساعة إلى ساعتين", "3 ساعات أو أكثر", "حسب اليوم"),
        listOf("العبادة", "التعلم", "الصحة", "أهدافي الشخصية"),
        listOf("قليلة", "متوازنة", "متكررة", "أحدد لاحقًا")
    )

    Column(
        Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("ROUTINAK", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
        Text(if (english) "Let's shape your routine" else "خلّينا نجهز روتين يناسب يومك", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(if (english) "A few quick questions. You can change your choices later." else "5 أسئلة بسيطة تساعدنا نقترح تنظيم مناسب. تقدر تغيّر اختياراتك بعدين.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(if (english) "Question ${page + 1} of 5" else "السؤال ${page + 1} من 5", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
        Card(
            modifier = Modifier.fillMaxWidth().weight(1f),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(questions[page], style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                options[page].forEachIndexed { index, option ->
                    Card(
                        onClick = { selections[page] = index },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (selections[page] == index) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(if (selections[page] == index) "●" else "○", color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Text(option, fontWeight = if (selections[page] == index) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            if (page > 0) OutlinedButton(onClick = { page -= 1 }) { Text(if (english) "Back" else "رجوع") } else Spacer(Modifier.width(1.dp))
            Button(onClick = {
                if (page < 4) page += 1 else onFinish(questions.indices.map { options[it][selections[it]] })
            }) {
                Text(if (page < 4) if (english) "Next" else "التالي" else if (english) "Create my plan" else "اعرض اقتراحي")
            }
        }
        Text(
            if (english) "Your answers create a suggestion only. No tasks are added until you choose them." else "إجاباتك هتكوّن اقتراحًا فقط؛ مش هنضيف أي مهام إلا لما توافق وتختار بنفسك.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EditTaskDialog(
    task: RoutineTask,
    english: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Int, Long?, String) -> Unit
) {
    var title by remember(task.id) { mutableStateOf(task.title) }
    var details by remember(task.id) { mutableStateOf(task.details) }
    var category by remember(task.id) { mutableStateOf(task.category) }
    var priority by remember(task.id) { mutableIntStateOf(task.priority.coerceIn(0, 2)) }
    var dateText by remember(task.id) { mutableStateOf(task.dueAt?.let { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(it)) } ?: "") }
    var timeText by remember(task.id) { mutableStateOf(task.dueAt?.let { SimpleDateFormat("HH:mm", Locale.US).format(Date(it)) } ?: "09:00") }
    var repeatRule by remember(task.id) { mutableStateOf(task.repeatRule) }
    val dueAt = remember(dateText, timeText) {
        runCatching {
            if (dateText.isBlank()) null
            else LocalDate.parse(dateText.trim()).atTime(LocalTime.parse(timeText.trim()))
                .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }.getOrNull()
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (english) "Edit task" else "تعديل المهمة", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(if (english) "Task name" else "اسم المهمة") }, singleLine = true)
                OutlinedTextField(value = details, onValueChange = { details = it }, label = { Text(if (english) "Notes" else "التفاصيل") }, minLines = 2)
                Text(if (english) "Category" else "التصنيف", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("عام", "دراسة", "عبادة", "صحة").forEach { item -> FilterChoice(item, category == item) { category = item } }
                }
                Text(if (english) "Priority" else "الأولوية", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("منخفضة", "متوسطة", "عالية").forEachIndexed { index, item -> FilterChoice(item, priority == index) { priority = index } }
                }
                Text(if (english) "Date (optional, YYYY-MM-DD)" else "موعد المهمة (اختياري: سنة-شهر-يوم)", fontWeight = FontWeight.SemiBold)
                OutlinedTextField(value = dateText, onValueChange = { dateText = it }, label = { Text("2026-12-31") }, singleLine = true)
                OutlinedTextField(value = timeText, onValueChange = { timeText = it }, label = { Text(if (english) "Time (HH:MM)" else "الوقت (ساعة:دقيقة)") }, singleLine = true)
                Text(if (english) "Repeat" else "التكرار", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("none" to if (english) "Never" else "بدون", "daily" to if (english) "Daily" else "يومي", "weekly" to if (english) "Weekly" else "أسبوعي").forEach { (key, label) ->
                        FilterChoice(label, repeatRule == key) { repeatRule = key }
                    }
                }
            }
        },
        confirmButton = { Button(onClick = { onSave(title, details, category, priority, dueAt, repeatRule) }, enabled = title.isNotBlank() && (dateText.isBlank() || dueAt != null)) { Text(if (english) "Save changes" else "حفظ التعديلات") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(if (english) "Cancel" else "إلغاء") } }
    )
}

@Composable
private fun WorshipScreen(repository: RoutineRepository, english: Boolean) {
    var tasbihCount by remember { mutableIntStateOf(0) }
    val dateKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val prayers = if (english) listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha") else listOf("الفجر", "الظهر", "العصر", "المغرب", "العشاء")
    val entries by produceState(initialValue = emptyList<PrayerLog>(), repository, dateKey) {
        repository.prayerLog(dateKey).collect { value = it }
    }
    val scope = rememberCoroutineScope()
    val completed = entries.count { it.completed }
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(if (english) "Worship" else "عبادة", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(if (english) "Daily prayer check-in" else "متابعة الصلوات اليومية", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(if (english) "$completed of 5 prayers recorded" else "سجلت $completed من 5 صلوات", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (english) "Tasbih counter" else "عداد التسبيح", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text(if (english) "Subhan Allah" else "سبحان الله", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$tasbihCount / 33", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { tasbihCount = if (tasbihCount >= 33) 0 else tasbihCount + 1 }) { Text(if (english) "Count" else "تسبيح") }
                        OutlinedButton(onClick = { tasbihCount = 0 }) { Text(if (english) "Reset" else "تصفير") }
                    }
                }
            }
        }
        items(prayers) { prayer ->
            val checked = entries.firstOrNull { it.prayerName == prayer }?.completed == true
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(prayer, fontWeight = FontWeight.SemiBold)
                        Text(if (checked) if (english) "Recorded" else "تم التسجيل" else if (english) "Not recorded yet" else "لم تُسجل بعد", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = checked, onCheckedChange = { value ->
                        scope.launch { repository.savePrayer(PrayerLog(prayerName = prayer, dateKey = dateKey, completed = value)) }
                    })
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(if (english) "More worship tools" else "باقي أدوات العبادة", fontWeight = FontWeight.Bold)
                    Text(if (english) "Prayer times, Qibla, Quran, adhkar and tasbih need verified sources and will be connected as dedicated features." else "مواقيت الصلاة والقبلة والقرآن والأذكار والتسبيح تحتاج مصادر موثوقة، وسيتم ربطها كميزات مستقلة.")
                }
            }
        }
    }
}

@Composable
private fun GrowthScreen(repository: RoutineRepository, english: Boolean) {
    val habits by produceState(initialValue = emptyList<Habit>(), repository) {
        repository.habits.collect { value = it }
    }
    val scope = rememberCoroutineScope()
    var showAdd by remember { mutableStateOf(false) }
    val today = remember { SimpleDateFormat("yyyyMMdd", Locale.US).format(Date()) }
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(if (english) "Growth & Fitness" else "تطوير ولياقة", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(if (english) "Build habits that support your everyday life." else "ابنِ عادات صغيرة تساعدك تطور يومك باستمرار.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (english) "My habits" else "عاداتي", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                FilledTonalButton(onClick = { showAdd = true }) { Icon(Icons.Default.Add, null); Spacer(Modifier.width(4.dp)); Text(if (english) "Add habit" else "أضف عادة") }
            }
        }
        if (habits.isEmpty()) {
            item {
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (english) "No habits yet" else "لسه مفيش عادات", fontWeight = FontWeight.Bold)
                        Text(if (english) "Create the habits you want to track." else "أضف العادات اللي حابب تتابع التزامك بيها.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Button(onClick = { showAdd = true }) { Text(if (english) "Create a habit" else "أضف عادة") }
                    }
                }
            }
        } else {
            items(habits, key = { it.id }) { habit ->
                val doneToday = habit.lastCompletedAt?.let { SimpleDateFormat("yyyyMMdd", Locale.US).format(Date(it)) == today } ?: false
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(habit.title, fontWeight = FontWeight.SemiBold)
                            Text(if (doneToday) if (english) "Completed today" else "اكتملت النهارده" else if (english) "Daily habit" else "عادة يومية", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (!doneToday) TextButton(onClick = { scope.launch { repository.completeHabit(habit) } }) { Text(if (english) "Done" else "تم") }
                        IconButton(onClick = { scope.launch { repository.deleteHabit(habit) } }) { Icon(Icons.Default.DeleteOutline, contentDescription = if (english) "Delete habit" else "حذف العادة") }
                    }
                }
            }
        }
        item {
            Text(if (english) "Mood, hydration, expenses and workout planning are separate trackers to be added next. This section is for personal organization, not medical diagnosis." else "متابعة المزاج والمياه والمصروفات وخطة التمرين هتتضاف كأدوات مستقلة. القسم للتنظيم الشخصي وليس للتشخيص الطبي.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(8.dp))
        }
    }
    if (showAdd) {
        AddHabitDialog(english = english, onDismiss = { showAdd = false }, onSave = { title ->
            scope.launch { repository.addHabit(title) }
            showAdd = false
        })
    }
}

@Composable
private fun AddHabitDialog(english: Boolean, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var title by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (english) "New habit" else "عادة جديدة") },
        text = { OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(if (english) "Habit name" else "اسم العادة") }, singleLine = true) },
        confirmButton = { Button(onClick = { onSave(title) }, enabled = title.isNotBlank()) { Text(if (english) "Save" else "حفظ") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(if (english) "Cancel" else "إلغاء") } }
    )
}
