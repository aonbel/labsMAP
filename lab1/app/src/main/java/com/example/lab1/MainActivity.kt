package com.example.lab1

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab1.ui.theme.Lab1Theme
import java.math.BigDecimal

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Lab1Theme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val converter = createConverter()
                    ConverterApp(converter = converter)
                }
            }
        }
    }
}

@Composable
fun Dropdown(
    values: Array<String>,
    selected: Int,
    onValueSelection: (selectedValue: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        Button(onClick = { expanded = !expanded }) {
            Text(text = values[selected])
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            values.forEachIndexed { index, value ->
                DropdownMenuItem(text = {
                    Text(text = value)
                }, onClick = {
                    onValueSelection(index)
                    expanded = false
                })
            }
        }
    }
}

@Composable
fun ConstantNumberField(
    label: String,
    value: String,
    converter: Converter,
    modifier: Modifier = Modifier
) {
    val clipboardManager = LocalClipboardManager.current

    Row(modifier, Arrangement.SpaceBetween) {
        TextField(
            label = { Text(label) },
            value = value,
            onValueChange = { },
            enabled = false,
            modifier = Modifier.weight(1f)
        )

        if (converter.copyToClipboard(value)) {
            IconButton(
                onClick = {
                    clipboardManager.setText(AnnotatedString(value))
                }
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = "Copy to clipboard"
                )
            }
        }
    }
}

@Composable
fun NumberKeyboard(value: String, onValueUpdate: (String) -> Unit, modifier: Modifier = Modifier) {
    val buttons = listOf(
        listOf("7", "8", "9"),
        listOf("4", "5", "6"),
        listOf("1", "2", "3"),
        listOf("0", ".", "C")
    )

    Surface(modifier) {
        Column(Modifier.fillMaxSize(), Arrangement.spacedBy(8.dp)) {
            buttons.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { label ->
                        Button(
                            onClick = {
                                when (label) {
                                    "C" -> if (value.isNotEmpty()) onValueUpdate(value.dropLast(1))
                                    "." -> if (!value.contains(".")) {
                                        onValueUpdate(if (value.isEmpty()) "0." else "$value.")
                                    }
                                    else -> if (value.length < 25) {
                                        onValueUpdate(value + label)
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = label)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConverterApp(converter: Converter, modifier: Modifier = Modifier) {
    val categoriesToUnits = mapOf(
        "Length" to arrayOf(
            UnitOfMeasurement("mm", 0.001),
            UnitOfMeasurement("cm", 0.01),
            UnitOfMeasurement("m", 1.0)
        ),
        "Weight" to arrayOf(
            UnitOfMeasurement("mg", 0.001),
            UnitOfMeasurement("g", 1.0),
            UnitOfMeasurement("kg", 1000.0)
        ),
        "Currency" to arrayOf(
            UnitOfMeasurement("USD", 1.0),
            UnitOfMeasurement("EUR", 1.18),
            UnitOfMeasurement("RUB", 0.013)
        )
    )

    val categories = categoriesToUnits.keys.toTypedArray()
    var selectedCategoryIndex by rememberSaveable { mutableIntStateOf(0) }
    val currentUnits = categoriesToUnits[categories[selectedCategoryIndex]]!!

    var selectedFromUnitIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedToUnitIndex by rememberSaveable { mutableIntStateOf(0) }
    var valueInput by rememberSaveable { mutableStateOf("") }

    val fromUnit = currentUnits[selectedFromUnitIndex]
    val toUnit = currentUnits[selectedToUnitIndex]
    val resultValue = converter.convertValue(valueInput.toBigDecimalOrNull(), fromUnit, toUnit)

    val configuration = LocalConfiguration.current
    val isPortrait = configuration.orientation == Configuration.ORIENTATION_PORTRAIT

    if (isPortrait) {
        Column(modifier.padding(24.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Dropdown(categories, selectedCategoryIndex, {
                    selectedCategoryIndex = it
                    selectedFromUnitIndex = 0
                    selectedToUnitIndex = 0
                })
                Dropdown(currentUnits.map { it.name }.toTypedArray(), selectedFromUnitIndex, { selectedFromUnitIndex = it })
                Dropdown(currentUnits.map { it.name }.toTypedArray(), selectedToUnitIndex, { selectedToUnitIndex = it })
            }

            Spacer(Modifier.height(16.dp))

            ConstantNumberField("Input value", valueInput, converter, Modifier.fillMaxWidth())

            Spacer(Modifier.height(8.dp))

            Button(onClick = {
                if (converter.swapValues(valueInput, resultValue)) {
                    valueInput = resultValue

                    val temp = selectedFromUnitIndex
                    selectedFromUnitIndex = selectedToUnitIndex
                    selectedToUnitIndex = temp
                }
            }) {
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowUp,
                    contentDescription = "Swap values"
                )
            }

            Spacer(Modifier.height(8.dp))

            ConstantNumberField("Result value", resultValue, converter, Modifier.fillMaxWidth())

            Spacer(Modifier.height(24.dp))

            NumberKeyboard(valueInput, { valueInput = it }, Modifier.fillMaxSize())
        }
    } else {
        Row(modifier.padding(24.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Dropdown(categories, selectedCategoryIndex, {
                        selectedCategoryIndex = it
                        selectedFromUnitIndex = 0
                        selectedToUnitIndex = 0
                    })
                    Dropdown(currentUnits.map { it.name }.toTypedArray(), selectedFromUnitIndex, { selectedFromUnitIndex = it })
                    Dropdown(currentUnits.map { it.name }.toTypedArray(), selectedToUnitIndex, { selectedToUnitIndex = it })
                }

                Spacer(Modifier.height(16.dp))
                ConstantNumberField("Input value", valueInput, converter, Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Button(onClick = {
                    if (converter.swapValues(valueInput, resultValue)) {
                        valueInput = resultValue

                        val temp = selectedFromUnitIndex
                        selectedFromUnitIndex = selectedToUnitIndex
                        selectedToUnitIndex = temp
                    }
                }) {
                    Icon(imageVector = Icons.Outlined.KeyboardArrowUp, contentDescription = "Swap values")
                }
                Spacer(Modifier.height(8.dp))
                ConstantNumberField("Result value", resultValue, converter, Modifier.fillMaxWidth())
            }

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                NumberKeyboard(valueInput, { valueInput = it }, Modifier.fillMaxSize())
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Lab1Theme {
        ConverterApp(object : Converter {
            override fun convertValue(value: BigDecimal?, fromUnit: UnitOfMeasurement, toUnit: UnitOfMeasurement): String = "123"
            override fun swapValues(currentInput: String, currentResult: String): Boolean = false
            override fun copyToClipboard(value: String): Boolean = true
        })
    }
}
