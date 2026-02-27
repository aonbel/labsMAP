package com.example.lab1

import java.math.BigDecimal

class PremiumConverter : Converter {
    override fun convertValue(value: BigDecimal?, fromUnit: UnitOfMeasurement, toUnit: UnitOfMeasurement): String {
        if (value == null) return ""

        val result = value * BigDecimal(fromUnit.relativeValue) / BigDecimal(toUnit.relativeValue)

        return result
            .stripTrailingZeros()
            .toPlainString()
    }

    override fun swapValues(currentInput: String, currentResult: String): Boolean {
        return true
    }

    override fun copyToClipboard(value: String): Boolean {
        return value.isNotEmpty()
    }
}