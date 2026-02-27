package com.example.lab1

import java.math.BigDecimal

class FreeConverter : Converter {
    override fun convertValue(value: Double?, fromUnit: UnitOfMeasurement, toUnit: UnitOfMeasurement): String {
        if (value == null) return ""

        val result = value * BigDecimal(fromUnit.relativeValue) / BigDecimal(toUnit.relativeValue)
        return BigDecimal(result)
            .stripTrailingZeros()
            .toPlainString()
    }

    override fun swapValues(currentInput: String, currentResult: String): Boolean {
        return false
    }

    override fun copyToClipboard(value: String): Boolean {
        return false
    }
}