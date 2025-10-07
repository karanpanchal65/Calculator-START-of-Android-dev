package com.example.newstart

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity




/**
 * Splash Screen Activity
 * This is the first screen that launches.
 * In a larger project, this would be in its own file (e.g., SplashActivity.kt).
 */
class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        // This line connects the Kotlin code to your activity_splash.xml layout file.
        setContentView(R.layout.activity_splash)

        // Hide the action bar at the top for a cleaner splash screen
        supportActionBar?.hide()

        // Use a Handler to wait for 2.5 seconds (2500 milliseconds)
        Handler(Looper.getMainLooper()).postDelayed({
            // After the delay, create an Intent to start the MainActivity
            startActivity(Intent(this, MainActivity::class.java))
            // Close the splash screen so the user can't press 'back' to see it again
            finish()
        }, 2500)
    }
}


/**
 * Main Calculator Activity
 * This is the logic for the calculator screen (activity_main.xml).
 * The previous Jetpack Compose code has been replaced with this.
 */
class MainActivity : AppCompatActivity() {

    // A "late-initialized" variable to hold a reference to our display TextView from the XML.
    private lateinit var displayTextView: TextView

    // Variables to hold the calculator's state
    private var number1 = ""
    private var number2 = ""
    private var currentOperation = ""
    private var resultCalculated = false

     override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // This line connects this Activity's logic to your activity_main.xml layout file.
        setContentView(R.layout.activity_main)

