package com.smartutilityhub.app.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartutilityhub.app.data.preferences.CalcHistoryEntry
import com.smartutilityhub.app.ui.viewmodel.CalculatorUiState
import com.smartutilityhub.app.ui.viewmodel.CalculatorViewModel

private enum class CalcKeyType { NUMBER, OPERATOR, ACTION, EQUALS }

private data class CalcKey(
    val label: String,
    val type: CalcKeyType,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    uiState: CalculatorUiState,
    history: List<CalcHistoryEntry>,
    hapticEnabled: Boolean,
    viewModel: CalculatorViewModel
) {
    val haptic = LocalHapticFeedback.current
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    var showHistory by remember { mutableStateOf(false) }

    val triggerHaptic = {
        if (hapticEnabled) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    val scrollState = rememberScrollState()
    LaunchedEffect(uiState.expression) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    val keyRows = remember(viewModel) {
        listOf(
            listOf(
                CalcKey("AC", CalcKeyType.ACTION) { viewModel.onClear() },
                CalcKey("( )", CalcKeyType.ACTION) { viewModel.onParenthesis() },
                CalcKey("%", CalcKeyType.ACTION) { viewModel.onPercent() },
                CalcKey("÷", CalcKeyType.OPERATOR) { viewModel.onOperator("÷") }
            ),
            listOf(
                CalcKey("7", CalcKeyType.NUMBER) { viewModel.onDigit("7") },
                CalcKey("8", CalcKeyType.NUMBER) { viewModel.onDigit("8") },
                CalcKey("9", CalcKeyType.NUMBER) { viewModel.onDigit("9") },
                CalcKey("×", CalcKeyType.OPERATOR) { viewModel.onOperator("×") }
            ),
            listOf(
                CalcKey("4", CalcKeyType.NUMBER) { viewModel.onDigit("4") },
                CalcKey("5", CalcKeyType.NUMBER) { viewModel.onDigit("5") },
                CalcKey("6", CalcKeyType.NUMBER) { viewModel.onDigit("6") },
                CalcKey("−", CalcKeyType.OPERATOR) { viewModel.onOperator("−") }
            ),
            listOf(
                CalcKey("1", CalcKeyType.NUMBER) { viewModel.onDigit("1") },
                CalcKey("2", CalcKeyType.NUMBER) { viewModel.onDigit("2") },
                CalcKey("3", CalcKeyType.NUMBER) { viewModel.onDigit("3") },
                CalcKey("+", CalcKeyType.OPERATOR) { viewModel.onOperator("+") }
            ),
            listOf(
                CalcKey("±", CalcKeyType.NUMBER) { viewModel.onToggleSign() },
                CalcKey("0", CalcKeyType.NUMBER) { viewModel.onDigit("0") },
                CalcKey(".", CalcKeyType.NUMBER) { viewModel.onDecimal() },
                CalcKey("=", CalcKeyType.EQUALS) { viewModel.onEquals() }
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top header bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Calculator",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = {
                        val toCopy = uiState.previewResult.ifBlank { uiState.expression }
                        if (toCopy.isNotBlank()) {
                            clipboard.setText(AnnotatedString(toCopy))
                            Toast.makeText(context, "Copied $toCopy", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copy result",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(
                    onClick = { showHistory = true },
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = "History",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }

        // Display Panel
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 12.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(26.dp))
                .padding(horizontal = 22.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.End
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState),
                contentAlignment = Alignment.CenterEnd
            ) {
                val displayText = uiState.expression.ifEmpty { "0" }
                val exprFontSize = when {
                    displayText.length <= 9 -> 48.sp
                    displayText.length <= 14 -> 36.sp
                    displayText.length <= 20 -> 28.sp
                    else -> 22.sp
                }
                Text(
                    text = displayText,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = exprFontSize,
                        lineHeight = exprFontSize * 1.15f,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (uiState.isError) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                    maxLines = 1
                )
            }

            Spacer(Modifier.height(10.dp))

            AnimatedContent(
                targetState = if (uiState.isError) (uiState.errorMessage ?: "Error") else uiState.previewResult,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "calcPreview"
            ) { preview ->
                Text(
                    text = if (preview.isBlank()) " " else if (uiState.isError) preview else "= $preview",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (uiState.isError) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (history.isNotEmpty()) "${history.size} saved in history" else "Tap history to view log",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.clickable { showHistory = true }
                )
                IconButton(
                    onClick = {
                        triggerHaptic()
                        viewModel.onBackspace()
                    },
                    enabled = uiState.expression.isNotEmpty()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = "Backspace",
                        tint = if (uiState.expression.isNotEmpty())
                            MaterialTheme.colorScheme.onSurface
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                    )
                }
            }
        }

        // Keypad
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            keyRows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { key ->
                        CalculatorButton(
                            key = key,
                            onPress = {
                                triggerHaptic()
                                key.onClick()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.18f)
                        )
                    }
                }
            }
        }
    }

    if (showHistory) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showHistory = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Calculation History",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (history.isNotEmpty()) {
                        TextButton(onClick = { viewModel.clearHistory() }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.size(4.dp))
                            Text("Clear")
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (history.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No calculations saved yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(history, key = { "${it.timestamp}_${it.expression}" }) { entry ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        viewModel.applyHistoryEntry(entry)
                                        showHistory = false
                                    }
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = entry.expression,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "= ${entry.result}",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalculatorButton(
    key: CalcKey,
    onPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 700f),
        label = "keyScale"
    )

    val containerColor: Color
    val contentColor: Color
    val borderColor: Color

    when (key.type) {
        CalcKeyType.NUMBER -> {
            containerColor = MaterialTheme.colorScheme.surface
            contentColor = MaterialTheme.colorScheme.onSurface
            borderColor = MaterialTheme.colorScheme.outlineVariant
        }
        CalcKeyType.ACTION -> {
            containerColor = MaterialTheme.colorScheme.surfaceVariant
            contentColor = if (key.label == "AC") MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.onSurface
            borderColor = Color.Transparent
        }
        CalcKeyType.OPERATOR -> {
            containerColor = MaterialTheme.colorScheme.primaryContainer
            contentColor = MaterialTheme.colorScheme.primary
            borderColor = Color.Transparent
        }
        CalcKeyType.EQUALS -> {
            containerColor = MaterialTheme.colorScheme.primary
            contentColor = MaterialTheme.colorScheme.onPrimary
            borderColor = Color.Transparent
        }
    }

    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(20.dp))
            .background(containerColor)
            .then(
                if (borderColor != Color.Transparent)
                    Modifier.border(1.dp, borderColor, RoundedCornerShape(20.dp))
                else Modifier
            )
            .pointerInput(key) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        onPress()
                        tryAwaitRelease()
                        pressed = false
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = key.label,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = if (key.type == CalcKeyType.NUMBER) FontWeight.Medium else FontWeight.Bold,
                fontSize = if (key.label == "( )") 20.sp else 25.sp
            ),
            color = contentColor
        )
    }
}
