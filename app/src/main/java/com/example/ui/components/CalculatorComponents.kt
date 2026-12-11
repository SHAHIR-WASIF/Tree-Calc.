package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.ColorUtils
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.HistoryItem
import com.example.ui.CalculatorViewModel
import com.example.ui.ActiveMode
import com.example.ui.theme.isColorLight
import java.util.Locale

data class NavigationItemSpec(
    val mode: ActiveMode,
    val title: String,
    val icon: ImageVector,
    val subCategory: String? = null
)

@Composable
fun getDynamicButtonShape(viewModel: CalculatorViewModel): Shape {
    val progress = viewModel.buttonShapeProgress
    return if (progress >= 48f) {
        CircleShape
    } else {
        RoundedCornerShape(progress.dp)
    }
}

@Composable
fun DrawerHeader(viewModel: CalculatorViewModel) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp, start = 20.dp, end = 20.dp, bottom = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondary
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Calculate,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = viewModel.customCalculatorTitle.ifBlank { "Tree Calc" },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.2.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Expressive Math Suite",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun ThemeToggleAction(viewModel: CalculatorViewModel) {
    val rotation by animateFloatAsState(
        targetValue = if (viewModel.isDarkTheme) 0f else 180f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "theme_icon_rotation"
    )
    IconButton(
        onClick = { viewModel.isDarkTheme = !viewModel.isDarkTheme },
        modifier = Modifier.testTag("mobile_theme_toggle")
    ) {
        Icon(
            imageVector = if (viewModel.isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
            contentDescription = "Toggle Theme",
            modifier = Modifier.rotate(rotation)
        )
    }
}

@Composable
fun CopyAction(viewModel: CalculatorViewModel, copyToClipboard: (String) -> Unit) {
    IconButton(
        onClick = { copyToClipboard(viewModel.getResultTextForClipboard()) },
        modifier = Modifier.testTag("action_copy_result")
    ) {
        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy result")
    }
}

