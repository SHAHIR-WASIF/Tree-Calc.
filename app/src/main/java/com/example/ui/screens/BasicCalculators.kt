package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.CalculatorViewModel
import com.example.ui.ProgrammerBase
import com.example.ui.components.DisplayLayout
import com.example.ui.components.KeysGrid
import com.example.util.MathEvaluator
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

@Composable
fun StandardCalculatorView(viewModel: CalculatorViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        DisplayLayout(
            expression = viewModel.currentExpression,
            result = viewModel.lastCalculatedResult,
            livePreview = viewModel.livePreviewResult,
            memoryValue = viewModel.memoryValue,
            onMemoryBadgeClick = { viewModel.onButtonClick("MR") },
            modifier = Modifier.weight(1f)
        )

        // Compact Memory pill row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("MC", "MR", "M+", "M-").forEach { memKey ->
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clip(CircleShape)
                        .clickable { viewModel.onButtonClick(memKey) }
                        .testTag("key_btn_$memKey")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = memKey,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Google Calculator 5x4 keypad
        val keys = remember {
            listOf(
                listOf("AC", "()", "%", "÷"),
                listOf("7", "8", "9", "×"),
                listOf("4", "5", "6", "-"),
                listOf("1", "2", "3", "+"),
                listOf("0", ".", "⌫", "=")
            )
        }

        KeysGrid(
            keys = keys,
            buttonShapeProgress = viewModel.buttonShapeProgress,
            hapticEnabled = viewModel.isHapticEnabled,
            maxButtonHeight = 64.dp,
            onKeyClick = { viewModel.onButtonClick(it) }
        )
    }
}

