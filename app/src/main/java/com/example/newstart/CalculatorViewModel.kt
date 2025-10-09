package com.example.newstart

import androidx.lifecycle.ViewModel

class CalculatorViewModel : ViewModel() {
    var number1 = ""
    var number2 = ""
    var currentOperation = ""
    var resultCalculated = false
    var displayValue = "0"
}