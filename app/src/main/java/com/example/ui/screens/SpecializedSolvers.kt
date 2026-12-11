package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.CalculatorViewModel

@Composable
fun FinancialCalculatorView(viewModel: CalculatorViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Loan EMI & Tax Calculator", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

        OutlinedTextField(
            value = viewModel.finanLoanAmount,
            onValueChange = {
                viewModel.finanLoanAmount = it
                viewModel.triggerFinancialCalc()
            },
            label = { Text("Loan Principal ($)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("loan_amount_input")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = viewModel.finanInterestRate,
                onValueChange = {
                    viewModel.finanInterestRate = it
                    viewModel.triggerFinancialCalc()
                },
                label = { Text("Annual Rate %") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
                value = viewModel.finanTermYears,
                onValueChange = {
                    viewModel.finanTermYears = it
                    viewModel.triggerFinancialCalc()
                },
                label = { Text("Duration (Years)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
        ) {
            Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("MONTHLY INSTALLMENT (EMI)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("$", fontSize = 18.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(3.dp))
                    AnimatedContent(
                        targetState = viewModel.finanEMIResult,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "emi_anim"
                    ) { emi ->
                        Text(emi, fontSize = 30.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                    }
                    Text(" /mo", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f), modifier = Modifier.padding(bottom = 4.dp))
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Total Interest", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        Text("$${viewModel.finanTotalInterest}", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Total Payment", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        Text("$${viewModel.finanTotalPayment}", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
        Text("Income Tax Estimator", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = viewModel.financeTaxIncome,
                onValueChange = {
                    viewModel.financeTaxIncome = it
                    viewModel.triggerFinancialCalc()
                },
                label = { Text("Annual Income ($)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1.3f)
                    .testTag("tax_income_input")
            )

            OutlinedTextField(
                value = viewModel.financeTaxSlab,
                onValueChange = {
                    viewModel.financeTaxSlab = it
                    viewModel.triggerFinancialCalc()
                },
                label = { Text("Tax %") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(0.7f)
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Estimated Tax Payable", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "$${viewModel.financeTaxResult}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun HealthCalculatorView(viewModel: CalculatorViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("BMI & Daily Calories (BMR)", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = viewModel.healthHeightCm,
                onValueChange = {
                    viewModel.healthHeightCm = it
                    viewModel.triggerHealthCalc()
                },
                label = { Text("Height (cm)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("health_height_input")
            )

            OutlinedTextField(
                value = viewModel.healthWeightKg,
                onValueChange = {
                    viewModel.healthWeightKg = it
                    viewModel.triggerHealthCalc()
                },
                label = { Text("Weight (kg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("health_weight_input")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = viewModel.healthAgeYears,
                onValueChange = {
                    viewModel.healthAgeYears = it
                    viewModel.triggerHealthCalc()
                },
                label = { Text("Age (yrs)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("health_age_input")
            )

            Row(
                modifier = Modifier.weight(1.4f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = viewModel.healthGenderMale,
                    onClick = {
                        viewModel.healthGenderMale = true
                        viewModel.triggerHealthCalc()
                    },
                    label = { Text("Male") },
                    leadingIcon = if (viewModel.healthGenderMale) {
                        { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                    } else null,
                    shape = CircleShape,
                    modifier = Modifier.weight(1f).height(48.dp)
                )
                FilterChip(
                    selected = !viewModel.healthGenderMale,
                    onClick = {
                        viewModel.healthGenderMale = false
                        viewModel.triggerHealthCalc()
                    },
                    label = { Text("Female") },
                    leadingIcon = if (!viewModel.healthGenderMale) {
                        { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                    } else null,
                    shape = CircleShape,
                    modifier = Modifier.weight(1f).height(48.dp)
                )
            }
        }

        val statusColor = when (viewModel.healthBmiStatus) {
            "Normal weight" -> Color(0xFF16A34A)
            "Underweight" -> Color(0xFF0284C7)
            "Overweight" -> Color(0xFFD97706)
            else -> MaterialTheme.colorScheme.error
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("YOUR BMI", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    AnimatedContent(
                        targetState = viewModel.healthBmiResult,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "bmi_anim"
                    ) { bmi ->
                        Text(bmi, fontSize = 32.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = statusColor
                ) {
                    Text(
                        text = viewModel.healthBmiStatus,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("BASAL METABOLIC RATE (BMR)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(viewModel.healthDailyCalorieResult, fontSize = 26.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                    Text(" kcal/day", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f), modifier = Modifier.padding(bottom = 3.dp))
                }
            }
        }
    }
}

@Composable
fun GeometryCalculatorView(viewModel: CalculatorViewModel) {
    val shapes2D = listOf("Circle", "Rectangle", "Triangle")
    val shapes3D = listOf("Sphere", "Cylinder", "Cone")
    val needsParamB = viewModel.geomShape2D != "Circle" || viewModel.geomShape3D != "Sphere"

    val paramALabel = when {
        !needsParamB -> "Radius (r)"
        viewModel.geomShape2D == "Circle" -> "Radius / Base (a)"
        else -> "Length / Base / Radius (a)"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("2D & 3D Geometry Solver", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

        Text("2D Shape (Area)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            shapes2D.forEach { shape ->
                val isSelected = viewModel.geomShape2D == shape
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        viewModel.geomShape2D = shape
                        viewModel.triggerGeometrySolver()
                    },
                    label = { Text(shape) },
                    leadingIcon = if (isSelected) {
                        { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                    } else null,
                    shape = CircleShape,
                    modifier = Modifier.testTag("geom_2d_$shape")
                )
            }
        }

        Text("3D Shape (Volume)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            shapes3D.forEach { shape ->
                val isSelected = viewModel.geomShape3D == shape
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        viewModel.geomShape3D = shape
                        viewModel.triggerGeometrySolver()
                    },
                    label = { Text(shape) },
                    leadingIcon = if (isSelected) {
                        { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                    } else null,
                    shape = CircleShape,
                    modifier = Modifier.testTag("geom_3d_$shape")
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = viewModel.geomParamA,
                onValueChange = {
                    viewModel.geomParamA = it
                    viewModel.triggerGeometrySolver()
                },
                label = { Text(paramALabel) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("geom_param_a")
            )

            AnimatedVisibility(
                visible = needsParamB,
                enter = expandVertically(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = viewModel.geomParamB,
                    onValueChange = {
                        viewModel.geomParamB = it
                        viewModel.triggerGeometrySolver()
                    },
                    label = { Text("Height / Width (b)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("geom_param_b")
                )
            }
        }

        val formula2D = when (viewModel.geomShape2D) {
            "Circle" -> "Area = π × a²"
            "Rectangle" -> "Area = a × b"
            else -> "Area = ½ × a × b"
        }
        val formula3D = when (viewModel.geomShape3D) {
            "Sphere" -> "Volume = (4/3) × π × a³"
            "Cylinder" -> "Volume = π × a² × b"
            else -> "Volume = (1/3) × π × a² × b"
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("${viewModel.geomShape2D.uppercase()} • $formula2D", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text("${viewModel.geomAreaResult} sq. units", fontSize = 22.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                Text("${viewModel.geomShape3D.uppercase()} • $formula3D", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text("${viewModel.geomVolumeResult} cubic units", fontSize = 22.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
fun AdvancedSolverView(viewModel: CalculatorViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Equations, Statistics, Vectors & Matrices", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

        // Quadratic Solver
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Quadratic Equation: ax² + bx + c = 0", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = viewModel.equationCoeffA, onValueChange = { viewModel.equationCoeffA = it; viewModel.triggerAdvancedCalculations() }, label = { Text("a") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = viewModel.equationCoeffB, onValueChange = { viewModel.equationCoeffB = it; viewModel.triggerAdvancedCalculations() }, label = { Text("b") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = viewModel.equationCoeffC, onValueChange = { viewModel.equationCoeffC = it; viewModel.triggerAdvancedCalculations() }, label = { Text("c") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
                Text(
                    text = "Roots: ${viewModel.equationSolvedKeys}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Statistics
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Statistics Summary", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                OutlinedTextField(
                    value = viewModel.statsInputText,
                    onValueChange = { viewModel.statsInputText = it; viewModel.triggerAdvancedCalculations() },
                    label = { Text("Comma-separated numbers") },
                    isError = viewModel.statsInputError,
                    supportingText = if (viewModel.statsInputError) {
                        { Text("Enter at least one valid number separated by commas") }
                    } else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("stats_numbers_input")
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    StatsResultChip("Mean", viewModel.statsMean)
                    StatsResultChip("Median", viewModel.statsMedian)
                    StatsResultChip("Mode", viewModel.statsMode)
                    StatsResultChip("Std Dev", viewModel.statsStdDev)
                }
            }
        }

        // Vector Dot Product
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("3D Vector Dot Product (A · B)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = viewModel.vectorAStr,
                        onValueChange = { viewModel.vectorAStr = it; viewModel.triggerVectorCalc() },
                        label = { Text("Vector A (x,y,z)") },
                        isError = viewModel.vectorInputError,
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = viewModel.vectorBStr,
                        onValueChange = { viewModel.vectorBStr = it; viewModel.triggerVectorCalc() },
                        label = { Text("Vector B (x,y,z)") },
                        isError = viewModel.vectorInputError,
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (viewModel.vectorInputError) {
                    Text(
                        text = "Enter 3 comma-separated numbers for both vectors (e.g. 3, 4, 0)",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    Text(
                        text = "Dot Product = ${viewModel.vectorDotProductResult}",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // 2x2 Matrix Determinant
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("2×2 Matrix Determinant", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = viewModel.matrixCell00, onValueChange = { viewModel.matrixCell00 = it; viewModel.triggerMatrixCalc() }, label = { Text("[0,0]") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = viewModel.matrixCell01, onValueChange = { viewModel.matrixCell01 = it; viewModel.triggerMatrixCalc() }, label = { Text("[0,1]") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = viewModel.matrixCell10, onValueChange = { viewModel.matrixCell10 = it; viewModel.triggerMatrixCalc() }, label = { Text("[1,0]") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = viewModel.matrixCell11, onValueChange = { viewModel.matrixCell11 = it; viewModel.triggerMatrixCalc() }, label = { Text("[1,1]") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
                Text("Determinant = ${viewModel.matrixDeterminantResult}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun StatsResultChip(tag: String, valStr: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(tag, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
        Text(valStr, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun WorldSystemsView(viewModel: CalculatorViewModel) {
    val formulas = listOf(
        "Force (Newton's 2nd)" to "F = m × a",
        "Ohm's Law Voltage" to "V = I × R",
        "Ideal Gas Pressure" to "P = n × R × T  (V = 1 L, R = 8.314)",
        "Kinetic Energy" to "KE = ½ × m × v²"
    )

    val activeFormulaDesc = formulas.firstOrNull { it.first == viewModel.worldSelectedFormulaName }?.second ?: ""

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Scientific Formula Labs", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            formulas.forEach { (name, _) ->
                val isSelected = viewModel.worldSelectedFormulaName == name
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        viewModel.worldSelectedFormulaName = name
                        viewModel.triggerWorldSystemsCalculations()
                    },
                    label = { Text(name, fontSize = 13.sp) },
                    leadingIcon = if (isSelected) {
                        { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                    } else null,
                    shape = CircleShape,
                    modifier = Modifier.testTag("preset_formula_$name")
                )
            }
        }

        Text(
            text = "Formula: $activeFormulaDesc",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val label1 = when (viewModel.worldSelectedFormulaName) {
                "Ohm's Law Voltage" -> "Current I (Amps)"
                "Ideal Gas Pressure" -> "Temperature T (K)"
                else -> "Mass m (kg)"
            }
            val label2 = when (viewModel.worldSelectedFormulaName) {
                "Ohm's Law Voltage" -> "Resistance R (Ω)"
                "Ideal Gas Pressure" -> "Moles (n)"
                "Kinetic Energy" -> "Velocity v (m/s)"
                else -> "Acceleration a (m/s²)"
            }

            OutlinedTextField(
                value = viewModel.worldParamInputVal1,
                onValueChange = { viewModel.worldParamInputVal1 = it; viewModel.triggerWorldSystemsCalculations() },
                label = { Text(label1) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
                value = viewModel.worldParamInputVal2,
                onValueChange = { viewModel.worldParamInputVal2 = it; viewModel.triggerWorldSystemsCalculations() },
                label = { Text(label2) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("SOLVED RESULT", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))
                AnimatedContent(
                    targetState = viewModel.worldSystemFormulaSolvedResult,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "world_formula_anim"
                ) { solved ->
                    Text(
                        text = solved,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
