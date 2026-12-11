package com.routinak.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject

private enum class Tab(val label: String, val icon: String) {
    WORSHIP("عبادة", "☾"), GROWTH("تطوير ولياقة", "✦"), HOME("روتيني", "⌂"),
    TIMER("تايمر", "◷"), QUIZ("اختبار", "✓")
}
data class Task(val id: Long, val title: String, val note: String = "",
                        val category: String = "عام", val deadline: String = "",
                        val priority: String = "متوسطة", val done: Boolean = false)

private object Store {
    private const val PREF = "routinak"
    fun tasks(c: Context): List<Task> = runCatching {
        val a = JSONArray(c.getSharedPreferences(PREF, 0).getString("tasks", "[]"))
        (0 until a.length()).map { i -> a.getJSONObject(i).let { o ->
            Task(o.optLong("id"), o.optString("title"), o.optString("note"),
                o.optString("category", "عام"), o.optString("deadline"),
                o.optString("priority", "متوسطة"), o.optBoolean("done"))
        } }
    }.getOrDefault(emptyList())
    fun save(c: Context, tasks: List<Task>) {
        val a = JSONArray()
        tasks.forEach { t -> a.put(JSONObject().apply {
            put("id", t.id); put("title", t.title); put("note", t.note); put("category", t.category)
            put("deadline", t.deadline); put("priority", t.priority); put("done", t.done)
        }) }
        c.getSharedPreferences(PREF, 0).edit().putString("tasks", a.toString()).apply()
    }
    fun bool(c: Context, k: String) = c.getSharedPreferences(PREF, 0).getBoolean(k, false)
    fun set(c: Context, k: String, v: Boolean) { c.getSharedPreferences(PREF, 0).edit().putBoolean(k, v).apply() }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { App() } }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun App() {
    val context = LocalContext.current
    var tasks by remember { mutableStateOf(Store.tasks(context)) }
    var tab by remember { mutableStateOf(Tab.HOME) }
    var dark by remember { mutableStateOf(Store.bool(context, "dark")) }
    var english by remember { mutableStateOf(Store.bool(context, "english")) }
    var add by remember { mutableStateOf(false) }
    var coach by remember { mutableStateOf(false) }
    var settings by remember { mutableStateOf(false) }
    var intro by remember { mutableStateOf(!Store.bool(context, "intro")) }
    fun save(next: List<Task>) { tasks = next; Store.save(context, next) }
    val scheme = if (dark) darkColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF91B8A6),
        background = androidx.compose.ui.graphics.Color(0xFF101713), surface = androidx.compose.ui.graphics.Color(0xFF1C2822))
    else lightColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF285B4A),
        background = androidx.compose.ui.graphics.Color(0xFFF4F7F4), surface = androidx.compose.ui.graphics.Color.White)
    MaterialTheme(colorScheme = scheme) {
        CompositionLocalProvider(LocalLayoutDirection provides if (english) androidx.compose.ui.unit.LayoutDirection.Ltr else androidx.compose.ui.unit.LayoutDirection.Rtl) {
            Scaffold(containerColor = MaterialTheme.colorScheme.background,
                topBar = { CenterAlignedTopAppBar(title = { Text(if (english) "Routinak" else "روتينك", fontWeight = FontWeight.Bold) },
                    actions = { TextButton(onClick = { coach = true }) { Text("✧") }; TextButton(onClick = { settings = true }) { Text("⚙") } }) },
                bottomBar = { NavigationBar { Tab.entries.forEach { t ->
                    NavigationBarItem(selected = tab == t, onClick = { tab = t }, icon = { Text(t.icon) }, label = { Text(t.label, fontSize = 10.sp) })
                } } },
                floatingActionButton = { if (tab == Tab.HOME) FloatingActionButton(onClick = { add = true }) { Text("+", fontSize = 26.sp) } }
            ) { pad ->
                when (tab) {
                    Tab.HOME -> Home(tasks, { t -> save(tasks.map { if (it.id == t.id) it.copy(done = !it.done) else it }) },
                        { t -> save(tasks.filterNot { it.id == t.id }) }, { add = true }, { coach = true }, Modifier.padding(pad))
                    Tab.WORSHIP -> Worship(Modifier.padding(pad))
                    Tab.GROWTH -> Growth(Modifier.padding(pad))
                    Tab.TIMER -> Timer(Modifier.padding(pad))
                    Tab.QUIZ -> Quiz(Modifier.padding(pad))
                }
            }
        }
    }
    if (add) TaskEditor({ add = false }) { title, note, category, deadline, priority ->
        save(tasks + Task(System.currentTimeMillis(), title, note, category, deadline, priority)); add = false
    }
    if (coach) Coach(tasks, { coach = false }, { title ->
        save(tasks + Task(System.currentTimeMillis(), title)); coach = false
    }, { save(tasks.filterNot { it.done }); coach = false })
    if (settings) Settings(dark, english, { dark = it; Store.set(context, "dark", it) },
        { english = it; Store.set(context, "english", it) }, { settings = false })
    if (intro) Intro { Store.set(context, "intro", true); intro = false }
}