        // Find the TextView in our layout by its ID and store it in our variable.
        displayTextView = findViewById(R.id.displayTextView)
    }





    // This function is called when any number button (0-9) is clicked.
    // We link to it using the android:onClick="onNumberClick" attribute in the XML.
    fun onNumberClick(view: View) {
        val button = view as Button
        val number = button.text.toString()

        if (resultCalculated) {
            onClearClick(view) // Start fresh if we just calculated a result
            resultCalculated = false
        }

        // If no operation is set yet, we are typing the first number.
        if (currentOperation.isEmpty()) {
            if (number1.length < 10) { // Limit number length
                number1 += number
                displayTextView.text = number1
            }
        }
        // Otherwise, we are typing the second number.
        else {
            if (number2.length < 10) { // Limit number length
                number2 += number
                displayTextView.text = number2
            }
        }
    }

    // Called when the decimal button is clicked.
    fun onDecimalClick(view: View) {
        if (currentOperation.isEmpty()) {
            if (!number1.contains(".")) {
                if(number1.isEmpty()) number1 += "0"
                number1 += "."
                displayTextView.text = number1
            }
        } else {
            if (!number2.contains(".")) {
                if(number2.isEmpty()) number2 += "0"
                number2 += "."
                displayTextView.text = number2
            }
        }
    }

    // Called when an operation button (+, -, ×, ÷) is clicked.
    fun onOperationClick(view: View) {
        val button = view as Button
        // We only set the operation if the first number has been entered.
        if (number1.isNotEmpty()) {
            currentOperation = button.text.toString()
        }
    }

    // Called when the equals button is clicked to perform the calculation.
    // In MainActivity.kt

    fun onEqualsClick(view: View) {
        if (number1.isNotEmpty() && number2.isNotEmpty() && currentOperation.isNotEmpty()) {
            // Use a try-catch block for safety against any unexpected parsing issues
            try {
                val num1 = number1.toDouble()
                val num2 = number2.toDouble()

                val result = when (currentOperation) {
                    "+" -> num1 + num2
                    "-" -> num1 - num2
                    "×" -> num1 * num2
                    "÷" -> if (num2 != 0.0) num1 / num2 else Double.NaN // Handle division by zero
                    else -> 0.0
                }

                // --- START OF THE FIX ---

                if (result.isNaN()) {
                    // If the result is an error (Not a Number)
                    displayTextView.text = "Error"
                    // Clear everything to prevent the "Error" string from being used later
                    number1 = ""
                    number2 = ""
                    currentOperation = ""
                    resultCalculated = false // Set to false so the user can start typing a new number
                } else {
                    // If the calculation was successful
                    val resultString = if (result % 1.0 == 0.0) {
                        result.toLong().toString() // Show as integer if no decimal part
                    } else {
                        result.toString()
                    }

                    displayTextView.text = resultString
                    number1 = resultString // The result becomes the new first number
                    number2 = ""
                    currentOperation = ""
                    resultCalculated = true
                }

                // --- END OF THE FIX ---

            } catch (e: NumberFormatException) {
                // This is a failsafe in case something like "." gets through
                displayTextView.text = "Error"
                onClearClick(view) // Reset the calculator
            }
        }
    }
    // Called when the 'AC' (All Clear) button is clicked.
    fun onClearClick(view: View) {
        number1 = ""
        number2 = ""
        currentOperation = ""
        displayTextView.text = "0"
        resultCalculated = false
    }

    // Called when the 'Del' (Delete) button is clicked.
    fun onDeleteClick(view: View) {
        if (number2.isNotEmpty()) {
            number2 = number2.dropLast(1)
            displayTextView.text = if (number2.isEmpty()) "0" else number2
        } else if (currentOperation.isNotEmpty()) {
            // This part is intentionally left blank in this simple logic.
            // Deleting an operator could be handled differently.
        } else if (number1.isNotEmpty()) {
            number1 = number1.dropLast(1)
            displayTextView.text = if (number1.isEmpty()) "0" else number1
        }
    }
}
//
//package com.example.newstart
//
//import android.content.Intent
//import android.os.Bundle
//import android.os.Handler
//import android.os.Looper
//import android.view.View
//import android.widget.Button
//import android.widget.TextView
//import androidx.appcompat.app.AppCompatActivity
//
///**
// * Splash Screen Activity
// */
//class SplashActivity : AppCompatActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_splash)
//        supportActionBar?.hide()
//
//        Handler(Looper.getMainLooper()).postDelayed({
//            startActivity(Intent(this, MainActivity::class.java))
//            finish()
//        }, 2500)
//    }
//}
//
//
///**
// * Main Calculator Activity
// */
//class MainActivity : AppCompatActivity() {
//
//    private lateinit var displayTextView: TextView
//    private var number1 = ""
//    private var number2 = ""
//    private var currentOperation = ""
//    private var resultCalculated = false
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_main)
//        displayTextView = findViewById(R.id.displayTextView)
//    }
//
//    fun onNumberClick(view: View) {
//        // If a result was just calculated, clear everything to start a new number.
//        if (resultCalculated) {
//            onClearClick(view)
//        }
//
//        val button = view as Button
//        val number = button.text.toString()
//
//        if (currentOperation.isEmpty()) {
//            if (number1.length < 10) {
//                number1 += number
//                displayTextView.text = number1
//            }
//        } else {
//            if (number2.length < 10) {
//                number2 += number
//                displayTextView.text = number2
//            }
//        }
//    }
//
//    fun onDecimalClick(view: View) {
//        if (resultCalculated) {
//            onClearClick(view)
//        }
//
//        if (currentOperation.isEmpty()) {
//            if (!number1.contains(".")) {
//                if (number1.isEmpty()) number1 += "0"
//                number1 += "."
//                displayTextView.text = number1
//            }
//        } else {
//            if (!number2.contains(".")) {
//                if (number2.isEmpty()) number2 += "0"
//                number2 += "."
//                displayTextView.text = number2
//            }
//        }
//    }
//
//    fun onOperationClick(view: View) {
//        // If user presses another operator when a full expression is ready (e.g., "5 + 2" then "*")
//        if (number1.isNotEmpty() && number2.isNotEmpty()) {
//            onEqualsClick(view)
//        }
//
//        val button = view as Button
//        // Make sure we don't set an operator on an empty or error state
//        if (number1.isNotEmpty() && number1 != "Error") {
//            currentOperation = button.text.toString()
//            resultCalculated = false // Allow typing of number2
//        }
//    }
//
//    fun onEqualsClick(view: View) {
//        if (number1.isEmpty() || number2.isEmpty() || currentOperation.isEmpty()) {
//            return // Do nothing if there's not a complete expression
//        }
//
//        try {
//            val num1 = number1.toDouble()
//            val num2 = number2.toDouble()
//
//            val result = when (currentOperation) {
//                "+" -> num1 + num2
//                "-" -> num1 - num2
//                "×" -> num1 * num2
//                "÷" -> if (num2 != 0.0) num1 / num2 else Double.NaN // Handle division by zero
//                else -> 0.0
//            }
//
//            // --- THIS IS THE KEY FIX ---
//            if (result.isNaN()) {
//                displayTextView.text = "Error"
//                // Reset internal state completely after an error
//                number1 = ""
//                number2 = ""
//                currentOperation = ""
//                resultCalculated = false
//            } else {
//                val resultString = if (result % 1.0 == 0.0) {
//                    result.toLong().toString()
//                } else {
//                    String.format("%.7f", result).trimEnd('0').trimEnd('.')
//                }
//
//                displayTextView.text = resultString
//                number1 = resultString // The result becomes the new first number
//                number2 = ""
//                currentOperation = ""
//                resultCalculated = true
//            }
//
//        } catch (e: NumberFormatException) {
//            displayTextView.text = "Error"
//            // Ensure a full reset in case of any unexpected format error
//            number1 = ""
//            number2 = ""
//            currentOperation = ""
//            resultCalculated = false
//        }
//    }
//
//    fun onClearClick(view: View) {
//        number1 = ""
//        number2 = ""
//        currentOperation = ""
//        displayTextView.text = "0"
//        resultCalculated = false
//    }
//
//    fun onDeleteClick(view: View) {
//        if (resultCalculated) {
//            onClearClick(view)
//            return
//        }
//
//        if (number2.isNotEmpty()) {
//            number2 = number2.dropLast(1)
//            displayTextView.text = if (number2.isEmpty()) "0" else number2
//        } else if (currentOperation.isNotEmpty()) {
//            currentOperation = "" // Allow deleting the operator
//        } else if (number1.isNotEmpty()) {
//            number1 = number1.dropLast(1)
//            displayTextView.text = if (number1.isEmpty()) "0" else number1
//        }
//    }
//}