@Composable
fun SidebarItem(
    item: NavigationItemSpec,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else Color.Transparent,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "sidebar_bg"
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clip(CircleShape)
            .background(bgColor)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = null,
            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = item.title,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun DisplayLayout(
    expression: String,
    result: String,
    livePreview: String = "",
    memoryValue: Double = 0.0,
    onMemoryBadgeClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val exprScroll = rememberScrollState()
    LaunchedEffect(expression) {
        exprScroll.animateScrollTo(exprScroll.maxValue)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.End
        ) {
            // Top badge row: Memory pill + Live Preview
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 28.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedVisibility(
                    visible = memoryValue != 0.0,
                    enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
                    exit = scaleOut() + fadeOut()
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onMemoryBadgeClick?.invoke() }
                            .testTag("memory_indicator_badge")
                    ) {
                        Text(
                            text = "M = ${if (memoryValue % 1.0 == 0.0) memoryValue.toLong() else memoryValue}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                if (memoryValue == 0.0) {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                AnimatedVisibility(
                    visible = livePreview.isNotEmpty(),
                    enter = fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) + slideInVertically { it / 2 },
                    exit = fadeOut()
                ) {
                    Text(
                        text = "= $livePreview",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("live_preview_display")
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End
            ) {
                // Expression row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(exprScroll),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = expression.ifEmpty { "0" },
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = if (expression.length > 18) 22.sp else 26.sp,
                            fontWeight = FontWeight.Normal,
                            letterSpacing = (-0.3).sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                        maxLines = 1,
                        modifier = Modifier.testTag("expression_display")
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Main Answer Display with M3 Expressive motion
                AnimatedContent(
                    targetState = result.ifEmpty { "0" },
                    transitionSpec = {
                        (fadeIn(spring(stiffness = Spring.StiffnessMedium)) +
                            slideInVertically(spring(dampingRatio = Spring.DampingRatioLowBouncy)) { it / 3 })
                            .togetherWith(fadeOut(spring(stiffness = Spring.StiffnessHigh)))
                    },
                    label = "result_animation"
                ) { targetResult ->
                    Text(
                        text = targetResult,
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontSize = if (targetResult.length > 10) 34.sp else 44.sp,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = if (targetResult == "Error" || targetResult == "Undefined") {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onBackground
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("result_display")
                    )
                }
            }
        }
    }
}

@Composable
fun KeysGrid(
    keys: List<List<String>>,
    modifier: Modifier = Modifier,
    buttonShapeProgress: Float = 50f,
    hapticEnabled: Boolean = true,
    maxButtonHeight: Dp = 64.dp,
    onKeyClick: (String) -> Unit
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        val rowCount = keys.size.coerceAtLeast(1)
        val colCount = keys.maxOfOrNull { it.size }?.coerceAtLeast(1) ?: 4
        val gap = if (colCount >= 5) 8.dp else 10.dp
        val totalGapW = gap * (colCount - 1)
        val totalGapH = gap * (rowCount - 1)

        val cellWidth = (maxWidth - totalGapW) / colCount
        val naturalHeight = (maxHeight - totalGapH) / rowCount
        // Keep Google Calculator circular/compact proportions instead of tall stretched buttons
        val rowHeight = minOf(naturalHeight, cellWidth * 0.92f, maxButtonHeight).coerceAtLeast(46.dp)

        Column(
            verticalArrangement = Arrangement.spacedBy(gap),
            modifier = Modifier.fillMaxWidth()
        ) {
            keys.forEach { row ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(gap),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(rowHeight)
                ) {
                    row.forEach { char ->
                        KeyButton(
                            char = char,
                            buttonShapeProgress = buttonShapeProgress,
                            hapticEnabled = hapticEnabled,
                            onClick = { onKeyClick(char) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KeyButton(
    char: String,
    buttonShapeProgress: Float = 50f,
    hapticEnabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val haptic = LocalHapticFeedback.current

    val isClear = char == "AC" || char == "C"
    val isEquals = char == "="
    val isBinaryOp = char in setOf("+", "-", "×", "÷", "^", "mod", "Mod")
    val isTopAction = char in setOf("()", "%", "(", ")")
    val isBackspace = char == "⌫"
    val isSpec = char in setOf(
        "MC", "MR", "M+", "M-", "sin", "cos", "tan", "asin", "acos", "atan",
        "log", "ln", "sqrt", "√", "π", "e", "xʸ", "x²", "eˣ", "10ˣ", "!", "n!"
    )

    val baseContainerColor = when {
        isEquals -> MaterialTheme.colorScheme.primary
        isClear -> MaterialTheme.colorScheme.tertiary
        isBinaryOp || isTopAction -> MaterialTheme.colorScheme.secondary
        isSpec -> MaterialTheme.colorScheme.surfaceVariant
        isBackspace -> MaterialTheme.colorScheme.surfaceVariant
        else -> MaterialTheme.colorScheme.surface
    }

    val contentColor = when {
        isEquals -> MaterialTheme.colorScheme.onPrimary
        isClear -> MaterialTheme.colorScheme.onTertiary
        isBinaryOp || isTopAction -> MaterialTheme.colorScheme.onSecondary
        isSpec || isBackspace -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.onSurface
    }

    // Material 3 Expressive press animation: tactile scale + shape morphing!
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.91f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "key_scale"
    )

    val restingCorner = if (buttonShapeProgress >= 48f) 42.dp else buttonShapeProgress.dp
    val pressedCorner = if (buttonShapeProgress < 14f) (buttonShapeProgress * 0.6f).dp else 14.dp
    val animatedCorner by animateDpAsState(
        targetValue = if (isPressed) pressedCorner else restingCorner,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "key_corner_morph"
    )
    val dynamicShape = RoundedCornerShape(animatedCorner)

    val animatedBg by animateColorAsState(
        targetValue = when {
            isPressed -> baseContainerColor.copy(alpha = 0.82f)
            isHovered -> baseContainerColor.copy(alpha = 0.90f)
            else -> baseContainerColor
        },
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "key_bg"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .clip(dynamicShape)
            .background(animatedBg)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current
            ) {
                if (hapticEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onClick()
            }
            .border(
                width = 1.dp,
                color = if (isEquals) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                } else {
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.26f)
                },
                shape = dynamicShape
            )
            .testTag("key_btn_$char"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = char,
            style = when {
                isEquals -> MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, fontSize = 26.sp)
                isBinaryOp -> MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 24.sp)
                char.length >= 3 -> MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp)
                isTopAction || isClear || isBackspace -> MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 19.sp)
                else -> MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Medium, fontSize = 23.sp)
            },
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
fun ExpressiveColorPickerCard(
    title: String,
    subtitle: String,
    selectedColorInt: Int,
    swatches: List<Pair<String, Color>>,
    testTagPrefix: String,
    onColorSelected: (Int) -> Unit
) {
    val currentColor = Color(selectedColorInt)
    val initialHsl = remember { FloatArray(3).also { ColorUtils.colorToHSL(selectedColorInt, it) } }
    var hue by remember { mutableFloatStateOf(initialHsl[0]) }
    var sat by remember { mutableFloatStateOf(initialHsl[1]) }
    var light by remember { mutableFloatStateOf(initialHsl[2]) }
    var lastEmittedColorInt by remember { mutableIntStateOf(selectedColorInt) }

    LaunchedEffect(selectedColorInt) {
        if (selectedColorInt != lastEmittedColorInt) {
            val hsl = FloatArray(3)
            ColorUtils.colorToHSL(selectedColorInt, hsl)
            hue = hsl[0]
            sat = hsl[1]
            light = hsl[2]
            lastEmittedColorInt = selectedColorInt
        }
    }

    fun emitHslColor(h: Float, s: Float, l: Float) {
        val colorInt = ColorUtils.HSLToColor(floatArrayOf(h.coerceIn(0f, 360f), s.coerceIn(0f, 1f), l.coerceIn(0.05f, 0.97f)))
        lastEmittedColorInt = colorInt
        onColorSelected(colorInt)
    }

    val hexLabel = remember(selectedColorInt) {
        String.format(Locale.US, "#%06X", 0xFFFFFF and selectedColorInt)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = hexLabel,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(currentColor)
                            .border(2.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f), CircleShape)
                            .testTag("${testTagPrefix}_preview")
                    )
                }
            }

            // Quick Swatches
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                swatches.forEach { (name, swatchColor) ->
                    val swatchArgb = swatchColor.toArgb()
                    val isSelected = selectedColorInt == swatchArgb
                    val scale by animateFloatAsState(
                        targetValue = if (isSelected) 1.08f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "swatch_scale"
                    )
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .scale(scale)
                            .clip(if (isSelected) RoundedCornerShape(14.dp) else CircleShape)
                            .background(swatchColor)
                            .clickable { onColorSelected(swatchArgb) }
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                shape = if (isSelected) RoundedCornerShape(14.dp) else CircleShape
                            )
                            .testTag("${testTagPrefix}_swatch_${name.lowercase().replace(" ", "_")}"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "$name selected",
                                tint = if (isColorLight(swatchColor)) Color(0xFF18181B) else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Hue Gradient Bar + Slider
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Hue", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                Box(contentAlignment = Alignment.Center) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(CircleShape)
                    ) {
                        val rainbow = listOf(
                            Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red
                        )
                        drawRoundRect(
                            brush = Brush.horizontalGradient(rainbow),
                            cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                        )
                    }
                    Slider(
                        value = hue,
                        onValueChange = {
                            hue = it
                            emitHslColor(hue, sat, light)
                        },
                        valueRange = 0f..360f,
                        colors = SliderDefaults.colors(
                            activeTrackColor = Color.Transparent,
                            inactiveTrackColor = Color.Transparent,
                            thumbColor = Color(ColorUtils.HSLToColor(floatArrayOf(hue, 0.9f, 0.5f)))
                        ),
                        modifier = Modifier.testTag("${testTagPrefix}_hue_slider")
                    )
                }
            }

            // Saturation & Lightness Sliders
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Saturation", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                    Slider(
                        value = sat,
                        onValueChange = {
                            sat = it
                            emitHslColor(hue, sat, light)
                        },
                        valueRange = 0f..1f,
                        modifier = Modifier.testTag("${testTagPrefix}_sat_slider")
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Brightness", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                    Slider(
                        value = light,
                        onValueChange = {
                            light = it
                            emitHslColor(hue, sat, light)
                        },
                        valueRange = 0.06f..0.96f,
                        modifier = Modifier.testTag("${testTagPrefix}_light_slider")
                    )
                }
            }
        }
    }
}