@Composable private fun Panel(content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}

@Composable private fun Home(tasks: List<Task>, toggle: (Task) -> Unit, delete: (Task) -> Unit,
                             add: () -> Unit, coach: () -> Unit, modifier: Modifier) {
    val today = java.time.LocalDate.now()
    val done = tasks.count { it.done }
    val percent = if (tasks.isEmpty()) 0 else done * 100 / tasks.size
    val ink = androidx.compose.ui.graphics.Color(0xFF17251F)
    val muted = androidx.compose.ui.graphics.Color(0xFF738078)
    val accent = androidx.compose.ui.graphics.Color(0xFF2D6B53)
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(when (java.time.LocalTime.now().hour) { in 5..11 -> "صباح الخير"; in 12..16 -> "يومك جميل"; in 17..21 -> "مساء الخير"; else -> "أهلًا بيك" },
                    style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)
                Text("ابدأ بخطوة صغيرة… وخلّي يومك له معنى", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color(0xFFE8F0EA))) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("ملخص يومك", color = ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text(if (tasks.isEmpty()) "يوم جديد، فرصة جديدة" else "أنت بتتقدم، كمّل بنفس الهدوء", color = muted, fontSize = 12.sp)
                        }
                        Box(Modifier.size(84.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(progress = { percent / 100f }, modifier = Modifier.fillMaxSize(), strokeWidth = 8.dp, color = accent, trackColor = androidx.compose.ui.graphics.Color(0xFFD1DED4))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$percent%", color = ink, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
                                Text("إنجاز", color = muted, fontSize = 10.sp)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(Modifier.weight(1f), shape = RoundedCornerShape(14.dp), color = androidx.compose.ui.graphics.Color.White.copy(alpha = .78f)) {
                            Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) { Text("$done", color = ink, fontWeight = FontWeight.Bold, fontSize = 20.sp); Text("مكتملة", color = muted, fontSize = 11.sp) }
                        }
                        Surface(Modifier.weight(1f), shape = RoundedCornerShape(14.dp), color = androidx.compose.ui.graphics.Color.White.copy(alpha = .78f)) {
                            Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) { Text("\${tasks.size - done}", color = ink, fontWeight = FontWeight.Bold, fontSize = 20.sp); Text("متبقية", color = muted, fontSize = 11.sp) }
                        }
                    }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("هذا الأسبوع", fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.weight(1f))
                    Text(today.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy", java.util.Locale("ar"))), color = muted, fontSize = 12.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val dayNames = listOf("إث", "ث", "أر", "خ", "ج", "س", "أح")
                    val monday = today.with(java.time.DayOfWeek.MONDAY)
                    (0..6).forEach { offset ->
                        val date = monday.plusDays(offset.toLong()); val selected = date == today
                        Surface(Modifier.weight(1f), shape = RoundedCornerShape(16.dp), color = if (selected) accent else MaterialTheme.colorScheme.surface,
                            border = if (selected) null else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                            Column(Modifier.padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(dayNames[offset], color = if (selected) androidx.compose.ui.graphics.Color.White else muted, fontSize = 10.sp)
                                Text(date.dayOfMonth.toString(), color = if (selected) androidx.compose.ui.graphics.Color.White else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                                Box(Modifier.size(4.dp)) { if (selected) Surface(Modifier.size(4.dp), shape = CircleShape, color = androidx.compose.ui.graphics.Color.White) {} }
                            }
                        }
                    }
                }
            }
        }
        item { Row(verticalAlignment = Alignment.CenterVertically) { Text("روتين اليوم", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f)); Text("\${tasks.size} مهام", color = muted, fontSize = 12.sp) } }
        if (tasks.isEmpty()) {
            item {
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                    Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Surface(Modifier.size(54.dp), shape = CircleShape, color = androidx.compose.ui.graphics.Color(0xFFE8F0EA)) { Box(contentAlignment = Alignment.Center) { Text("✦", color = accent, fontSize = 24.sp) } }
                        Text("لسه يومك فاضي", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text("أضف أول مهمة ورتّب يومك بطريقتك. مش هنضيف أي مهام من غير اختيارك.", color = muted, fontSize = 12.sp)
                        Button(onClick = add, shape = RoundedCornerShape(14.dp)) { Text("＋ أضف أول مهمة") }
                    }
                }
            }
        } else {
            items(tasks, key = { it.id }) { task ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = task.done, onCheckedChange = { toggle(task) })
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(task.title, fontWeight = FontWeight.SemiBold, color = if (task.done) muted else MaterialTheme.colorScheme.onSurface)
                            val details = listOf(task.category, task.priority, task.deadline).filter { it.isNotBlank() }.joinToString("  •  ")
                            if (details.isNotBlank()) Text(details, color = muted, fontSize = 11.sp)
                            if (task.note.isNotBlank()) Text(task.note, color = muted, fontSize = 12.sp)
                        }
                        TextButton(onClick = { delete(task) }) { Text("حذف", color = muted) }
                    }
                }
            }
        }
        item {
            Card(Modifier.fillMaxWidth().clickable(onClick = coach), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color(0xFF1D3329))) {
                Row(Modifier.padding(17.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(Modifier.size(42.dp), shape = CircleShape, color = androidx.compose.ui.graphics.Color.White.copy(alpha = .12f)) { Box(contentAlignment = Alignment.Center) { Text("✧", color = androidx.compose.ui.graphics.Color(0xFFD8E8DC), fontSize = 23.sp) } }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("محتاج ترتّب أفكارك؟", color = androidx.compose.ui.graphics.Color.White, fontWeight = FontWeight.Bold)
                        Text("كوتش يساعدك تخطط وتضيف مهامك", color = androidx.compose.ui.graphics.Color(0xFFB9C9BF), fontSize = 11.sp)
                    }
                    Text("←", color = androidx.compose.ui.graphics.Color.White, fontSize = 20.sp)
                }
            }
        }
    }
}

