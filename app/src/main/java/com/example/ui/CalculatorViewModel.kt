package com.example.ui

import android.app.Application
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CalculatorDatabase
import com.example.data.HistoryItem
import com.example.data.HistoryRepository
import com.example.ui.theme.ExpressivePalettes
import com.example.ui.theme.isColorLight
import com.example.util.MathEvaluator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

enum class ActiveMode(val displayTitle: String) {
    Standard("Standard"),
    Scientific("Scientific"),
    Programmer("Programmer"),
    Graphing("Graphing"),
    Age("Age Tracker"),
    DatePicker("Date Calculation"),
    Converter("Unit Converter"),
    Financial("Financial"),
    Health("Health & BMI"),
    Geometry("Geometry"),
    Advanced("Advanced Solver"),
    WorldSystems("Science Formulas"),
    Settings("Settings")
}

enum class ProgrammerBase(val label: String, val radix: Int) {
    HEX("HEX", 16),
    DEC("DEC", 10),
    OCT("OCT", 8),
    BIN("BIN", 2)
}

object ConverterCatalog {
    val categories = listOf(
        "Currency", "Volume", "Length", "Weight and mass", "Temperature",
        "Energy", "Area", "Speed", "Time", "Power", "Data", "Pressure", "Angle"
    )

    val unitsMap = mapOf(
        "Currency" to listOf("USD", "EUR", "GBP", "JPY", "INR", "CAD", "AUD"),
        "Volume" to listOf("L", "mL", "gal", "cup", "fl oz"),
        "Length" to listOf("cm", "m", "km", "inch", "ft", "mi"),
        "Weight and mass" to listOf("g", "kg", "lb", "oz", "ton"),
        "Temperature" to listOf("C", "F", "K"),
        "Energy" to listOf("J", "kJ", "cal", "kcal", "kWh"),
        "Area" to listOf("m²", "km²", "ft²", "acre", "hectare"),
        "Speed" to listOf("m/s", "km/h", "mph", "knot"),
        "Time" to listOf("s", "min", "h", "day", "week", "year"),
        "Power" to listOf("W", "kW", "MW", "hp"),
        "Data" to listOf("B", "KB", "MB", "GB", "TB"),
        "Pressure" to listOf("Pa", "kPa", "bar", "atm", "psi"),
        "Angle" to listOf("deg", "rad", "grad")
    )

    val defaultUnits = mapOf(
        "Currency" to ("USD" to "EUR"),
        "Volume" to ("L" to "mL"),
        "Length" to ("cm" to "m"),
        "Weight and mass" to ("kg" to "g"),
        "Temperature" to ("C" to "F"),
        "Energy" to ("J" to "kJ"),
        "Area" to ("m²" to "km²"),
        "Speed" to ("m/s" to "km/h"),
        "Time" to ("s" to "min"),
        "Power" to ("W" to "kW"),
        "Data" to ("MB" to "GB"),
        "Pressure" to ("Pa" to "kPa"),
        "Angle" to ("deg" to "rad")
    )
}

class CalculatorViewModel(application: Application) : AndroidViewModel(application), TextToSpeech.OnInitListener {

    private val database = CalculatorDatabase.getDatabase(application)
    private val repository = HistoryRepository(database.historyDao())

    val allHistory: StateFlow<List<HistoryItem>> = repository.allHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favorites: StateFlow<List<HistoryItem>> = repository.favorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val prefs = application.getSharedPreferences("smart_calc_prefs", android.content.Context.MODE_PRIVATE)

    private val _activeMode = mutableStateOf(
        try {
            ActiveMode.valueOf(prefs.getString("activeMode", "Standard") ?: "Standard")
        } catch (_: Exception) {
            ActiveMode.Standard
        }
    )
    var activeMode: ActiveMode
        get() = _activeMode.value
        set(value) {
            _activeMode.value = value
            prefs.edit().putString("activeMode", value.name).apply()
        }

    // Two expressive Color Pickers: Theme Color (surface/background) & Accent Color (primary/highlights)
    private val _themeColorInt = mutableStateOf(
        prefs.getInt(
            "themeColorInt",
            if (prefs.getBoolean("isDarkTheme", true)) ExpressivePalettes.defaultDarkThemeColor
            else ExpressivePalettes.defaultLightThemeColor
        )
    )
    var themeColorInt: Int
        get() = _themeColorInt.value
        set(value) {
            _themeColorInt.value = value
            val light = isColorLight(Color(value))
            val editor = prefs.edit().putInt("themeColorInt", value).putBoolean("isDarkTheme", !light)
            if (light) {
                editor.putInt("lastLightThemeColor", value)
            } else {
                editor.putInt("lastDarkThemeColor", value)
            }
            editor.apply()
        }

    private val _accentColorInt = mutableStateOf(
        prefs.getInt("accentColorInt", ExpressivePalettes.defaultAccentColor)
    )
    var accentColorInt: Int
        get() = _accentColorInt.value
        set(value) {
            _accentColorInt.value = value
            prefs.edit().putInt("accentColorInt", value).apply()
        }

    var isDarkTheme: Boolean
        get() = !isColorLight(Color(_themeColorInt.value))
        set(dark) {
            val targetColor = if (dark) {
                prefs.getInt("lastDarkThemeColor", ExpressivePalettes.defaultDarkThemeColor)
            } else {
                prefs.getInt("lastLightThemeColor", ExpressivePalettes.defaultLightThemeColor)
            }
            themeColorInt = targetColor
        }

