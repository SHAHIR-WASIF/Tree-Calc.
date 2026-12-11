package com.example

import com.example.util.MathEvaluator
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun mathEvaluator_evaluatesCorrectly() {
    assertEquals(14.0, MathEvaluator.evaluate("2 + 4 * 3", true), 0.0001)
    assertEquals(18.0, MathEvaluator.evaluate("(2 + 4) * 3", true), 0.0001)
    assertEquals(1.0, MathEvaluator.evaluate("sin(π / 2)", true), 0.0001)
    assertEquals(0.5, MathEvaluator.evaluate("sin(30)", false), 0.0001)
    assertEquals(30.0, MathEvaluator.evaluate("asin(0.5)", false), 0.0001)
    assertEquals(8.0, MathEvaluator.evaluate("2^3", true), 0.0001)
    assertEquals(5.0, MathEvaluator.evaluate("sqrt(25)", true), 0.0001)
    assertEquals(120.0, MathEvaluator.evaluate("5!", true), 0.0001)

    // Percentage (%) & Modulo (mod)
    assertEquals(0.5, MathEvaluator.evaluate("50%", true), 0.0001)
    assertEquals(20.0, MathEvaluator.evaluate("200 * 10%", true), 0.0001)
    assertEquals(1.0, MathEvaluator.evaluate("10 mod 3", true), 0.0001)

    // Implicit multiplication & x variable for graphing
    assertEquals(14.0, MathEvaluator.evaluate("2(3 + 4)", true), 0.0001)
    assertEquals(7.0, MathEvaluator.evaluate("2x + 1", true, xValue = 3.0), 0.0001)
    assertEquals(-4.0, MathEvaluator.evaluate("-2^2", true), 0.0001)
    assertEquals(4.0, MathEvaluator.evaluate("(-2)^2", true), 0.0001)
  }
}