@Composable private fun TaskEditor(close: () -> Unit, save: (String, String, String, String, String) -> Unit) {
    var title by remember { mutableStateOf("") }; var note by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("عام") }; var deadline by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("متوسطة") }
    AlertDialog(onDismissRequest = close, title = { Text("مهمة جديدة") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            OutlinedTextField(title, { title = it }, label = { Text("اسم المهمة") }, singleLine = true)
            OutlinedTextField(note, { note = it }, label = { Text("تفاصيل وملاحظات") })
            OutlinedTextField(deadline, { deadline = it }, label = { Text("موعد اختياري") }, singleLine = true)
            Text("التصنيف")
            Row { listOf("عام", "دراسة", "عمل", "شخصي", "رياضة", "عبادة").forEach {
                FilterChip(category == it, { category = it }, label = { Text(it) })
            } }
            Text("الأولوية")
            Row { listOf("منخفضة", "متوسطة", "عالية").forEach {
                FilterChip(priority == it, { priority = it }, label = { Text(it) })
            } }
        }
    }, confirmButton = { Button(enabled = title.isNotBlank(), onClick = { save(title.trim(), note, category, deadline, priority) }) { Text("حفظ") } },
        dismissButton = { TextButton(close) { Text("إلغاء") } })
}

@Composable private fun Coach(tasks: List<Task>, close: () -> Unit, add: (String) -> Unit, deleteDone: () -> Unit) {
    var command by remember { mutableStateOf("") }; var message by remember { mutableStateOf("جرّب: أضف مهمة مذاكرة") }
    AlertDialog(onDismissRequest = close, title = { Text("كوتش روتينك ✧") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(message)
            OutlinedTextField(command, { command = it }, label = { Text("اكتب أمرك") })
            Button(onClick = {
                val s = command.trim()
                when {
                    s.isBlank() -> message = "اكتب الأمر أولًا."
                    listOf("أضف مهمة", "ضيف مهمة", "حط مهمة", "اضف مهمة").any(s::contains) -> {
                        val name = s.substringAfter("مهمة", "").trim().ifBlank { s }; message = "إضافة: $name"; add(name)
                    }
                    listOf("احذف المكتمل", "امسح المكتمل").any(s::contains) -> message = "عدد المهام المكتملة: " + tasks.count { it.done } + ". استخدم زر التأكيد."
                    else -> message = "لم أفهم الأمر بعد. جرّب: أضف مهمة + الاسم."
                }
            }, Modifier.fillMaxWidth()) { Text("نفّذ") }
            OutlinedButton(deleteDone, Modifier.fillMaxWidth(), enabled = tasks.any { it.done }) { Text("تأكيد حذف المكتمل") }
        }
    }, confirmButton = { TextButton(close) { Text("إغلاق") } })
}