@Composable
fun HistorySidebarView(
    viewModel: CalculatorViewModel,
    copyToClipboard: (String) -> Unit,
    shareHistory: (String) -> Unit,
    onHistorySelected: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val historyList by viewModel.allHistory.collectAsStateWithLifecycle(initialValue = emptyList())
    val favoritesList by viewModel.favorites.collectAsStateWithLifecycle(initialValue = emptyList())

    var showOnlyFavorites by remember { mutableStateOf(false) }

    Column(modifier = modifier.padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (showOnlyFavorites) "Bookmarks" else "History Log",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Row {
                IconButton(onClick = { showOnlyFavorites = !showOnlyFavorites }, modifier = Modifier.testTag("toggle_fav_only")) {
                    Icon(
                        imageVector = if (showOnlyFavorites) Icons.Filled.Star else Icons.Outlined.Star,
                        tint = if (showOnlyFavorites) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        contentDescription = "Favorites Only"
                    )
                }
                IconButton(
                    onClick = {
                        val csv = historyList.joinToString("\n") { "${it.type}: ${it.expression} = ${it.result}" }
                        if (csv.isNotEmpty()) shareHistory(csv)
                    },
                    modifier = Modifier.testTag("export_history")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = "Export History")
                }
                IconButton(onClick = { viewModel.clearAllHistory() }, modifier = Modifier.testTag("clear_history_log")) {
                    Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear All History")
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        val activeList = if (showOnlyFavorites) favoritesList else historyList

        if (activeList.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (showOnlyFavorites) "No bookmarks yet.\nStar any calculation to save it here."
                    else "No calculations yet.\nYour solved results will appear here.",
                    textAlign = TextAlign.Center,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(activeList, key = { it.id }) { item ->
                    HistoryItemCard(
                        item = item,
                        onFavToggle = { viewModel.toggleFavorite(item) },
                        onDelete = { viewModel.deleteHistoryItem(item) },
                        onSelect = {
                            viewModel.applyHistoryItem(item)
                            onHistorySelected()
                        },
                        copyToClipboard = copyToClipboard
                    )
                }
            }
        }
    }
}

@Composable
fun HistoryItemCard(
    item: HistoryItem,
    onFavToggle: () -> Unit,
    onDelete: () -> Unit,
    onSelect: () -> Unit,
    copyToClipboard: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onSelect() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f), CircleShape)
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(item.type, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onFavToggle, modifier = Modifier.size(32.dp).testTag("fav_btn_${item.id}")) {
                        Icon(
                            imageVector = if (item.isFavorite) Icons.Filled.Star else Icons.Outlined.Star,
                            tint = if (item.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            contentDescription = "Favorite",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp).testTag("delete_btn_${item.id}")) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "Delete",
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.expression,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "= ${item.result}",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { copyToClipboard(item.result) }, modifier = Modifier.size(32.dp).testTag("copy_item_btn_${item.id}")) {
                    Icon(
                        Icons.Filled.ContentCopy,
                        contentDescription = "Copy result",
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}
