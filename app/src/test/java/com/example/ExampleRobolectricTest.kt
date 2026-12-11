package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ui.CalculatorViewModel
import com.example.ui.ProgrammerBase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Tree Calc", appName)
  }

  @Test
  fun `verify button flow smart parens percentage and continuous calculation`() {
    val application = ApplicationProvider.getApplicationContext<Context>() as Application
    val viewModel = CalculatorViewModel(application)

    viewModel.onButtonClick("()")
    viewModel.onButtonClick("2")
    viewModel.onButtonClick("+")
    viewModel.onButtonClick("3")
    viewModel.onButtonClick("()")
    assertEquals("(2+3)", viewModel.currentExpression)
    assertEquals("5", viewModel.livePreviewResult)

    viewModel.onButtonClick("=")
    assertEquals("5", viewModel.lastCalculatedResult)

    // Operator after '=' continues from result
    viewModel.onButtonClick("×")
    viewModel.onButtonClick("4")
    viewModel.onButtonClick("=")
    assertEquals("20", viewModel.lastCalculatedResult)

    // Percentage key
    viewModel.onButtonClick("%")
    assertEquals("20%", viewModel.currentExpression)
    viewModel.onButtonClick("=")
    assertEquals("0.2", viewModel.lastCalculatedResult)

    // AC clears cleanly
    viewModel.onButtonClick("AC")
    assertEquals("", viewModel.currentExpression)
    assertEquals("", viewModel.lastCalculatedResult)
  }

  @Test
  fun `verify programmer keypad and base conversion`() {
    val application = ApplicationProvider.getApplicationContext<Context>() as Application
    val viewModel = CalculatorViewModel(application)

    viewModel.programmerActiveBase = ProgrammerBase.HEX
    viewModel.onProgrammerKeyClick("F")
    viewModel.onProgrammerKeyClick("F")
    assertEquals("255", viewModel.programmerInputDecimal)
    assertEquals("11111111", viewModel.getProgrammerBin())
    assertEquals("377", viewModel.getProgrammerOct())
  }

  @Test
  fun `verify future birth date sets age error`() {
    val application = ApplicationProvider.getApplicationContext<Context>() as Application
    val viewModel = CalculatorViewModel(application)

    viewModel.birthDateString = "2099-01-01"
    viewModel.triggerAgeCalc()
    assertTrue(viewModel.ageInputError)
  }

  @Test
  fun `verify multi unit converter calculations and swap`() {
    val application = ApplicationProvider.getApplicationContext<Context>() as Application
    val viewModel = CalculatorViewModel(application)

    // Currency (USD to EUR)
    viewModel.converterCategory = "Currency"
    viewModel.unitFrom = "USD"
    viewModel.unitTo = "EUR"
    viewModel.converterInputValue = "100"
    viewModel.triggerUnitConversion()
    assertEquals("92", viewModel.converterOutputValue)

    // Swap back to EUR -> USD
    viewModel.swapConverterUnits()
    assertEquals("EUR", viewModel.unitFrom)
    assertEquals("USD", viewModel.unitTo)

    // Temperature negative toggle (-40 C = -40 F)
    viewModel.selectConverterCategory("Temperature")
    viewModel.converterInputValue = "40"
    viewModel.toggleConverterSign()
    assertEquals("-40", viewModel.converterOutputValue)

    // Weight and mass (kg to g)
    viewModel.converterCategory = "Weight and mass"
    viewModel.unitFrom = "kg"
    viewModel.unitTo = "g"
    viewModel.converterInputValue = "1.5"
    viewModel.triggerUnitConversion()
    assertEquals("1500", viewModel.converterOutputValue)

    // Angle (deg to rad)
    viewModel.converterCategory = "Angle"
    viewModel.unitFrom = "deg"
    viewModel.unitTo = "rad"
    viewModel.converterInputValue = "180"
    viewModel.triggerUnitConversion()
    assertEquals("3.141593", viewModel.converterOutputValue)
  }

  @Test
  fun `verify quadratic edge case when a is zero`() {
    val application = ApplicationProvider.getApplicationContext<Context>() as Application
    val viewModel = CalculatorViewModel(application)
    viewModel.equationCoeffA = "0"
    viewModel.equationCoeffB = "2"
    viewModel.equationCoeffC = "-6"
    viewModel.triggerAdvancedCalculations()
    assertEquals("Linear root: x = 3.00", viewModel.equationSolvedKeys)
  }
}