@Composable private fun Intro(finish: () -> Unit) {
    var index by remember { mutableIntStateOf(0) }; var answers by remember { mutableStateOf(List(5) { "" }) }
    val qs = listOf("أهم هدف؟" to listOf("الدراسة", "الشغل", "العبادة", "تطوير نفسي"),
        "بداية يومك؟" to listOf("بدري", "الصبح", "الظهر", "متغير"),
        "وقتك المتاح؟" to listOf("أقل من ساعة", "1–2 ساعة", "3 ساعات أو أكثر"),
        "أولوية التطوير؟" to listOf("التركيز", "اللياقة", "العادات", "إدارة الوقت"),
        "شكل الجدول؟" to listOf("مرن", "مواعيد محددة", "مزيج"))
    AlertDialog(onDismissRequest = finish, title = { Text("إعداد روتينك") }, text = {
        Column { Text("سؤال " + (index + 1) + " من 5"); Text(qs[index].first, fontWeight = FontWeight.Bold)
            qs[index].second.forEach { option -> Row(verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().clickable { answers = answers.toMutableList().also { a -> a[index] = option } }) {
                RadioButton(answers[index] == option, { answers = answers.toMutableList().also { a -> a[index] = option } }); Text(option)
            } }
        }
    }, confirmButton = { Button(onClick = { if (index == 4) finish() else index++ }) { Text(if (index == 4) "إنهاء" else "التالي") } },
        dismissButton = { TextButton(finish) { Text("تخطي") } })
}