@Composable
fun ScientificCalculatorView(viewModel: CalculatorViewModel) {
    val inv = viewModel.isScientificInverse

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        DisplayLayout(
            expression = viewModel.currentExpression,
            result = viewModel.lastCalculatedResult,
            livePreview = viewModel.livePreviewResult,
            memoryValue = viewModel.memoryValue,
            onMemoryBadgeClick = { viewModel.onButtonClick("MR") },
            modifier = Modifier.weight(1f)
        )

        // Google Calculator style compact 2-row Scientific strip above the 5x4 keypad
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ScientificPillKey(
                    label = if (viewModel.isRadMode) "RAD" else "DEG",
                    highlighted = viewModel.isRadMode,
                    onClick = { viewModel.isRadMode = !viewModel.isRadMode },
                    modifier = Modifier.weight(1.1f).testTag("scientist_rad_deg_toggle")
                )
                ScientificPillKey(
                    label = "INV",
                    highlighted = inv,
                    onClick = { viewModel.isScientificInverse = !viewModel.isScientificInverse },
                    modifier = Modifier.weight(1f).testTag("scientific_inv_toggle")
                )
                ScientificPillKey(
                    label = "π",
                    onClick = { viewModel.onButtonClick("π") },
                    modifier = Modifier.weight(0.9f)
                )
                ScientificPillKey(
                    label = "e",
                    onClick = { viewModel.onButtonClick("e") },
                    modifier = Modifier.weight(0.9f)
                )
                ScientificPillKey(
                    label = "^",
                    onClick = { viewModel.onButtonClick("^") },
                    modifier = Modifier.weight(0.9f)
                )
                ScientificPillKey(
                    label = "!",
                    onClick = { viewModel.onButtonClick("!") },
                    modifier = Modifier.weight(0.9f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val trigRow = if (inv) {
                    listOf("asin", "acos", "atan", "eˣ", "10ˣ", "x²")
                } else {
                    listOf("sin", "cos", "tan", "ln", "log", "√")
                }
                trigRow.forEach { fn ->
                    ScientificPillKey(
                        label = fn,
                        onClick = { viewModel.onButtonClick(fn) },
                        modifier = Modifier.weight(1f)
                    )
                }
                ScientificPillKey(
                    label = "mod",
                    onClick = { viewModel.onButtonClick("mod") },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Standard Google Calculator 5x4 keypad
        val keys = remember {
            listOf(
                listOf("AC", "()", "%", "÷"),
                listOf("7", "8", "9", "×"),
                listOf("4", "5", "6", "-"),
                listOf("1", "2", "3", "+"),
                listOf("0", ".", "⌫", "=")
            )
        }

        KeysGrid(
            keys = keys,
            buttonShapeProgress = viewModel.buttonShapeProgress,
            hapticEnabled = viewModel.isHapticEnabled,
            maxButtonHeight = 56.dp,
            onKeyClick = { viewModel.onButtonClick(it) }
        )
    }
}

@Composable
private fun ScientificPillKey(
    label: String,
    highlighted: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "sci_pill_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "sci_pill_bg"
    )
    val txtColor = if (highlighted) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .height(38.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(bgColor)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .testTag("key_btn_$label"),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = label,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "sci_pill_text"
        ) { target ->
            Text(
                text = target,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = txtColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ProgrammerCalculatorView(viewModel: CalculatorViewModel) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val copyBaseValue: (String, String) -> Unit = { label, value ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, value))
        Toast.makeText(context, "$label copied: $value", Toast.LENGTH_SHORT).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Programmer & Bitwise",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            TextButton(
                onClick = {
                    viewModel.setProgrammerInputValue("0")
                    viewModel.programmerSecondValueDecimal = "0"
                },
                modifier = Modifier.testTag("programmer_clear_btn")
            ) {
                Text("Reset")
            }
        }

        // Base display rows (tap any base to switch active keypad input to that base)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ProgrammerBase.entries.forEach { base ->
                    val isSelected = viewModel.programmerActiveBase == base
                    val valueStr = viewModel.getProgrammerValueInBase(base)
                    BaseViewRow(
                        baseLabel = base.label,
                        valStr = valueStr,
                        isSelected = isSelected,
                        onSelect = { viewModel.programmerActiveBase = base },
                        onCopy = { copyBaseValue(base.label, valueStr) }
                    )
                }
            }
        }

        // Real interactive Programmer Keypad (digits valid for active base)
        val programmerKeys = remember {
            listOf(
                listOf("A", "B", "C", "D", "E", "F"),
                listOf("7", "8", "9", "AC", "⌫"),
                listOf("4", "5", "6", "±", "0"),
                listOf("1", "2", "3")
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            programmerKeys.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    row.forEach { key ->
                        val isAction = key in setOf("AC", "⌫", "±")
                        val digitVal = key.toIntOrNull(16)
                        val isEnabled = isAction || (digitVal != null && digitVal < viewModel.programmerActiveBase.radix)

                        Surface(
                            shape = CircleShape,
                            color = when {
                                key == "AC" -> MaterialTheme.colorScheme.tertiary
                                isAction -> MaterialTheme.colorScheme.secondary
                                isEnabled -> MaterialTheme.colorScheme.surfaceVariant
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(CircleShape)
                                .clickable(enabled = isEnabled) {
                                    if (viewModel.isHapticEnabled) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    viewModel.onProgrammerKeyClick(key)
                                }
                                .testTag("prog_key_$key")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = key,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = when {
                                        key == "AC" -> MaterialTheme.colorScheme.onTertiary
                                        isAction -> MaterialTheme.colorScheme.onSecondary
                                        isEnabled -> MaterialTheme.colorScheme.onSurface
                                        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        OutlinedTextField(
            value = viewModel.programmerInputDecimal,
            onValueChange = { viewModel.setProgrammerInputValue(it) },
            label = { Text("Decimal Input (Value 1)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("programmer_dec_input")
        )

        Text("Bitwise Operations", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        OutlinedTextField(
            value = viewModel.programmerSecondValueDecimal,
            onValueChange = { viewModel.programmerSecondValueDecimal = it },
            label = { Text("Second Decimal Value (Value 2)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("programmer_sec_dec_input")
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("AND", "OR", "XOR").forEach { op ->
                Button(
                    onClick = {
                        viewModel.programmerBitwiseOp = op
                        viewModel.calculateProgrammerBitwise()
                    },
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("bitwise_op_$op")
                ) {
                    Text(op, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("NOT" to "NOT (~)", "LSH" to "<< LSH", "RSH" to ">> RSH").forEach { (op, label) ->
                FilledTonalButton(
                    onClick = {
                        viewModel.programmerBitwiseOp = op
                        viewModel.calculateProgrammerBitwise()
                    },
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("bitwise_op_$op")
                ) {
                    Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

        Text("UTF-8 / ASCII Inspector", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = viewModel.asciiUtfInputText,
            onValueChange = { viewModel.asciiUtfInputText = it },
            label = { Text("Enter text characters") },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ascii_utf_input")
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
        ) {
            Text(
                text = viewModel.getAsciiUtfDetails(),
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Composable
private fun BaseViewRow(
    baseLabel: String,
    valStr: String,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onCopy: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else Color.Transparent)
            .clickable { onSelect() }
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = baseLabel,
            fontWeight = FontWeight.Black,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = valStr.ifEmpty { "0" },
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(onClick = onCopy, modifier = Modifier.size(26.dp)) {
                Icon(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = "Copy $baseLabel",
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
fun GraphingCalculatorView(viewModel: CalculatorViewModel) {
    var zoomLevel by remember { mutableStateOf(1.0) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var activeEditIndex by remember { mutableIntStateOf(0) }
    val textMeasurer = rememberTextMeasurer()

    val lineColors = listOf(
        MaterialTheme.colorScheme.primary,
        Color(0xFFEC4899),
        Color(0xFF10B981)
    )
    val presets = listOf("sin(x)", "cos(x)", "x^2", "2*x + 1", "x^3 - 3*x", "tan(x)")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Function Grapher", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text(
                    "Zoom: ${String.format("%.1f", zoomLevel)}x • Drag to pan",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            Row {
                IconButton(onClick = { zoomLevel = (zoomLevel * 1.4).coerceAtMost(20.0) }, modifier = Modifier.testTag("zoom_in")) {
                    Icon(Icons.Filled.ZoomIn, contentDescription = "Zoom In")
                }
                IconButton(onClick = { zoomLevel = (zoomLevel / 1.4).coerceAtLeast(0.15) }, modifier = Modifier.testTag("zoom_out")) {
                    Icon(Icons.Filled.ZoomOut, contentDescription = "Zoom Out")
                }
                IconButton(
                    onClick = {
                        zoomLevel = 1.0
                        panOffset = Offset.Zero
                    },
                    modifier = Modifier.testTag("zoom_reset")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Reset View")
                }
            }
        }

        val canvasBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.38f)
        val axisColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
        val labelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(canvasBg)
                .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            panOffset += dragAmount
                        }
                    }
                    .testTag("graph_canvas")
            ) {
                val midX = size.width / 2f + panOffset.x
                val midY = size.height / 2f + panOffset.y
                val pixelsPerUnit = (42f * zoomLevel).toFloat()

                val minUnitX = floor((-midX) / pixelsPerUnit).toInt()
                val maxUnitX = ceil((size.width - midX) / pixelsPerUnit).toInt()
                val minUnitY = floor((midY - size.height) / pixelsPerUnit).toInt()
                val maxUnitY = ceil(midY / pixelsPerUnit).toInt()

                val stepUnit = when {
                    pixelsPerUnit < 12f -> 5
                    pixelsPerUnit < 25f -> 2
                    else -> 1
                }

                // Vertical grid lines + X labels
                if (size.width > 40f && size.height > 40f) {
                    for (ux in minUnitX..maxUnitX) {
                        val sx = midX + ux * pixelsPerUnit
                        if (sx in 0f..size.width) {
                            drawLine(gridColor, Offset(sx, 0f), Offset(sx, size.height), strokeWidth = 0.75.dp.toPx())
                            if (ux != 0 && ux % stepUnit == 0) {
                                val labelY = midY.coerceIn(4f, (size.height - 24f).coerceAtLeast(4f)) + 4f
                                val measured = textMeasurer.measure(
                                    text = ux.toString(),
                                    style = TextStyle(fontSize = 10.sp, color = labelColor)
                                )
                                drawText(measured, topLeft = Offset(sx - measured.size.width / 2f, labelY))
                            }
                        }
                    }

                    // Horizontal grid lines + Y labels
                    for (uy in minUnitY..maxUnitY) {
                        val sy = midY - uy * pixelsPerUnit
                        if (sy in 0f..size.height) {
                            drawLine(gridColor, Offset(0f, sy), Offset(size.width, sy), strokeWidth = 0.75.dp.toPx())
                            if (uy != 0 && uy % stepUnit == 0) {
                                val labelX = midX.coerceIn(4f, (size.width - 28f).coerceAtLeast(4f)) + 6f
                                val measured = textMeasurer.measure(
                                    text = uy.toString(),
                                    style = TextStyle(fontSize = 10.sp, color = labelColor)
                                )
                                drawText(measured, topLeft = Offset(labelX, sy - measured.size.height / 2f))
                            }
                        }
                    }
                }

                // Axes
                if (midY in 0f..size.height) {
                    drawLine(axisColor, Offset(0f, midY), Offset(size.width, midY), strokeWidth = 1.5.dp.toPx())
                }
                if (midX in 0f..size.width) {
                    drawLine(axisColor, Offset(midX, 0f), Offset(midX, size.height), strokeWidth = 1.5.dp.toPx())
                }

                // Plot equations
                viewModel.graphingEquations.forEachIndexed { index, equation ->
                    if (equation.isBlank()) return@forEachIndexed
                    val path = Path()
                    var hasPrev = false
                    var prevScreenY = 0f
                    val color = lineColors[index % lineColors.size]

                    for (screenX in 0..size.width.toInt() step 2) {
                        val mathX = ((screenX - midX) / pixelsPerUnit).toDouble()
                        val mathY = try {
                            MathEvaluator.evaluate(equation, isRadMode = true, xValue = mathX)
                        } catch (_: Exception) {
                            Double.NaN
                        }

                        if (mathY.isNaN() || mathY.isInfinite()) {
                            hasPrev = false
                            continue
                        }

                        val screenY = midY - (mathY * pixelsPerUnit).toFloat()
                        if (screenY in -size.height..size.height * 2f) {
                            if (!hasPrev || abs(screenY - prevScreenY) > size.height * 0.6f) {
                                path.moveTo(screenX.toFloat(), screenY)
                            } else {
                                path.lineTo(screenX.toFloat(), screenY)
                            }
                            prevScreenY = screenY
                            hasPrev = true
                        } else {
                            hasPrev = false
                        }
                    }

                    drawPath(
                        path = path,
                        color = color,
                        style = Stroke(width = 2.6.dp.toPx())
                    )
                }
            }
        }

        // Equation selector chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            viewModel.graphingEquations.forEachIndexed { idx, eq ->
                val isSelected = activeEditIndex == idx
                val dotColor = lineColors[idx % lineColors.size]
                FilterChip(
                    selected = isSelected,
                    onClick = { activeEditIndex = idx },
                    label = {
                        Text(
                            text = "y${idx + 1}: ${eq.ifBlank { "empty" }}",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontSize = 12.sp
                        )
                    },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    },
                    shape = CircleShape,
                    modifier = Modifier.weight(1f).testTag("graph_select_eq_$idx")
                )
            }
        }

        OutlinedTextField(
            value = viewModel.graphingEquations.getOrElse(activeEditIndex) { "" },
            onValueChange = { newVal ->
                if (activeEditIndex in viewModel.graphingEquations.indices) {
                    viewModel.graphingEquations[activeEditIndex] = newVal
                }
            },
            label = { Text("Edit y${activeEditIndex + 1}(x) — e.g. 2*x + 1, sin(x), x^2") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("equation_input_$activeEditIndex")
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            presets.forEach { preset ->
                AssistChip(
                    onClick = {
                        if (activeEditIndex in viewModel.graphingEquations.indices) {
                            viewModel.graphingEquations[activeEditIndex] = preset
                        }
                    },
                    label = { Text(preset, fontSize = 12.sp) },
                    shape = CircleShape
                )
            }
        }
    }
}