    // Standard & Scientific expression states
    var currentExpression by mutableStateOf("")
    var lastCalculatedResult by mutableStateOf("")
    var livePreviewResult by mutableStateOf("")
    var memoryValue by mutableStateOf(0.0)
    private var justEvaluated = false

    private val _isRadMode = mutableStateOf(prefs.getBoolean("isRadMode", true))
    var isRadMode: Boolean
        get() = _isRadMode.value
        set(value) {
            _isRadMode.value = value
            prefs.edit().putBoolean("isRadMode", value).apply()
            updateLivePreview()
        }

    var isScientificInverse by mutableStateOf(false)

    // Programmer Calculator states
    var programmerActiveBase by mutableStateOf(ProgrammerBase.DEC)
    var programmerInputDecimal by mutableStateOf("0")
    var programmerBitwiseOp by mutableStateOf("")
    var programmerSecondValueDecimal by mutableStateOf("0")
    var asciiUtfInputText by mutableStateOf("Hello")

    // Graphing Calculator states
    val graphingEquations = mutableStateListOf("sin(x)", "x^2", "cos(x)")

    // Age Calculator states
    var birthDateString by mutableStateOf("1998-05-15")
    var calculatedAgeYears by mutableStateOf(0)
    var calculatedAgeMonths by mutableStateOf(0)
    var calculatedAgeDays by mutableStateOf(0)
    var countdownNextBirthdayDays by mutableStateOf(0)
    var ageInputError by mutableStateOf(false)

    // Date & Time states
    var dateTimeStartString by mutableStateOf("2026-06-01")
    var dateTimeEndString by mutableStateOf("2026-06-15")
    var dateTimeDaysResult by mutableStateOf(14)
    var dateInputError by mutableStateOf(false)

    // Unit Converter states
    var converterCategory by mutableStateOf("Currency")
    var unitFrom by mutableStateOf("USD")
    var unitTo by mutableStateOf("EUR")
    var converterInputValue by mutableStateOf("100")
    var converterOutputValue by mutableStateOf("92")

    // Financial inputs/outputs
    var finanLoanAmount by mutableStateOf("100000")
    var finanInterestRate by mutableStateOf("8.5")
    var finanTermYears by mutableStateOf("5")
    var finanEMIResult by mutableStateOf("2051.65")
    var finanTotalPayment by mutableStateOf("123099.00")
    var finanTotalInterest by mutableStateOf("23099.00")
    var financeTaxIncome by mutableStateOf("50000")
    var financeTaxSlab by mutableStateOf("15")
    var financeTaxResult by mutableStateOf("7500.00")

    // Health inputs/outputs
    var healthHeightCm by mutableStateOf("175")
    var healthWeightKg by mutableStateOf("70")
    var healthAgeYears by mutableStateOf("28")
    var healthGenderMale by mutableStateOf(true)
    var healthBmiResult by mutableStateOf("22.86")
    var healthBmiStatus by mutableStateOf("Normal weight")
    var healthDailyCalorieResult by mutableStateOf("1709")

    // Geometry parameters
    var geomShape2D by mutableStateOf("Circle")
    var geomShape3D by mutableStateOf("Sphere")
    var geomParamA by mutableStateOf("10")
    var geomParamB by mutableStateOf("5")
    var geomAreaResult by mutableStateOf("314.16")
    var geomVolumeResult by mutableStateOf("4188.79")

    // Advanced inputs/outputs
    var equationCoeffA by mutableStateOf("1")
    var equationCoeffB by mutableStateOf("-5")
    var equationCoeffC by mutableStateOf("6")
    var equationSolvedKeys by mutableStateOf("x1 = 3.00, x2 = 2.00")
    var statsInputText by mutableStateOf("10, 20, 25, 30, 40, 25, 50")
    var statsMean by mutableStateOf("28.57")
    var statsMedian by mutableStateOf("25.00")
    var statsMode by mutableStateOf("25.00")
    var statsStdDev by mutableStateOf("12.15")
    var statsInputError by mutableStateOf(false)

    // Vector parameters
    var vectorAStr by mutableStateOf("3, 4, 0")
    var vectorBStr by mutableStateOf("1, 2, 0")
    var vectorDotProductResult by mutableStateOf("11.00")
    var vectorInputError by mutableStateOf(false)

    // Matrix inputs
    var matrixCell00 by mutableStateOf("2")
    var matrixCell01 by mutableStateOf("1")
    var matrixCell10 by mutableStateOf("1")
    var matrixCell11 by mutableStateOf("3")
    var matrixDeterminantResult by mutableStateOf("5.00")

    // Science Formulas presets
    var worldSelectedFormulaName by mutableStateOf("Force (Newton's 2nd)")
    var worldParamInputVal1 by mutableStateOf("15.0")
    var worldParamInputVal2 by mutableStateOf("9.8")
    var worldSystemFormulaSolvedResult by mutableStateOf("147.00 N")

    // Customizable Settings states
    private val _isSpeechEnabled = mutableStateOf(prefs.getBoolean("isSpeechEnabled", false))
    var isSpeechEnabled: Boolean
        get() = _isSpeechEnabled.value
        set(value) {
            _isSpeechEnabled.value = value
            prefs.edit().putBoolean("isSpeechEnabled", value).apply()
        }

    private val _isHapticEnabled = mutableStateOf(prefs.getBoolean("isHapticEnabled", true))
    var isHapticEnabled: Boolean
        get() = _isHapticEnabled.value
        set(value) {
            _isHapticEnabled.value = value
            prefs.edit().putBoolean("isHapticEnabled", value).apply()
        }

