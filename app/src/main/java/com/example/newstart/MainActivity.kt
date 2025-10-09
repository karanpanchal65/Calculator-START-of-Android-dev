package com.example.newstart

import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.viewModels
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.*

// NOTE: I have removed SplashActivity from this file for clarity.
// It should be in its own file, SplashActivity.kt.

class MainActivity : AppCompatActivity() {

    private lateinit var displayTextView: TextView

    // The ViewModel now holds all the state. The Activity is stateless!
    private val viewModel: CalculatorViewModel by viewModels()

    @RequiresApi(Build.VERSION_CODES.R)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        // --- START: Full-screen code ---
        // --- START: Correct Full-screen code ---
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // For Android 11 (API 30) and above
            window.insetsController?.let { controller ->
                controller.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                controller.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            // For older versions
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_FULLSCREEN)
        }
// --- END: Correct Full-screen code ---
        // --- END: Full-screen code ---

        displayTextView = findViewById(R.id.displayTextView)

        displayTextView = findViewById(R.id.displayTextView)

        // *** KEY FIX ***: Restore the display text from the ViewModel after rotation.
        displayTextView.text = viewModel.displayValue

        // Safely set listeners for scientific buttons that only exist in landscape
        findViewById<Button>(R.id.buttonSqrt)?.setOnClickListener { onScientificClick(it) }
        findViewById<Button>(R.id.buttonPower)?.setOnClickListener { onScientificClick(it) }
        findViewById<Button>(R.id.buttonSin)?.setOnClickListener { onScientificClick(it) }
        findViewById<Button>(R.id.buttonCos)?.setOnClickListener { onScientificClick(it) }
        findViewById<Button>(R.id.buttonTan)?.setOnClickListener { onScientificClick(it) }
        findViewById<Button>(R.id.buttonLog)?.setOnClickListener { onScientificClick(it) }
    }

    // Every function now uses `viewModel.` to access state variables.

    fun onNumberClick(view: View) {
        val button = view as Button
        val number = button.text.toString()

        if (viewModel.resultCalculated) {
            onClearClick(view)
        }

        if (viewModel.currentOperation.isEmpty()) {
            if (viewModel.number1.length < 10) {
                viewModel.number1 += number
                updateDisplay(viewModel.number1)
            }
        } else {
            if (viewModel.number2.length < 10) {
                viewModel.number2 += number
                updateDisplay(viewModel.number2)
            }
        }
    }

    fun onDecimalClick(view: View) {
        if (viewModel.currentOperation.isEmpty()) {
            if (!viewModel.number1.contains(".")) {
                if (viewModel.number1.isEmpty()) viewModel.number1 += "0"
                viewModel.number1 += "."
                updateDisplay(viewModel.number1)
            }
        } else {
            if (!viewModel.number2.contains(".")) {
                if (viewModel.number2.isEmpty()) viewModel.number2 += "0"
                viewModel.number2 += "."
                updateDisplay(viewModel.number2)
            }
        }
    }

    fun onScientificClick(view: View) {
        if (viewModel.number1.isNotEmpty() && viewModel.number1 != "Error") {
            val button = view as Button
            val operation = button.text.toString()

            try {
                val num = viewModel.number1.toDouble()
                var result = 0.0

                when (operation) {
                    "√" -> result = sqrt(num)
                    "sin" -> result = sin(Math.toRadians(num))
                    "cos" -> result = cos(Math.toRadians(num))
                    "tan" -> result = tan(Math.toRadians(num))
                    "log" -> result = log10(num)
                    "^" -> {
                        viewModel.currentOperation = "^"
                        return
                    }
                }

                val resultString = formatResult(result)
                updateDisplay(resultString)
                viewModel.number1 = resultString
                viewModel.resultCalculated = true

            } catch (e: NumberFormatException) {
                showError()
            }
        }
    }

    fun onOperationClick(view: View) {
        val button = view as Button
        if (viewModel.number1.isNotEmpty()) {
            viewModel.currentOperation = button.text.toString()
            viewModel.resultCalculated = false
        }
    }

    fun onEqualsClick(view: View) {
        if (viewModel.number1.isNotEmpty() && viewModel.number2.isNotEmpty() && viewModel.currentOperation.isNotEmpty()) {
            try {
                val num1 = viewModel.number1.toDouble()
                val num2 = viewModel.number2.toDouble()

                val result = when (viewModel.currentOperation) {
                    "+" -> num1 + num2
                    "-" -> num1 - num2
                    "×" -> num1 * num2
                    "÷" -> if (num2 != 0.0) num1 / num2 else Double.NaN
                    "^" -> num1.pow(num2)
                    else -> 0.0
                }

                if (result.isNaN()) {
                    showError()
                } else {
                    val resultString = formatResult(result)
                    updateDisplay(resultString)
                    viewModel.number1 = resultString
                    viewModel.number2 = ""
                    viewModel.currentOperation = ""
                    viewModel.resultCalculated = true
                }
            } catch (e: NumberFormatException) {
                showError()
            }
        }
    }

    fun onClearClick(view: View) {
        viewModel.number1 = ""
        viewModel.number2 = ""
        viewModel.currentOperation = ""
        viewModel.resultCalculated = false
        updateDisplay("0")
    }

    fun onDeleteClick(view: View) {
        if (viewModel.resultCalculated) {
            onClearClick(view)
            return
        }

        if (viewModel.number2.isNotEmpty()) {
            viewModel.number2 = viewModel.number2.dropLast(1)
            updateDisplay(if (viewModel.number2.isEmpty()) "0" else viewModel.number2)
        } else if (viewModel.currentOperation.isNotEmpty()) {
            viewModel.currentOperation = ""
        } else if (viewModel.number1.isNotEmpty()) {
            viewModel.number1 = viewModel.number1.dropLast(1)
            updateDisplay(if (viewModel.number1.isEmpty()) "0" else viewModel.number1)
        }
    }

    // Helper functions to reduce repeated code
    private fun updateDisplay(text: String) {
        displayTextView.text = text
        viewModel.displayValue = text
    }

    private fun formatResult(result: Double): String {
        return if (result % 1.0 == 0.0) {
            result.toLong().toString()
        } else {
            String.format("%.7f", result).trimEnd('0').trimEnd('.')
        }
    }

    private fun showError() {
        updateDisplay("Error")
        viewModel.number1 = ""
        viewModel.number2 = ""
        viewModel.currentOperation = ""
        viewModel.resultCalculated = false
    }
}