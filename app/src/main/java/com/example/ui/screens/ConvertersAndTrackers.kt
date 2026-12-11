package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.CalculatorViewModel
import com.example.ui.ConverterCatalog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnitConverterView(viewModel: CalculatorViewModel) {
    val context = LocalContext.current
    val currentUnits = ConverterCatalog.unitsMap[viewModel.converterCategory].orEmpty()
    var swapSpinCount by remember { mutableIntStateOf(0) }
    val swapRotation by animateFloatAsState(
        targetValue = swapSpinCount * 180f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "converter_swap_rotation"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Unit & Currency Converter",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ConverterCatalog.categories.forEach { cat ->
                val isSelected = viewModel.converterCategory == cat
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.selectConverterCategory(cat) },
                    label = { Text(cat, fontSize = 13.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                    shape = CircleShape
                )
            }
        }

        // From Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("From (${viewModel.unitFrom})", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                OutlinedTextField(
                    value = viewModel.converterInputValue,
                    onValueChange = {
                        viewModel.converterInputValue = it
                        viewModel.triggerUnitConversion()
                    },
                    label = { Text("Enter value") },
                    trailingIcon = {
                        TextButton(
                            onClick = { viewModel.toggleConverterSign() },
                            modifier = Modifier.testTag("converter_toggle_sign")
                        ) {
                            Text("±", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("converter_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    currentUnits.forEach { unit ->
                        val isSelected = viewModel.unitFrom == unit
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                viewModel.unitFrom = unit
                                viewModel.triggerUnitConversion()
                            },
                            label = { Text(unit, fontSize = 12.sp) },
                            leadingIcon = if (isSelected) {
                                { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                            } else null,
                            shape = CircleShape,
                            modifier = Modifier.testTag("unit_from_$unit")
                        )
                    }
                }
            }
        }

        // Expressive rotating Swap Button
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            FilledTonalIconButton(
                onClick = {
                    swapSpinCount++
                    viewModel.swapConverterUnits()
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("swap_units_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.SwapVert,
                    contentDescription = "Swap From and To Units",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.rotate(swapRotation)
                )
            }
        }

        // To Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("To (${viewModel.unitTo})", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    IconButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Converted Value", viewModel.converterOutputValue))
                            Toast.makeText(context, "Copied: ${viewModel.converterOutputValue} ${viewModel.unitTo}", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("copy_converter_result")
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy converted result", modifier = Modifier.size(18.dp))
                    }
                }

                Row(verticalAlignment = Alignment.Bottom) {
                    AnimatedContent(
                        targetState = viewModel.converterOutputValue,
                        transitionSpec = {
                            (fadeIn(spring(stiffness = Spring.StiffnessMedium)) +
                                slideInVertically(spring(dampingRatio = Spring.DampingRatioLowBouncy)) { it / 3 })
                                .togetherWith(fadeOut())
                        },
                        label = "converter_output_anim"
                    ) { outputVal ->
                        Text(
                            text = outputVal,
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("converter_output")
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = viewModel.unitTo,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    currentUnits.forEach { unit ->
                        val isSelected = viewModel.unitTo == unit
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                viewModel.unitTo = unit
                                viewModel.triggerUnitConversion()
                            },
                            label = { Text(unit, fontSize = 12.sp) },
                            leadingIcon = if (isSelected) {
                                { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                            } else null,
                            shape = CircleShape,
                            modifier = Modifier.testTag("unit_to_$unit")
                        )
                    }
                }
            }
        }

        if (viewModel.converterCategory == "Currency") {
            Text(
                text = "Note: Currency rates are built-in reference rates for offline use.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgeCalculatorView(viewModel: CalculatorViewModel) {
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val initialMillis = parseDateToUtcMillis(viewModel.birthDateString)
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        viewModel.birthDateString = formatUtcMillisToDate(millis)
                        viewModel.triggerAgeCalc()
                    }
                    showDatePicker = false
                }) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Age Calculator", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

        OutlinedTextField(
            value = viewModel.birthDateString,
            onValueChange = {
                viewModel.birthDateString = it
                viewModel.triggerAgeCalc()
            },
            label = { Text("Date of Birth (YYYY-MM-DD)") },
            isError = viewModel.ageInputError,
            supportingText = if (viewModel.ageInputError) {
                { Text("Enter a valid past date in YYYY-MM-DD format") }
            } else null,
            trailingIcon = {
                IconButton(onClick = { showDatePicker = true }, modifier = Modifier.testTag("age_pick_date_btn")) {
                    Icon(Icons.Filled.CalendarToday, contentDescription = "Pick Birth Date")
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("age_birth_input")
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("YOUR EXACT AGE", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AgeIndicatorBlock(viewModel.calculatedAgeYears, "Years")
                    AgeIndicatorBlock(viewModel.calculatedAgeMonths, "Months")
                    AgeIndicatorBlock(viewModel.calculatedAgeDays, "Days")
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Next Birthday", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(
                        text = if (viewModel.ageInputError) "--"
                        else if (viewModel.countdownNextBirthdayDays == 0) "Today!"
                        else "${viewModel.countdownNextBirthdayDays} days away",
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun AgeIndicatorBlock(value: Int, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        AnimatedContent(
            targetState = value,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "age_val_$label"
        ) { target ->
            Text(
                text = target.toString(),
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateCalculatorView(viewModel: CalculatorViewModel) {
    var pickingStart by remember { mutableStateOf(false) }
    var pickingEnd by remember { mutableStateOf(false) }
    var swapSpinCount by remember { mutableIntStateOf(0) }
    val swapRotation by animateFloatAsState(
        targetValue = swapSpinCount * 180f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "date_swap_rotation"
    )

    if (pickingStart || pickingEnd) {
        val currentStr = if (pickingStart) viewModel.dateTimeStartString else viewModel.dateTimeEndString
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = parseDateToUtcMillis(currentStr))
        DatePickerDialog(
            onDismissRequest = {
                pickingStart = false
                pickingEnd = false
            },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val formatted = formatUtcMillisToDate(millis)
                        if (pickingStart) viewModel.dateTimeStartString = formatted
                        else viewModel.dateTimeEndString = formatted
                        viewModel.triggerDateDifferenceCalc()
                    }
                    pickingStart = false
                    pickingEnd = false
                }) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    pickingStart = false
                    pickingEnd = false
                }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Date Difference", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            FilledTonalButton(
                onClick = {
                    swapSpinCount++
                    viewModel.swapDates()
                },
                shape = CircleShape,
                modifier = Modifier.testTag("swap_dates_btn")
            ) {
                Icon(
                    Icons.Filled.SwapHoriz,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp).rotate(swapRotation)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Swap", fontSize = 12.sp)
            }
        }

        OutlinedTextField(
            value = viewModel.dateTimeStartString,
            onValueChange = {
                viewModel.dateTimeStartString = it
                viewModel.triggerDateDifferenceCalc()
            },
            label = { Text("Start Date (YYYY-MM-DD)") },
            isError = viewModel.dateInputError,
            trailingIcon = {
                IconButton(onClick = { pickingStart = true }, modifier = Modifier.testTag("date_pick_start")) {
                    Icon(Icons.Filled.CalendarToday, contentDescription = "Pick Start Date")
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("date_calc_start")
        )

        OutlinedTextField(
            value = viewModel.dateTimeEndString,
            onValueChange = {
                viewModel.dateTimeEndString = it
                viewModel.triggerDateDifferenceCalc()
            },
            label = { Text("End Date (YYYY-MM-DD)") },
            isError = viewModel.dateInputError,
            trailingIcon = {
                IconButton(onClick = { pickingEnd = true }, modifier = Modifier.testTag("date_pick_end")) {
                    Icon(Icons.Filled.CalendarToday, contentDescription = "Pick End Date")
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("date_calc_end")
        )

        if (viewModel.dateInputError) {
            Text(
                text = "Please enter valid dates in YYYY-MM-DD format or use the calendar icon.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.error
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("DURATION DIFFERENCE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))
                AnimatedContent(
                    targetState = viewModel.dateTimeDaysResult,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "date_days_anim"
                ) { days ->
                    Text(
                        text = "$days Days",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                val weeks = viewModel.dateTimeDaysResult / 7
                val remDays = viewModel.dateTimeDaysResult % 7
                Text(
                    text = "$weeks weeks, $remDays days  •  ${viewModel.dateTimeDaysResult * 24} hours",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        }
    }
}

private fun parseDateToUtcMillis(dateStr: String): Long? {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
            timeZone = TimeZone.getTimeZone("UTC")
        }
        sdf.parse(dateStr.trim())?.time
    } catch (_: Exception) {
        null
    }
}

private fun formatUtcMillisToDate(millis: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return sdf.format(Date(millis))
}
