package com.example.lab1

import java.math.BigDecimal

interface Converter {
    fun convertValue(value: BigDecimal?, fromUnit: UnitOfMeasurement, toUnit: UnitOfMeasurement): String
    fun swapValues(currentInput: String, currentResult: String): Boolean
    fun copyToClipboard(value: String): Boolean
}

data class UnitOfMeasurement(val name: String, val relativeValue: Double)