package ru.school.raspisanie8a

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class Lesson(val number: Int, val time: String, val subject: String, val room: String = "")

private val days = listOf("ПН", "ВТ", "СР", "ЧТ", "ПТ")
private val initial = listOf(
    listOf(
        Lesson(6,"13:05–13:40","Разговоры о важном"), Lesson(7,"13:55–14:30","История"),
        Lesson(8,"14:40–15:15","Тренер"), Lesson(9,"15:25–16:00","Химия"),
        Lesson(10,"16:10–16:45","Русский язык"), Lesson(11,"16:55–17:30","Алгебра"),
        Lesson(12,"17:35–18:10","Английский")
    ),
    listOf(
        Lesson(6,"12:35–13:15","Профильный предмет"), Lesson(7,"13:35–14:15","ОБЗР"),
        Lesson(8,"14:30–15:10","История СК"), Lesson(9,"15:20–16:00","География"),
        Lesson(10,"16:10–16:50","Физика"), Lesson(11,"17:00–17:40","Физкультура"),
        Lesson(12,"17:45–18:25","Музыка")
    ),
    listOf(
        Lesson(6,"12:35–13:15","Русский язык"), Lesson(7,"13:35–14:15","Литература"),
        Lesson(8,"14:30–15:10","История"), Lesson(9,"15:20–16:00","Биология"),
        Lesson(10,"16:10–16:50","Английский"), Lesson(11,"17:00–17:40","Алгебра"),
        Lesson(12,"17:45–18:25","Геометрия")
    ),
    listOf(
        Lesson(6,"12:35–13:15","Химия"), Lesson(7,"13:35–14:15","Физика"),
        Lesson(8,"14:30–15:10","Русский язык"), Lesson(9,"15:20–16:00","Литература"),
        Lesson(10,"16:10–16:50","Информатика"), Lesson(11,"17:00–17:40","География")
    ),
    listOf(
        Lesson(6,"12:35–13:15","Физкультура"), Lesson(7,"13:35–14:15","Биология"),
        Lesson(8,"14:30–15:10","Технология"), Lesson(9,"15:20–16:00","Английский"),
        Lesson(10,"16:10–16:50","Алгебра"), Lesson(11,"17:00–17:40","Геометрия"),
        Lesson(12,"17:45–18:25","История")
    )
)

private val ink = Color(0xFF17233D)
private val muted = Color(0xFF78849A)
private val accent = Color(0xFF5578E8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ScheduleApp() }
    }
}

@Composable
private fun ScheduleApp() {
    var selectedDay by remember { mutableIntStateOf(0) }
    var schedule by remember { mutableStateOf(initial) }
    var editing by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var clock by remember { mutableStateOf("--:--:--") }

    LaunchedEffect(Unit) {
        while (true) {
            clock = java.time.ZonedDateTime.now(ZoneId.of("Europe/Moscow"))
                .format(DateTimeFormatter.ofPattern("HH:mm:ss"))
            delay(1000)
        }
    }

    MaterialTheme(colorScheme = lightColorScheme(primary = accent, background = Color(0xFFF3F6FC))) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.linearGradient(listOf(Color(0xFFEAF0FF), Color(0xFFF7F8FC), Color(0xFFE8F5F7)))
            )
        ) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
            ) {
                Spacer(Modifier.height(24.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("ШКОЛЬНЫЙ ДЕНЬ", color = muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        Text("Расписание 8А", color = ink, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Box(Modifier.size(48.dp).background(Color.White.copy(.65f), CircleShape).border(1.dp, Color.White, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.School, null, tint = accent)
                    }
                }
                Spacer(Modifier.height(18.dp))
                GlassCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("МОСКОВСКОЕ ВРЕМЯ", color = muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                            AnimatedContent(clock, label = "clock") { value ->
                                Text(value, color = ink, fontSize = 32.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            }
                            Text("Europe / Moscow · UTC+3", color = muted, fontSize = 12.sp)
                        }
                        Box(Modifier.size(54.dp).background(Brush.linearGradient(listOf(Color(0xFFDFE8FF), Color(0xFFE4F7F5))), CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.AccessTime, null, tint = accent, modifier = Modifier.size(26.dp))
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
                Text("ДНИ НЕДЕЛИ", color = muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.7.sp)
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth().background(Color.White.copy(.38f), RoundedCornerShape(20.dp)).padding(5.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    days.forEachIndexed { index, day ->
                        val active = selectedDay == index
                        Box(
                            Modifier.weight(1f).background(if (active) Color.White.copy(.95f) else Color.Transparent, RoundedCornerShape(15.dp))
                                .border(if (active) 1.dp else 0.dp, Color.White, RoundedCornerShape(15.dp))
                                .clickable { selectedDay = index }.padding(vertical = 13.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(day, color = if (active) accent else muted, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
                Spacer(Modifier.height(22.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Уроки", color = ink, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("${schedule[selectedDay].size} занятий", color = muted, fontSize = 12.sp)
                }
                Spacer(Modifier.height(12.dp))
                AnimatedContent(selectedDay, label = "daySchedule") { day ->
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        schedule[day].forEachIndexed { index, lesson ->
                            LessonCard(lesson, index, onClick = { editing = day to index })
                        }
                    }
                }
                Spacer(Modifier.height(22.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Waves, null, tint = accent, modifier = Modifier.size(18.dp))
                    Text("Нажми на урок, чтобы изменить предмет или время", color = muted, fontSize = 12.sp)
                }
                Spacer(Modifier.height(32.dp))
            }
        }
    }

    editing?.let { (day, index) ->
        val lesson = schedule[day][index]
        var subject by remember(lesson) { mutableStateOf(lesson.subject) }
        var time by remember(lesson) { mutableStateOf(lesson.time) }
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text("Изменить урок ${lesson.number}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(subject, { subject = it }, label = { Text("Предмет") }, singleLine = true)
                    OutlinedTextField(time, { time = it }, label = { Text("Время") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val updated = schedule.toMutableList()
                    val dayLessons = updated[day].toMutableList()
                    dayLessons[index] = lesson.copy(subject = subject, time = time)
                    updated[day] = dayLessons
                    schedule = updated
                    editing = null
                }) { Text("Сохранить") }
            },
            dismissButton = { TextButton(onClick = { editing = null }) { Text("Отмена") } }
        )
    }
}

@Composable
private fun GlassCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.background(
            Brush.linearGradient(listOf(Color.White.copy(.82f), Color.White.copy(.48f))),
            RoundedCornerShape(26.dp)
        ).border(1.dp, Color.White.copy(.9f), RoundedCornerShape(26.dp)),
        content = content
    )
}

@Composable
private fun LessonCard(lesson: Lesson, index: Int, onClick: () -> Unit) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (pressed) .985f else 1f, tween(180, easing = FastOutSlowInEasing), label = "cardScale")
    GlassCard(
        Modifier.fillMaxWidth().scale(scale).clickable {
            pressed = true
            onClick()
            pressed = false
        }
    ) {
        Row(Modifier.padding(horizontal = 15.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(42.dp).background(
                    Brush.linearGradient(listOf(Color(0xFFDCE6FF), Color(0xFFE8F7F5))),
                    RoundedCornerShape(14.dp)
                ),
                contentAlignment = Alignment.Center
            ) {
                Text(lesson.number.toString(), color = accent, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(lesson.subject, color = ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Text(lesson.time, color = muted, fontSize = 12.sp, letterSpacing = .3.sp)
            }
            Icon(Icons.Rounded.Edit, null, tint = Color(0xFF9AA8C2), modifier = Modifier.size(17.dp))
        }
    }
}
