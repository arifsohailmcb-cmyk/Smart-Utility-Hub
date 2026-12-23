package com.smartutilityhub.app.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.smartutilityhub.app.data.preferences.ThemeMode
import com.smartutilityhub.app.data.preferences.UserPreferences
import com.smartutilityhub.app.data.repository.HubRepository
import com.smartutilityhub.app.ui.screens.CalculatorScreen
import com.smartutilityhub.app.ui.screens.ClockScreen
import com.smartutilityhub.app.ui.screens.HomeScreen
import com.smartutilityhub.app.ui.screens.NotesScreen
import com.smartutilityhub.app.ui.screens.SettingsScreen
import com.smartutilityhub.app.ui.screens.TodosScreen
import com.smartutilityhub.app.ui.viewmodel.CalculatorViewModel
import com.smartutilityhub.app.ui.viewmodel.ClockViewModel
import com.smartutilityhub.app.ui.viewmodel.HomeViewModel
import com.smartutilityhub.app.ui.viewmodel.MainViewModel
import com.smartutilityhub.app.ui.viewmodel.NotesViewModel
import com.smartutilityhub.app.ui.viewmodel.TodosViewModel

@Composable
fun SmartUtilityNavHost(
    repository: HubRepository,
    mainViewModel: MainViewModel,
    preferences: UserPreferences
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppDestination.Home.route

    val showBottomBar = currentRoute != AppDestination.Settings.route

    val homeViewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory(repository))
    val calculatorViewModel: CalculatorViewModel = viewModel(
        factory = CalculatorViewModel.Factory(repository.preferencesRepository)
    )
    val clockViewModel: ClockViewModel = viewModel()
    val notesViewModel: NotesViewModel = viewModel(factory = NotesViewModel.Factory(repository))
    val todosViewModel: TodosViewModel = viewModel(factory = TodosViewModel.Factory(repository))

    val isSystemDark = isSystemInDarkTheme()

    val navigateTo: (AppDestination) -> Unit = { dest ->
        if (dest == AppDestination.Settings) {
            navController.navigate(dest.route) {
                launchSingleTop = true
            }
        } else {
            navController.navigate(dest.route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                SmartBottomBar(
                    currentRoute = currentRoute,
                    onSelect = navigateTo
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.Home.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            enterTransition = {
                fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 28 }
            },
            exitTransition = {
                fadeOut(tween(180))
            },
            popEnterTransition = {
                fadeIn(tween(220))
            },
            popExitTransition = {
                fadeOut(tween(180)) + slideOutVertically(tween(180)) { it / 28 }
            }
        ) {
            composable(AppDestination.Home.route) {
                val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()
                HomeScreen(
                    uiState = homeState,
                    preferences = preferences,
                    onNavigate = navigateTo,
                    onToggleTheme = {
                        val currentlyDark = when (preferences.themeMode) {
                            ThemeMode.SYSTEM -> isSystemDark
                            ThemeMode.DARK -> true
                            ThemeMode.LIGHT -> false
                        }
                        mainViewModel.setThemeMode(if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK)
                    },
                    onToggleTodo = homeViewModel::toggleTodo
                )
            }

            composable(AppDestination.Calculator.route) {
                val calcState by calculatorViewModel.uiState.collectAsStateWithLifecycle()
                val history by calculatorViewModel.history.collectAsStateWithLifecycle()
                CalculatorScreen(
                    uiState = calcState,
                    history = history,
                    hapticEnabled = preferences.hapticFeedback,
                    viewModel = calculatorViewModel
                )
            }

            composable(AppDestination.Clock.route) {
                val stopwatch by clockViewModel.stopwatch.collectAsStateWithLifecycle()
                val timer by clockViewModel.timer.collectAsStateWithLifecycle()
                ClockScreen(
                    preferences = preferences,
                    stopwatchState = stopwatch,
                    timerState = timer,
                    onToggle24Hour = mainViewModel::set24HourFormat,
                    onToggleSeconds = mainViewModel::setShowSeconds,
                    onToggleStopwatch = clockViewModel::toggleStopwatch,
                    onLapStopwatch = clockViewModel::recordLap,
                    onResetStopwatch = clockViewModel::resetStopwatch,
                    onSetTimerPreset = clockViewModel::setTimerPreset,
                    onToggleTimer = clockViewModel::toggleTimer,
                    onResetTimer = clockViewModel::resetTimer
                )
            }

            composable(AppDestination.Notes.route) {
                val notesState by notesViewModel.uiState.collectAsStateWithLifecycle()
                NotesScreen(
                    uiState = notesState,
                    themeMode = preferences.themeMode,
                    viewModel = notesViewModel
                )
            }

            composable(AppDestination.Todos.route) {
                val todosState by todosViewModel.uiState.collectAsStateWithLifecycle()
                TodosScreen(
                    uiState = todosState,
                    viewModel = todosViewModel
                )
            }

            composable(AppDestination.Settings.route) {
                SettingsScreen(
                    preferences = preferences,
                    onBack = { navController.popBackStack() },
                    onThemeModeChange = mainViewModel::setThemeMode,
                    onDynamicColorChange = mainViewModel::setDynamicColor,
                    on24HourChange = mainViewModel::set24HourFormat,
                    onShowSecondsChange = mainViewModel::setShowSeconds,
                    onHapticChange = mainViewModel::setHapticFeedback,
                    onUserNameChange = mainViewModel::setUserName,
                    onClearNotes = mainViewModel::clearAllNotes,
                    onClearTodos = mainViewModel::clearAllTodos,
                    onClearCalcHistory = mainViewModel::clearCalcHistory
                )
            }
        }
    }
}

@Composable
private fun SmartBottomBar(
    currentRoute: String,
    onSelect: (AppDestination) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 10.dp,
                    shape = RoundedCornerShape(24.dp),
                    ambientColor = Color.Black.copy(alpha = 0.08f),
                    spotColor = Color.Black.copy(alpha = 0.12f)
                )
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppDestination.bottomNavItems.forEach { dest ->
                val selected = currentRoute == dest.route
                val interactionSource = remember { MutableInteractionSource() }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                            else Color.Transparent
                        )
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) { onSelect(dest) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    val icon = if (selected) dest.selectedIcon else dest.unselectedIcon
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = dest.label,
                            tint = if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = dest.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