    private val _buttonShapeProgress = mutableStateOf(prefs.getFloat("buttonShapeProgress", 50f))
    var buttonShapeProgress: Float
        get() = _buttonShapeProgress.value
        set(value) {
            _buttonShapeProgress.value = value
            prefs.edit().putFloat("buttonShapeProgress", value).apply()
        }

    private val _decimalPrecision = mutableStateOf(prefs.getInt("decimalPrecision", 6))
    var decimalPrecision: Int
        get() = _decimalPrecision.value
        set(value) {
            _decimalPrecision.value = value
            prefs.edit().putInt("decimalPrecision", value).apply()
            triggerUnitConversion()
        }

    private val _isAutoSaveHistory = mutableStateOf(prefs.getBoolean("isAutoSaveHistory", true))
    var isAutoSaveHistory: Boolean
        get() = _isAutoSaveHistory.value
        set(value) {
            _isAutoSaveHistory.value = value
            prefs.edit().putBoolean("isAutoSaveHistory", value).apply()
        }

    private val _customCalculatorTitle = mutableStateOf(loadInitialCalculatorTitle())
    var customCalculatorTitle: String
        get() = _customCalculatorTitle.value
        set(value) {
            _customCalculatorTitle.value = value
            prefs.edit().putString("customCalculatorTitle", value).apply()
        }

    private fun loadInitialCalculatorTitle(): String {
        val saved = prefs.getString("customCalculatorTitle", null)
        val migrated = prefs.getBoolean("migrated_to_tree_calc", false)
        if (!migrated) {
            prefs.edit().putBoolean("migrated_to_tree_calc", true).apply()
            if (saved == null || saved == "Wasif calculator") {
                prefs.edit().putString("customCalculatorTitle", "Tree Calc").apply()
                return "Tree Calc"
            }
        }
        return saved ?: "Tree Calc"
    }

    private var textToSpeech: TextToSpeech? = null
    var isTtsAvailable by mutableStateOf(false)