@Composable private fun Worship(modifier: Modifier) {
    LazyColumn(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("عبادة", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
        item { Panel { Text("مواقيت الصلاة", fontWeight = FontWeight.Bold); Text("سيتم عرض المواعيد بعد تحديد المدينة أو السماح بالموقع وربط طريقة حساب موثوقة.") } }
        item { Panel { Text("القرآن الكريم", fontWeight = FontWeight.Bold); Text("قراءة وبحث وحفظ موضعك؛ يلزم ربط نص موثوق ومرخص قبل تفعيل المصحف.") } }
        item { Panel { Text("الأذكار والورد", fontWeight = FontWeight.Bold); Text("متابعة الأذكار والورد اليومي والتقدم.") } }
        item { Panel { Text("القبلة والتسبيح", fontWeight = FontWeight.Bold); Text("سيتم تفعيل البوصلة والقبلة بعد ربط صلاحيات الموقع ومستشعر الاتجاه.") } }
    }
}

@Composable private fun Growth(modifier: Modifier) {
    var water by remember { mutableIntStateOf(0) }; var mood by remember { mutableStateOf("جيد") }
    LazyColumn(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("تطوير ولياقة", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
        item { Panel { Text("الماء", fontWeight = FontWeight.Bold); Text("$water أكواب")
            Row { OutlinedButton(onClick = { if (water > 0) water-- }) { Text("−") }; Button(onClick = { water++ }) { Text("＋ كوب") } } } }
        item { Panel { Text("طاقتك اليوم", fontWeight = FontWeight.Bold); Row { listOf("منخفض", "متوسط", "جيد").forEach {
            FilterChip(mood == it, { mood = it }, label = { Text(it) })
        } } } }
        item { Panel { Text("العادات", fontWeight = FontWeight.Bold); Text("أضف عاداتك وتابع انتظامك.") } }
        item { Panel { Text("المال والتغذية والتمارين", fontWeight = FontWeight.Bold); Text("أقسام تنظيمية قيد التطوير، وليست بديلًا عن مختص.") } }
    }
}

@Composable private fun Timer(modifier: Modifier) {
    var minutes by remember { mutableIntStateOf(25) }; var remaining by remember { mutableIntStateOf(1500) }
    var running by remember { mutableStateOf(false) }
    LaunchedEffect(running) { while (running && remaining > 0) { delay(1000); remaining-- }; if (remaining == 0) running = false }
    LaunchedEffect(minutes) { if (!running) remaining = minutes * 60 }
    Column(modifier.fillMaxSize().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text("مؤقت التركيز", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp)); Text("%02d:%02d".format(remaining / 60, remaining % 60), fontSize = 54.sp, fontWeight = FontWeight.Bold)
        Row { listOf(15, 25, 45, 60).forEach { m -> FilterChip(minutes == m, { minutes = m; remaining = m * 60; running = false }, label = { Text("$m د") }) } }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { running = !running }, enabled = remaining > 0) { Text(if (running) "إيقاف" else "ابدأ") }
            OutlinedButton(onClick = { running = false; remaining = minutes * 60 }) { Text("إعادة") }
        }
        Text("المؤقت يعمل داخل التطبيق حاليًا؛ الإشعار المستمر وخدمة الخلفية ضمن مرحلة التنبيهات.")
    }
}

@Composable private fun Quiz(modifier: Modifier) {
    var choice by remember { mutableStateOf("") }; var result by remember { mutableStateOf(false) }
    Column(modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("اختبار", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Panel { Text("اختبار الأولويات", fontWeight = FontWeight.Bold); Text("لما يكون عندك مهام كتير، بتبدأ بإيه؟")
            listOf("الأهم والأقرب موعدًا", "الأسهل", "حسب المزاج", "أقسم وقتي").forEach {
                Row(verticalAlignment = Alignment.CenterVertically) { RadioButton(choice == it, { choice = it; result = false }); Text(it) }
            }
            Button(onClick = { result = true }, enabled = choice.isNotBlank()) { Text("اعرض النتيجة") }
            if (result) Text("اختيارك: $choice. هذا سؤال للتأمل وليس اختبارًا تشخيصيًا أو مقياسًا علميًا.")
        }
    }
}

@Composable private fun Settings(dark: Boolean, english: Boolean, setDark: (Boolean) -> Unit,
                                 setEnglish: (Boolean) -> Unit, close: () -> Unit) {
    AlertDialog(onDismissRequest = close, title = { Text("الإعدادات") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) { Text("الوضع الداكن", Modifier.weight(1f)); Switch(dark, setDark) }
            Row(verticalAlignment = Alignment.CenterVertically) { Text("English", Modifier.weight(1f)); Switch(english, setEnglish) }
            Text("المهام محفوظة محليًا على الجهاز.")
            Text("التنبيهات والنسخ الاحتياطي والقفل بالبصمة وإدارة البيانات المتقدمة لم تُنفذ بعد.")
        }
    }, confirmButton = { TextButton(close) { Text("تم") } })
}
