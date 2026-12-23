package com.smartutilityhub.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.StickyNote2
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartutilityhub.app.data.local.NoteEntity
import com.smartutilityhub.app.data.local.TodoEntity
import com.smartutilityhub.app.data.local.TodoPriority
import com.smartutilityhub.app.data.preferences.ThemeMode
import com.smartutilityhub.app.data.preferences.UserPreferences
import com.smartutilityhub.app.ui.components.SectionHeader
import com.smartutilityhub.app.ui.components.SurfaceCard
import com.smartutilityhub.app.ui.navigation.AppDestination
import com.smartutilityhub.app.ui.theme.NoteColorPalettes
import com.smartutilityhub.app.ui.viewmodel.HomeUiState
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    preferences: UserPreferences,
    onNavigate: (AppDestination) -> Unit,
    onToggleTheme: () -> Unit,
    onToggleTodo: (TodoEntity) -> Unit
) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1000L)
        }
    }

    val isDark = when (preferences.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val greeting = when (now.hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..20 -> "Good evening"
        else -> "Good night"
    }

    val displayGreeting = if (preferences.userName.isNotBlank()) {
        "$greeting, ${preferences.userName}"
    } else {
        greeting
    }

    val timePattern = when {
        preferences.is24HourFormat && preferences.showSeconds -> "HH:mm:ss"
        preferences.is24HourFormat -> "HH:mm"
        preferences.showSeconds -> "hh:mm:ss a"
        else -> "hh:mm a"
    }
    val formattedTime = remember(now, timePattern) {
        now.format(DateTimeFormatter.ofPattern(timePattern, Locale.getDefault()))
    }
    val formattedDate = remember(now.toLocalDate()) {
        now.format(DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.getDefault()))
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SMART UTILITY HUB",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = displayGreeting,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "Toggle theme",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { onNavigate(AppDestination.Settings) },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Hero live clock + productivity gradient card
        item {
            val heroGradient = Brush.linearGradient(
                colors = if (isDark) {
                    listOf(Color(0xFF3730A3), Color(0xFF4F46E5), Color(0xFF0F766E))
                } else {
                    listOf(Color(0xFF4338CA), Color(0xFF6366F1), Color(0xFF0D9488))
                }
            )
            val animatedProgress by animateFloatAsState(
                targetValue = uiState.completionProgress,
                animationSpec = tween(600),
                label = "homeProgress"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(heroGradient)
                    .clickable { onNavigate(AppDestination.Clock) }
                    .padding(22.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Text(
                                text = formattedDate,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = formattedTime,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFeatureSettings = "tnum",
                                    fontSize = 34.sp
                                ),
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = "Open clock",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    // Progress strip inside hero
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Daily Task Progress",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Text(
                                text = "${uiState.completedTodos}/${uiState.totalTodos} done",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFeatureSettings = "tnum"
                                ),
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(CircleShape),
                            color = Color(0xFF5EEAD4),
                            trackColor = Color.White.copy(alpha = 0.25f),
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
            }
        }

        // Quick Tools 2x2 Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(title = "Quick Tools")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickToolCard(
                        modifier = Modifier.weight(1f),
                        title = "Calculator",
                        subtitle = "Fast & exact",
                        icon = Icons.Rounded.Calculate,
                        accent = Color(0xFF4F46E5),
                        containerTint = if (isDark) Color(0xFF1F244D) else Color(0xFFEEF2FF),
                        onClick = { onNavigate(AppDestination.Calculator) }
                    )
                    QuickToolCard(
                        modifier = Modifier.weight(1f),
                        title = "Clock & Timer",
                        subtitle = "Live • Lap • Alarm",
                        icon = Icons.Rounded.Schedule,
                        accent = Color(0xFF0D9488),
                        containerTint = if (isDark) Color(0xFF103333) else Color(0xFFCCFBF1),
                        onClick = { onNavigate(AppDestination.Clock) }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickToolCard(
                        modifier = Modifier.weight(1f),
                        title = "Notes",
                        subtitle = "${uiState.noteCount} saved",
                        icon = Icons.AutoMirrored.Rounded.StickyNote2,
                        accent = Color(0xFFD97706),
                        containerTint = if (isDark) Color(0xFF332612) else Color(0xFFFEF3C7),
                        onClick = { onNavigate(AppDestination.Notes) }
                    )
                    QuickToolCard(
                        modifier = Modifier.weight(1f),
                        title = "To-Do List",
                        subtitle = "${uiState.pendingTodoCount} active",
                        icon = Icons.Rounded.CheckCircle,
                        accent = Color(0xFFE11D48),
                        containerTint = if (isDark) Color(0xFF381623) else Color(0xFFFFE4E6),
                        onClick = { onNavigate(AppDestination.Todos) }
                    )
                }
            }
        }

        // Upcoming Tasks preview
        if (uiState.pendingTodos.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Up Next",
                    actionLabel = "View all",
                    onActionClick = { onNavigate(AppDestination.Todos) }
                )
            }
            items(uiState.pendingTodos, key = { "home_todo_${it.id}" }) { todo ->
                HomeTodoPreviewCard(
                    todo = todo,
                    onToggle = { onToggleTodo(todo) },
                    onClick = { onNavigate(AppDestination.Todos) }
                )
            }
        }

        // Recent Notes preview
        if (uiState.recentNotes.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Recent Notes",
                    actionLabel = "See all",
                    onActionClick = { onNavigate(AppDestination.Notes) }
                )
            }
            items(uiState.recentNotes, key = { "home_note_${it.id}" }) { note ->
                HomeNotePreviewCard(
                    note = note,
                    isDark = isDark,
                    onClick = { onNavigate(AppDestination.Notes) }
                )
            }
        }
    }
}

@Composable
private fun QuickToolCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    containerTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SurfaceCard(
        modifier = modifier.clickable(onClick = onClick),
        cornerRadius = 22
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(containerTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accent,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun HomeTodoPreviewCard(
    todo: TodoEntity,
    onToggle: () -> Unit,
    onClick: () -> Unit
) {
    val priorityColor = when (todo.priority) {
        TodoPriority.HIGH -> Color(0xFFE11D48)
        TodoPriority.MEDIUM -> Color(0xFFD97706)
        else -> Color(0xFF0D9488)
    }

    SurfaceCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        cornerRadius = 18
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(
                onClick = onToggle,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = if (todo.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = "Complete task",
                    tint = if (todo.isDone) MaterialTheme.colorScheme.secondary else priorityColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = todo.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (todo.note.isNotBlank()) {
                    Text(
                        text = todo.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(priorityColor)
            )
        }
    }
}

@Composable
private fun HomeNotePreviewCard(
    note: NoteEntity,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val palette = NoteColorPalettes.getOrElse(note.colorIndex) { NoteColorPalettes.first() }
    val bg = if (isDark) palette.darkBg else palette.lightBg

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .border(1.dp, palette.accent.copy(alpha = 0.28f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (note.isPinned) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = "Pinned",
                        tint = palette.accent,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (note.content.isNotBlank()) {
                Text(
                    text = note.content,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