    init {
        textToSpeech = TextToSpeech(application, this)
        triggerAgeCalc()
        triggerDateDifferenceCalc()
        triggerUnitConversion()
        triggerFinancialCalc()
        triggerHealthCalc()
        triggerGeometrySolver()
        triggerAdvancedCalculations()
        triggerVectorCalc()
        triggerMatrixCalc()
        triggerWorldSystemsCalculations()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            textToSpeech?.language = Locale.US
            isTtsAvailable = true
        }
    }

    fun speakResult(text: String) {
        if (isTtsAvailable && isSpeechEnabled) {
            textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "ResultID")
        }
    }

    fun resetSettingsToDefaults() {
        customCalculatorTitle = "Tree Calc"
        prefs.edit()
            .remove("lastDarkThemeColor")
            .remove("lastLightThemeColor")
            .apply()
        themeColorInt = ExpressivePalettes.defaultDarkThemeColor
        accentColorInt = ExpressivePalettes.defaultAccentColor
        buttonShapeProgress = 50f
        decimalPrecision = 6
        isAutoSaveHistory = true
        isSpeechEnabled = false
        isHapticEnabled = true
    }

    // Standard & Scientific interaction controller (Google Calculator style)
    fun onButtonClick(label: String) {
        val normalized = when (label) {
            "AC" -> "C"
            "√" -> "sqrt"
            "xʸ" -> "^"
            "x²" -> "^2"
            "eˣ" -> "e^"
            "10ˣ" -> "10^"
            "n!" -> "!"
            "Mod" -> "mod"
            else -> label
        }

        val binaryOperators = setOf("+", "-", "×", "÷", "^", "mod")
        val postfixOperators = setOf("!", "%")
        val isOperator = normalized in binaryOperators || normalized in postfixOperators
        val functions = setOf("sin", "cos", "tan", "asin", "acos", "atan", "log", "ln", "sqrt")

        when (normalized) {
            "C" -> {
                currentExpression = ""
                lastCalculatedResult = ""
                livePreviewResult = ""
                justEvaluated = false
            }
            "⌫" -> {
                if (justEvaluated) {
                    currentExpression = ""
                    lastCalculatedResult = ""
                    livePreviewResult = ""
                    justEvaluated = false
                } else if (currentExpression.isNotEmpty()) {
                    val tokens = listOf(
                        "asin(", "acos(", "atan(", "sqrt(",
                        "sin(", "cos(", "tan(", "log(", "ln(",
                        "mod"
                    )
                    val matched = tokens.firstOrNull { currentExpression.endsWith(it) }
                    currentExpression = if (matched != null) {
                        currentExpression.dropLast(matched.length)
                    } else {
                        currentExpression.dropLast(1)
                    }
                    updateLivePreview()
                }
            }
            "=" -> {
                evaluateCore()
            }
            "()" -> {
                insertSmartParenthesis()
                updateLivePreview()
            }
            "MC" -> memoryValue = 0.0
            "MR" -> {
                val formattedMem = formatDouble(memoryValue)
                if (justEvaluated) {
                    currentExpression = formattedMem
                    justEvaluated = false
                } else {
                    currentExpression += formattedMem
                }
                updateLivePreview()
            }
            "M+" -> {
                val valToAdd = getActiveNumericValue()
                if (valToAdd != null) memoryValue += valToAdd
            }
            "M-" -> {
                val valToSub = getActiveNumericValue()
                if (valToSub != null) memoryValue -= valToSub
            }
            "%" -> {
                if (justEvaluated) {
                    if (lastCalculatedResult != "Error" && lastCalculatedResult != "Undefined" && currentExpression.isNotEmpty()) {
                        currentExpression += "%"
                    }
                    justEvaluated = false
                } else if (currentExpression.isNotEmpty()) {
                    val last = currentExpression.last()
                    if (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '!') {
                        currentExpression += "%"
                    }
                }
                updateLivePreview()
            }
            "mod" -> {
                if (justEvaluated) {
                    if (lastCalculatedResult == "Error" || lastCalculatedResult == "Undefined") {
                        currentExpression = ""
                    }
                    justEvaluated = false
                }
                if (currentExpression.isNotEmpty()) {
                    val last = currentExpression.last()
                    if (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '!' || last == '%') {
                        currentExpression += "mod"
                    }
                }
                updateLivePreview()
            }
            "^2", "e^", "10^" -> {
                if (justEvaluated) {
                    currentExpression = if (normalized == "^2" &&
                        lastCalculatedResult != "Error" &&
                        lastCalculatedResult != "Undefined"
                    ) {
                        "$currentExpression^2"
                    } else {
                        if (normalized == "^2") "0^2" else normalized
                    }
                    justEvaluated = false
                } else {
                    if (normalized == "^2" && currentExpression.isEmpty()) {
                        currentExpression = "0^2"
                    } else {
                        currentExpression += normalized
                    }
                }
                updateLivePreview()
            }
            in functions -> {
                if (justEvaluated) {
                    currentExpression = "$normalized("
                    lastCalculatedResult = ""
                    justEvaluated = false
                } else {
                    currentExpression += "$normalized("
                }
                updateLivePreview()
            }
            "." -> {
                if (justEvaluated) {
                    currentExpression = "0."
                    lastCalculatedResult = ""
                    justEvaluated = false
                } else {
                    val lastToken = currentExpression.takeLastWhile { it.isDigit() || it == '.' }
                    if (!lastToken.contains('.')) {
                        currentExpression += if (lastToken.isEmpty()) "0." else "."
                    }
                }
                updateLivePreview()
            }
            in binaryOperators -> {
                if (justEvaluated) {
                    if (lastCalculatedResult == "Error" || lastCalculatedResult == "Undefined") {
                        currentExpression = ""
                    }
                    justEvaluated = false
                }
                if (currentExpression.isEmpty()) {
                    if (normalized == "-") {
                        currentExpression = "-"
                    }
                } else {
                    val lastChar = currentExpression.last()
                    when {
                        lastChar in setOf('+', '-', '×', '÷', '^') -> {
                            // Allow negative sign after ×, ÷, ^, but replace otherwise
                            if (normalized == "-" && lastChar in setOf('×', '÷', '^')) {
                                currentExpression += "-"
                            } else {
                                currentExpression = currentExpression.dropLast(1) + normalized
                            }
                        }
                        currentExpression.endsWith("mod") -> {
                            if (normalized == "-") {
                                currentExpression += "-"
                            } else {
                                currentExpression = currentExpression.dropLast(3) + normalized
                            }
                        }
                        lastChar == '(' -> {
                            if (normalized == "-") currentExpression += "-"
                        }
                        else -> {
                            currentExpression += normalized
                        }
                    }
                }
                updateLivePreview()
            }
            else -> {
                if (justEvaluated) {
                    if (isOperator) {
                        if (lastCalculatedResult == "Error" || lastCalculatedResult == "Undefined") {
                            currentExpression = ""
                        }
                        currentExpression += normalized
                    } else {
                        currentExpression = normalized
                        lastCalculatedResult = ""
                    }
                    justEvaluated = false
                } else {
                    currentExpression += normalized
                }
                updateLivePreview()
            }
        }
    }

    private fun insertSmartParenthesis() {
        if (justEvaluated) {
            currentExpression = "("
            lastCalculatedResult = ""
            justEvaluated = false
            return
        }
        val openCount = currentExpression.count { it == '(' }
        val closeCount = currentExpression.count { it == ')' }
        val lastChar = currentExpression.lastOrNull()
        val insertOpen = currentExpression.isEmpty() ||
            lastChar in setOf('+', '-', '×', '÷', '^', '(') ||
            currentExpression.endsWith("mod") ||
            openCount <= closeCount
        currentExpression += if (insertOpen) "(" else ")"
    }

    private fun getActiveNumericValue(): Double? {
        if (currentExpression.isNotEmpty()) {
            try {
                val evaluated = MathEvaluator.evaluate(currentExpression, isRadMode)
                if (!evaluated.isNaN() && !evaluated.isInfinite()) return evaluated
            } catch (_: Exception) {
            }
        }
        return lastCalculatedResult.toDoubleOrNull()
    }

    private fun updateLivePreview() {
        if (currentExpression.isEmpty()) {
            livePreviewResult = ""
            return
        }
        try {
            val evaluated = MathEvaluator.evaluate(currentExpression, isRadMode)
            if (evaluated.isNaN() || evaluated.isInfinite()) {
                livePreviewResult = ""
                return
            }
            val formatted = formatDouble(evaluated)
            livePreviewResult = if (formatted != currentExpression) formatted else ""
        } catch (_: Exception) {
            livePreviewResult = ""
        }
    }

    private fun evaluateCore() {
        if (currentExpression.isEmpty()) return
        try {
            // Auto-close unmatched open parentheses for smooth UX
            val openCount = currentExpression.count { it == '(' }
            val closeCount = currentExpression.count { it == ')' }
            val balancedExpr = if (openCount > closeCount) {
                currentExpression + ")".repeat(openCount - closeCount)
            } else {
                currentExpression
            }

            val result = MathEvaluator.evaluate(balancedExpr, isRadMode)
            if (result.isNaN() || result.isInfinite()) {
                lastCalculatedResult = "Undefined"
                livePreviewResult = ""
                justEvaluated = true
                speakResult("Undefined")
                return
            }

            val formatResult = formatDouble(result)
            lastCalculatedResult = formatResult
            livePreviewResult = ""
            justEvaluated = true
            speakResult(formatResult)

            val expressionSaved = balancedExpr
            val resultSaved = lastCalculatedResult
            val modeSaved = activeMode.displayTitle

            currentExpression = formatResult

            if (isAutoSaveHistory && expressionSaved != resultSaved) {
                viewModelScope.launch {
                    repository.insert(
                        HistoryItem(
                            type = modeSaved,
                            expression = expressionSaved,
                            result = resultSaved
                        )
                    )
                }
            }
        } catch (_: Exception) {
            lastCalculatedResult = "Error"
            livePreviewResult = ""
            justEvaluated = true
            speakResult("Calculation error")
        }
    }

    fun formatDouble(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "Undefined"
        if (abs(value) < 1e-12) return "0"
        return try {
            val bd = BigDecimal.valueOf(value)
                .setScale(decimalPrecision, RoundingMode.HALF_UP)
                .stripTrailingZeros()
            if (abs(value) >= 1e12 || (abs(value) > 0 && abs(value) < 1e-7)) {
                String.format(Locale.US, "%.${decimalPrecision.coerceAtMost(6)}E", value)
            } else {
                bd.toPlainString()
            }
        } catch (_: Exception) {
            value.toString()
        }
    }

    fun loadExpressionFromHistory(expression: String) {
        currentExpression = expression
        lastCalculatedResult = ""
        justEvaluated = false
        updateLivePreview()
    }

    fun applyHistoryItem(item: HistoryItem) {
        loadExpressionFromHistory(item.expression)
        if (activeMode != ActiveMode.Standard && activeMode != ActiveMode.Scientific) {
            activeMode = if (item.type == ActiveMode.Scientific.displayTitle) {
                ActiveMode.Scientific
            } else {
                ActiveMode.Standard
            }
        }
    }

    fun toggleFavorite(item: HistoryItem) {
        viewModelScope.launch {
            repository.setFavorite(item.id, !item.isFavorite)
        }
    }

    fun deleteHistoryItem(item: HistoryItem) {
        viewModelScope.launch {
            repository.delete(item)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }

    fun getResultTextForClipboard(): String {
        return lastCalculatedResult.ifEmpty { livePreviewResult.ifEmpty { currentExpression } }
    }

    // Programmer interactions
    fun setProgrammerInputValue(value: String) {
        val sanitized = buildString {
            value.forEachIndexed { idx, c ->
                if (c.isDigit() || (c == '-' && idx == 0)) append(c)
            }
        }
        programmerInputDecimal = sanitized
    }

    fun getProgrammerValueInBase(base: ProgrammerBase): String {
        val num = programmerInputDecimal.toLongOrNull() ?: 0L
        return if (num < 0) "-${(-num).toString(base.radix).uppercase()}" else num.toString(base.radix).uppercase()
    }

    fun getProgrammerHex(): String = getProgrammerValueInBase(ProgrammerBase.HEX)
    fun getProgrammerOct(): String = getProgrammerValueInBase(ProgrammerBase.OCT)
    fun getProgrammerBin(): String = getProgrammerValueInBase(ProgrammerBase.BIN)

    fun onProgrammerKeyClick(key: String) {
        when (key) {
            "AC" -> programmerInputDecimal = "0"
            "±" -> {
                val num = programmerInputDecimal.toLongOrNull() ?: 0L
                programmerInputDecimal = (-num).toString()
            }
            "⌫" -> {
                val currentBaseStr = getProgrammerValueInBase(programmerActiveBase)
                val trimmed = currentBaseStr.dropLast(1)
                if (trimmed.isEmpty() || trimmed == "-") {
                    programmerInputDecimal = "0"
                } else {
                    val parsed = trimmed.toLongOrNull(programmerActiveBase.radix)
                    if (parsed != null) programmerInputDecimal = parsed.toString()
                }
            }
            else -> {
                val digit = key.uppercase()
                val digitVal = digit.toIntOrNull(programmerActiveBase.radix) ?: return
                if (digitVal >= programmerActiveBase.radix) return
                val currentBaseStr = getProgrammerValueInBase(programmerActiveBase)
                val nextBaseStr = if (currentBaseStr == "0") digit else "$currentBaseStr$digit"
                val parsed = nextBaseStr.toLongOrNull(programmerActiveBase.radix)
                if (parsed != null) {
                    programmerInputDecimal = parsed.toString()
                }
            }
        }
    }

    fun calculateProgrammerBitwise() {
        val val1 = programmerInputDecimal.toLongOrNull() ?: 0L
        val val2 = programmerSecondValueDecimal.toLongOrNull() ?: 0L
        val resultVal = when (programmerBitwiseOp) {
            "AND" -> val1 and val2
            "OR" -> val1 or val2
            "XOR" -> val1 xor val2
            "NOT" -> val1.inv()
            "LSH" -> val1 shl (val2.toInt().coerceIn(0, 63))
            "RSH" -> val1 shr (val2.toInt().coerceIn(0, 63))
            else -> val1
        }
        programmerInputDecimal = resultVal.toString()
        programmerBitwiseOp = ""
    }

    fun getAsciiUtfDetails(): String {
        if (asciiUtfInputText.isEmpty()) return "Type text above to inspect ASCII & UTF-8 bytes."
        val bytes = asciiUtfInputText.toByteArray(Charsets.UTF_8)
        val asciiDetails = asciiUtfInputText.take(24).map { "'$it' -> ${it.code}" }.joinToString("  |  ")
        val hexDetails = "UTF-8 Hex: " + bytes.take(24).joinToString(" ") { String.format(Locale.US, "%02X", it) }
        return "$asciiDetails\n$hexDetails"
    }

    // Age calculation with future date validation
    fun triggerAgeCalc() {
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
            val bDate = sdf.parse(birthDateString.trim())
            if (bDate == null) {
                ageInputError = true
                return
            }
            val birthCalendar = Calendar.getInstance().apply {
                time = bDate
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val todayCalendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            if (birthCalendar.after(todayCalendar)) {
                ageInputError = true
                calculatedAgeYears = 0
                calculatedAgeMonths = 0
                calculatedAgeDays = 0
                countdownNextBirthdayDays = 0
                return
            }

            ageInputError = false

            var years = todayCalendar.get(Calendar.YEAR) - birthCalendar.get(Calendar.YEAR)
            var months = todayCalendar.get(Calendar.MONTH) - birthCalendar.get(Calendar.MONTH)
            var days = todayCalendar.get(Calendar.DAY_OF_MONTH) - birthCalendar.get(Calendar.DAY_OF_MONTH)

            if (days < 0) {
                months--
                val prevMonthCal = (todayCalendar.clone() as Calendar).apply {
                    add(Calendar.MONTH, -1)
                }
                days += prevMonthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
            }
            if (months < 0) {
                years--
                months += 12
            }

            calculatedAgeYears = max(0, years)
            calculatedAgeMonths = max(0, months)
            calculatedAgeDays = max(0, days)

            val nextBirthday = Calendar.getInstance().apply {
                time = bDate
                set(Calendar.YEAR, todayCalendar.get(Calendar.YEAR))
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (nextBirthday.before(todayCalendar)) {
                nextBirthday.add(Calendar.YEAR, 1)
            }
            val diffMs = nextBirthday.timeInMillis - todayCalendar.timeInMillis
            countdownNextBirthdayDays = ceil(diffMs.toDouble() / (1000 * 60 * 60 * 24)).toInt()
        } catch (_: Exception) {
            ageInputError = true
            calculatedAgeYears = 0
            calculatedAgeMonths = 0
            calculatedAgeDays = 0
            countdownNextBirthdayDays = 0
        }
    }

    // Date Picker computations normalized to UTC midnight to avoid DST off-by-one issues
    fun triggerDateDifferenceCalc() {
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                isLenient = false
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val d1 = sdf.parse(dateTimeStartString.trim())
            val d2 = sdf.parse(dateTimeEndString.trim())
            if (d1 == null || d2 == null) {
                dateInputError = true
                return
            }
            dateInputError = false
            val diff = abs(d2.time - d1.time)
            dateTimeDaysResult = (diff / (1000 * 60 * 60 * 24)).toInt()
        } catch (_: Exception) {
            dateInputError = true
            dateTimeDaysResult = 0
        }
    }

    fun swapDates() {
        val temp = dateTimeStartString
        dateTimeStartString = dateTimeEndString
        dateTimeEndString = temp
        triggerDateDifferenceCalc()
    }

    // Unit Converter management
    fun selectConverterCategory(category: String) {
        converterCategory = category
        val defaults = ConverterCatalog.defaultUnits[category]
        val units = ConverterCatalog.unitsMap[category].orEmpty()
        unitFrom = defaults?.first ?: units.firstOrNull().orEmpty()
        unitTo = defaults?.second ?: units.getOrNull(1) ?: units.firstOrNull().orEmpty()
        triggerUnitConversion()
    }

    fun swapConverterUnits() {
        val temp = unitFrom
        unitFrom = unitTo
        unitTo = temp
        triggerUnitConversion()
    }

    fun toggleConverterSign() {
        val trimmed = converterInputValue.trim()
        converterInputValue = when {
            trimmed.isEmpty() || trimmed == "0" -> "-"
            trimmed.startsWith("-") -> trimmed.drop(1).ifEmpty { "0" }
            else -> "-$trimmed"
        }
        triggerUnitConversion()
    }

    fun triggerUnitConversion() {
        val input = converterInputValue.toDoubleOrNull() ?: 0.0
        val result = when (converterCategory) {
            "Temperature" -> {
                val tempInC = when (unitFrom) {
                    "C" -> input
                    "F" -> (input - 32.0) * 5.0 / 9.0
                    "K" -> input - 273.15
                    else -> input
                }
                when (unitTo) {
                    "C" -> tempInC
                    "F" -> (tempInC * 9.0 / 5.0) + 32.0
                    "K" -> tempInC + 273.15
                    else -> tempInC
                }
            }
            "Currency" -> {
                val currencyRates = mapOf(
                    "USD" to 1.0,
                    "EUR" to 0.92,
                    "GBP" to 0.78,
                    "JPY" to 155.40,
                    "INR" to 83.50,
                    "CAD" to 1.37,
                    "AUD" to 1.52
                )
                val rateFrom = currencyRates[unitFrom] ?: 1.0
                val rateTo = currencyRates[unitTo] ?: 1.0
                (input / rateFrom) * rateTo
            }
            else -> {
                val factorsMap = mapOf(
                    "Volume" to mapOf(
                        "L" to 1.0,
                        "mL" to 0.001,
                        "gal" to 3.78541,
                        "cup" to 0.236588,
                        "fl oz" to 0.0295735
                    ),
                    "Length" to mapOf(
                        "m" to 1.0,
                        "cm" to 0.01,
                        "km" to 1000.0,
                        "inch" to 0.0254,
                        "ft" to 0.3048,
                        "mi" to 1609.344
                    ),
                    "Weight and mass" to mapOf(
                        "kg" to 1.0,
                        "g" to 0.001,
                        "lb" to 0.45359237,
                        "oz" to 0.028349523,
                        "ton" to 1000.0
                    ),
                    "Energy" to mapOf(
                        "J" to 1.0,
                        "kJ" to 1000.0,
                        "cal" to 4.184,
                        "kcal" to 4184.0,
                        "kWh" to 3600000.0
                    ),
                    "Area" to mapOf(
                        "m²" to 1.0,
                        "km²" to 1000000.0,
                        "ft²" to 0.092903,
                        "acre" to 4046.8564,
                        "hectare" to 10000.0
                    ),
                    "Speed" to mapOf(
                        "m/s" to 1.0,
                        "km/h" to 1.0 / 3.6,
                        "mph" to 0.44704,
                        "knot" to 0.514444
                    ),
                    "Time" to mapOf(
                        "s" to 1.0,
                        "min" to 60.0,
                        "h" to 3600.0,
                        "day" to 86400.0,
                        "week" to 604800.0,
                        "year" to 31536000.0
                    ),
                    "Power" to mapOf(
                        "W" to 1.0,
                        "kW" to 1000.0,
                        "MW" to 1000000.0,
                        "hp" to 745.7
                    ),
                    "Data" to mapOf(
                        "B" to 1.0,
                        "KB" to 1024.0,
                        "MB" to 1024.0 * 1024.0,
                        "GB" to 1024.0 * 1024.0 * 1024.0,
                        "TB" to 1024.0 * 1024.0 * 1024.0 * 1024.0
                    ),
                    "Pressure" to mapOf(
                        "Pa" to 1.0,
                        "kPa" to 1000.0,
                        "bar" to 100000.0,
                        "atm" to 101325.0,
                        "psi" to 6894.757
                    ),
                    "Angle" to mapOf(
                        "deg" to 1.0,
                        "rad" to 180.0 / Math.PI,
                        "grad" to 0.9
                    )
                )

                val categoryFactors = factorsMap[converterCategory]
                if (categoryFactors != null) {
                    val factorFrom = categoryFactors[unitFrom] ?: 1.0
                    val factorTo = categoryFactors[unitTo] ?: 1.0
                    (input * factorFrom) / factorTo
                } else {
                    input
                }
            }
        }
        converterOutputValue = formatDouble(result)
    }

    // Financial formulas trigger
    fun triggerFinancialCalc() {
        val principal = finanLoanAmount.toDoubleOrNull() ?: 0.0
        val rateAnnual = finanInterestRate.toDoubleOrNull() ?: 0.0
        val termYears = finanTermYears.toDoubleOrNull() ?: 0.0

        if (principal > 0 && termYears > 0) {
            val totalMonths = termYears * 12.0
            val emiValue = if (rateAnnual > 0) {
                val rateMonthly = (rateAnnual / 100.0) / 12.0
                (principal * rateMonthly * (1 + rateMonthly).pow(totalMonths)) /
                    ((1 + rateMonthly).pow(totalMonths) - 1)
            } else {
                principal / totalMonths
            }
            val totalPayment = emiValue * totalMonths
            val totalInterest = (totalPayment - principal).coerceAtLeast(0.0)
            finanEMIResult = String.format(Locale.US, "%.2f", emiValue)
            finanTotalPayment = String.format(Locale.US, "%.2f", totalPayment)
            finanTotalInterest = String.format(Locale.US, "%.2f", totalInterest)
        } else {
            finanEMIResult = "0.00"
            finanTotalPayment = "0.00"
            finanTotalInterest = "0.00"
        }

        val salary = financeTaxIncome.toDoubleOrNull() ?: 0.0
        val slab = financeTaxSlab.toDoubleOrNull() ?: 0.0
        financeTaxResult = String.format(Locale.US, "%.2f", (salary * slab / 100.0))
    }

    // Health formula triggers
    fun triggerHealthCalc() {
        val hCm = healthHeightCm.toDoubleOrNull() ?: 0.0
        val wKg = healthWeightKg.toDoubleOrNull() ?: 0.0
        val hM = hCm / 100.0

        if (hM > 0 && wKg > 0) {
            val bmi = wKg / (hM * hM)
            healthBmiResult = String.format(Locale.US, "%.2f", bmi)
            healthBmiStatus = when {
                bmi < 18.5 -> "Underweight"
                bmi < 25.0 -> "Normal weight"
                bmi < 30.0 -> "Overweight"
                else -> "Obese"
            }
        } else {
            healthBmiResult = "0.00"
            healthBmiStatus = "Enter valid values"
        }

        val age = healthAgeYears.toDoubleOrNull() ?: 28.0
        val baseBmr = if (healthGenderMale) {
            (10.0 * wKg) + (6.25 * hCm) - (5.0 * age) + 5.0
        } else {
            (10.0 * wKg) + (6.25 * hCm) - (5.0 * age) - 161.0
        }
        healthDailyCalorieResult = baseBmr.coerceAtLeast(0.0).roundToInt().toString()
    }

    // Geometry formula solver triggers
    fun triggerGeometrySolver() {
        val a = geomParamA.toDoubleOrNull() ?: 0.0
        val b = geomParamB.toDoubleOrNull() ?: 0.0

        geomAreaResult = when (geomShape2D) {
            "Circle" -> String.format(Locale.US, "%.2f", Math.PI * a * a)
            "Rectangle" -> String.format(Locale.US, "%.2f", a * b)
            else -> String.format(Locale.US, "%.2f", 0.5 * a * b)
        }

        geomVolumeResult = when (geomShape3D) {
            "Sphere" -> String.format(Locale.US, "%.2f", (4.0 / 3.0) * Math.PI * a.pow(3))
            "Cylinder" -> String.format(Locale.US, "%.2f", Math.PI * a.pow(2) * b)
            else -> String.format(Locale.US, "%.2f", (1.0 / 3.0) * Math.PI * a.pow(2) * b)
        }
    }

    // Advanced Matrix, Solver, Stats calculators
    fun triggerAdvancedCalculations() {
        val a = equationCoeffA.toDoubleOrNull() ?: 0.0
        val b = equationCoeffB.toDoubleOrNull() ?: 0.0
        val c = equationCoeffC.toDoubleOrNull() ?: 0.0

        equationSolvedKeys = if (a == 0.0) {
            if (b == 0.0) {
                if (c == 0.0) "Infinite solutions (0 = 0)" else "No solution"
            } else {
                "Linear root: x = ${String.format(Locale.US, "%.2f", -c / b)}"
            }
        } else {
            val discriminant = b * b - 4 * a * c
            if (discriminant > 0) {
                val r1 = (-b + sqrt(discriminant)) / (2 * a)
                val r2 = (-b - sqrt(discriminant)) / (2 * a)
                "x1 = ${String.format(Locale.US, "%.2f", r1)}, x2 = ${String.format(Locale.US, "%.2f", r2)}"
            } else if (discriminant == 0.0) {
                val r = -b / (2 * a)
                "x1 = x2 = ${String.format(Locale.US, "%.2f", r)}"
            } else {
                val realPart = -b / (2 * a)
                val imagPart = abs(sqrt(-discriminant) / (2 * a))
                "x1 = ${String.format(Locale.US, "%.2f", realPart)} + ${String.format(Locale.US, "%.2f", imagPart)}i, x2 = ${String.format(Locale.US, "%.2f", realPart)} - ${String.format(Locale.US, "%.2f", imagPart)}i"
            }
        }

        try {
            val values = statsInputText.split(",").mapNotNull { it.trim().toDoubleOrNull() }
            if (values.isNotEmpty()) {
                statsInputError = false
                val meanVal = values.average()
                val sorted = values.sorted()
                val medianVal = if (sorted.size % 2 == 0) {
                    (sorted[sorted.size / 2] + sorted[sorted.size / 2 - 1]) / 2.0
                } else {
                    sorted[sorted.size / 2]
                }

                val counts = values.groupingBy { it }.eachCount()
                val maxCount = counts.values.maxOrNull() ?: 0
                val modeVal = counts.filter { it.value == maxCount }.keys.first()

                val varianceSum = values.sumOf { (it - meanVal).pow(2) }
                val stdDevVal = sqrt(varianceSum / values.size)

                statsMean = String.format(Locale.US, "%.2f", meanVal)
                statsMedian = String.format(Locale.US, "%.2f", medianVal)
                statsMode = String.format(Locale.US, "%.2f", modeVal)
                statsStdDev = String.format(Locale.US, "%.2f", stdDevVal)
            } else {
                statsInputError = true
            }
        } catch (_: Exception) {
            statsInputError = true
        }
    }

    fun triggerVectorCalc() {
        try {
            val aParts = vectorAStr.split(",").mapNotNull { it.trim().toDoubleOrNull() }
            val bParts = vectorBStr.split(",").mapNotNull { it.trim().toDoubleOrNull() }
            if (aParts.size == 3 && bParts.size == 3) {
                vectorInputError = false
                val dot = aParts[0] * bParts[0] + aParts[1] * bParts[1] + aParts[2] * bParts[2]
                vectorDotProductResult = String.format(Locale.US, "%.2f", dot)
            } else {
                vectorInputError = true
            }
        } catch (_: Exception) {
            vectorInputError = true
        }
    }

    fun triggerMatrixCalc() {
        val c00 = matrixCell00.toDoubleOrNull() ?: 0.0
        val c01 = matrixCell01.toDoubleOrNull() ?: 0.0
        val c10 = matrixCell10.toDoubleOrNull() ?: 0.0
        val c11 = matrixCell11.toDoubleOrNull() ?: 0.0
        val det = c00 * c11 - c01 * c10
        matrixDeterminantResult = String.format(Locale.US, "%.2f", det)
    }

    fun triggerWorldSystemsCalculations() {
        val val1 = worldParamInputVal1.toDoubleOrNull() ?: 0.0
        val val2 = worldParamInputVal2.toDoubleOrNull() ?: 0.0

        worldSystemFormulaSolvedResult = when (worldSelectedFormulaName) {
            "Force (Newton's 2nd)" -> "${String.format(Locale.US, "%.2f", val1 * val2)} N"
            "Ohm's Law Voltage" -> "${String.format(Locale.US, "%.2f", val1 * val2)} V"
            "Ideal Gas Pressure" -> {
                val r = 8.314
                "${String.format(Locale.US, "%.2f", val2 * r * val1)} kPa"
            }
            "Kinetic Energy" -> "${String.format(Locale.US, "%.2f", 0.5 * val1 * val2 * val2)} J"
            else -> "0.00"
        }
    }

    override fun onCleared() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        super.onCleared()
    }
}
