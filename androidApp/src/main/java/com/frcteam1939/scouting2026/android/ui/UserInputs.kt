package com.frcteam1939.scouting2026.android.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.filled.Remove
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import kotlin.math.roundToInt
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.IntrinsicSize

// True on phones, false on tablets
@Composable
fun isCompactWidth(): Boolean = LocalConfiguration.current.screenWidthDp < 600

object UserInputs {
    @Composable
    fun TextboxInput(
        value: String,
        onValueChange: (String) -> Unit,
        modifier: Modifier = Modifier,
        label: String = "",
        singleLine: Boolean = false,
        forceNumberInput: Boolean = false,
        characterLimit: Int = 2500
    ) {
        val focusManager = LocalFocusManager.current

        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (label.isNotEmpty()) {
                    Text(
                        label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                OutlinedTextField(
                    value = value,
                    onValueChange = { input ->
                        val cleaned = if (forceNumberInput) input.filter(Char::isDigit) else input
                        onValueChange(cleaned.take(characterLimit))
                    },
                    modifier = Modifier
                        .fillMaxWidth(),
                    singleLine = singleLine,
                    shape = MaterialTheme.shapes.medium,
                    textStyle = MaterialTheme.typography.bodyLarge,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedBorderColor = MaterialTheme.colorScheme.primary
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (forceNumberInput) KeyboardType.Number else KeyboardType.Text,
                        imeAction = if (singleLine) ImeAction.Done else ImeAction.Default
                    ),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                )
            }
        }
    }

    @Composable
    fun RadioButtonInput(
        radioOptions: List<String>,
        selectedOption: String,
        onOptionSelected: (String) -> Unit,
        modifier: Modifier = Modifier
    ) {
        val spacing = if (isCompactWidth()) 8.dp else 16.dp

        Column(modifier.selectableGroup()) {
            radioOptions.forEach { text ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .selectable(
                            selected = (text == selectedOption),
                            onClick = { onOptionSelected(text) },
                            role = Role.RadioButton,
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        )
                        .padding(horizontal = spacing),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = (text == selectedOption),
                        onClick = null
                    )
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(start = spacing)
                    )
                }
            }
        }
    }

    // TODO: Handle maxSelected/minSelected
    @Composable
    fun CheckboxInput(
        checked: List<Boolean>,
        onCheckedChange: (List<Boolean>) -> Unit,
        modifier: Modifier = Modifier,
        label: String,
        checkboxOptions: List<String> = emptyList(),
        maxSelected: Int,
        minSelected: Int,
        ) {
        // Long options get their own row on phones
        val columns = if (isCompactWidth() && checkboxOptions.any { it.length > 14 }) 1 else 2

        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (label.isNotEmpty()) {
                    Text(
                        label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Column(
                    modifier = modifier.selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    checkboxOptions.chunked(columns).forEachIndexed { index, option ->
                        Row(
                            Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            option.forEachIndexed { offset, text ->
                                val trueIndex = index * columns + offset
                                Surface(
                                    modifier = Modifier.weight(1f).fillMaxHeight().padding(horizontal = 4.dp),
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .selectable(
                                                selected = (checked[trueIndex]),
                                                onClick = {
                                                    val updatedList = checked.toMutableList()
                                                    updatedList[trueIndex] = !updatedList[trueIndex]
                                                    onCheckedChange(updatedList)
                                                },
                                                role = Role.RadioButton,
                                                indication = ripple(color = MaterialTheme.colorScheme.primary),
                                                interactionSource = remember { MutableInteractionSource() }
                                            )
                                            .padding(horizontal = 16.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = (checked[trueIndex]),
                                            onCheckedChange = null
                                        )
                                        Text(
                                            text = text,
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.padding(start = 16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun SingleSelectButtonBarInput(
        label: String,
        options: List<String>,
        selectedOption: Int?,
        icons: List<Int> = emptyList(),
        onOptionSelected: (Int) -> Unit
    ) {
        val columns = if (isCompactWidth() && options.size > 3) 2 else options.size.coerceAtLeast(1)

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (label.isNotEmpty()) {
                    Text(
                        label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                options.withIndex().chunked(columns).forEach { rowOptions ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        rowOptions.forEach { (index, option) ->
                            val selected = index == selectedOption
                            Column(
                                modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                icons.getOrNull(index)?.let {
                                    Icon(
                                        painter = painterResource(id = it),
                                        contentDescription = null,
                                        modifier = Modifier.size(72.dp)
                                    )
                                }
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = { onOptionSelected(index) },
                                    shape = CircleShape,
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surface,
                                    contentColor = if (selected)
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    else
                                        MaterialTheme.colorScheme.onSurface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outlineVariant
                                    )
                                ) {
                                    Text(
                                        text = option,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 16.dp),
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun TextButtonInput(
        onClick: () -> Unit,
        text: String,
        modifier: Modifier = Modifier,
        containerColor: Color = MaterialTheme.colorScheme.error,
        contentColor: Color = MaterialTheme.colorScheme.onError,
        shape: Shape = MaterialTheme.shapes.small
    ) {
        TextButton(
            onClick = { onClick() },
            modifier = modifier,
            colors = ButtonDefaults.textButtonColors(
                containerColor = containerColor,
                contentColor = contentColor
            ),
            shape = shape
        ) {
            Text(text = text, style = MaterialTheme.typography.bodyLarge)
        }
    }

    @Composable
    fun SliderInput(
        value: Int,
        onValueChange: (Int) -> Unit,
        minVal: Int = 0,
        maxVal: Int,
        modifier: Modifier = Modifier,
        // valueRange: ClosedFloatingPointRange<Int>,
        colors: SliderColors = SliderDefaults.colors(
            activeTickColor = MaterialTheme.colorScheme.primaryContainer,
            inactiveTrackColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        require(minVal <= maxVal) { "minVal must be <= maxVal" }

        val clampedValue = value.coerceIn(minVal, maxVal)
        val steps = (maxVal - minVal - 1).coerceAtLeast(0)
        Slider(
            value = clampedValue.toFloat(),
            onValueChange = { input ->
                onValueChange(input.roundToInt().coerceIn(minVal, maxVal))
            },
            modifier = modifier,
            colors = colors,
            steps = steps,
            valueRange = minVal.toFloat()..maxVal.toFloat()
        )
    }

    @Composable
    fun CounterInput(
        value: Int,
        modifier: Modifier = Modifier,
        minVal: Int = 0,
        maxVal: Int = Int.MAX_VALUE,
        step: Int = 1,
        onValueChange: (Int) -> Unit
    ) {
        require(minVal <= maxVal) { "minVal must be <= maxVal" }
        require(step > 0) { "step must be > 0" }

        val clampedValue = value.coerceIn(minVal, maxVal)

        fun setValue(newValue: Int) {
            onValueChange(newValue.coerceIn(minVal, maxVal))
        }

        Row(
            modifier = modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = {
                    val next = (clampedValue.toLong() - step.toLong())
                        .coerceAtLeast(minVal.toLong())
                        .toInt()
                    setValue(next)
                },
                enabled = clampedValue > minVal
            ) {
                Icon(
                    contentDescription = "Decrease",
                    imageVector = Icons.Default.Remove
                )
            }

            Text(
                text = "$clampedValue",
                modifier = Modifier.padding(horizontal = 10.dp)
            )

            IconButton(
                onClick = {
                    val next = (clampedValue.toLong() + step.toLong())
                        .coerceAtMost(maxVal.toLong())
                        .toInt()
                    setValue(next)
                },
                enabled = clampedValue < maxVal
            ) {
                Icon(
                    contentDescription = "Increase",
                    imageVector = Icons.Default.Add
                )
            }
        }
    }

    @Composable
    fun SwitchTextBarInput(
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit,
        text: String
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.weight(1f)
                )
                Switch(checked = checked, onCheckedChange = onCheckedChange)
            }
        }
    }

    @Composable
    fun OutlinedButtonInput(
        onClick: () -> Unit,
        icon: ImageVector,
        modifier: Modifier = Modifier,
        buttonText: String = "",
        containerColor: Color = MaterialTheme.colorScheme.background,
        iconColor: Color = MaterialTheme.colorScheme.primary
    ) {
        OutlinedButton(
            onClick = { onClick() },
            modifier = modifier,
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = containerColor
            )
        ) {
            Text(text = buttonText)
            Icon(
                imageVector = icon,
                contentDescription = "",
                tint = iconColor
            )
        }
    }

    @Composable
    fun OutlinedButtonTextBarInput(
        text: String,
        textColor: Color = MaterialTheme.colorScheme.onBackground,
        icon: ImageVector,
        onClick: () -> Unit,
        buttonText: String = ""
    ) {
        Divider(thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                color = textColor,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )
            OutlinedButton(
                onClick = { onClick() },
            ) {
                Text(text = buttonText)
                Icon(
                    imageVector = icon,
                    contentDescription = ""
                )
            }
        }
        Divider(thickness = 1.dp)
    }

    // Buttons are enumerated starting from the right
    @Composable
    fun DoubleOutlinedButtonTextBarInput(
        text: String,
        iconOne: ImageVector,
        onButtonOneClick: () -> Unit,
        buttonOneText: String = "",
        iconTwo: ImageVector,
        onButtonTwoClick: () -> Unit,
        buttonTwoText: String = ""
    ) {
        Divider(thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = text, overflow = TextOverflow.Ellipsis, maxLines = 1)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onButtonTwoClick() },
                ) {
                    Text(text = buttonTwoText)
                    Icon(
                        imageVector = iconTwo,
                        contentDescription = ""
                    )
                }
                OutlinedButton(
                    onClick = { onButtonOneClick() },
                ) {
                    Text(text = buttonOneText)
                    Icon(
                        imageVector = iconOne,
                        contentDescription = ""
                    )
                }
            }
        }
        Divider(thickness = 1.dp)
    }

    @Composable
    fun TripleOutlinedButtonTextBarInput(
        text: String,
        iconOne: ImageVector,
        onButtonOneClick: () -> Unit,
        buttonOneText: String = "",
        iconTwo: ImageVector,
        onButtonTwoClick: () -> Unit,
        buttonTwoText: String = "",
        iconThree: ImageVector,
        onButtonThreeClick: () -> Unit,
        buttonThreeText: String = ""
    ) {
        Divider(thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = text, overflow = TextOverflow.Ellipsis, maxLines = 1)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onButtonThreeClick() },
                ) {
                    Text(text = buttonThreeText)
                    Icon(
                        imageVector = iconThree,
                        contentDescription = ""
                    )
                }
                OutlinedButton(
                    onClick = { onButtonTwoClick() },
                ) {
                    Text(text = buttonTwoText)
                    Icon(
                        imageVector = iconTwo,
                        contentDescription = ""
                    )
                }
                OutlinedButton(
                    onClick = { onButtonOneClick() },
                ) {
                    Text(text = buttonOneText)
                    Icon(
                        imageVector = iconOne,
                        contentDescription = ""
                    )
                }
            }
        }
        Divider(thickness = 1.dp)
    }

    @Composable
    fun DropdownInput(
        options: List<String>,
        selectedOption: String,
        onOptionSelected: (String) -> Unit
    ) {
        var expanded by remember { mutableStateOf(false) }
        var selectedOption by remember { mutableStateOf(selectedOption) }

        Box {
            OutlinedButton(
                onClick = { expanded = true },
            ) {
                Text(
                    text = selectedOption,
                    maxLines = 1
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Dropdown arrow"
                )
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                content = {
                    options.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                onOptionSelected(option)
                                selectedOption = option
                                expanded = false // Close the menu
                            },
                        )
                    }
                }
            )
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun DropdownTextBarInput(
        options: List<String>,
        selectedOption: String,
        onOptionSelected: (String) -> Unit,
        text: String
    ) {
        var expanded by remember { mutableStateOf(false) }
        var currentOption by remember(selectedOption) { mutableStateOf(selectedOption) }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (text.isNotEmpty()) {
                    Text(
                        text,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = it }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .border(
                                width = if (expanded) 2.dp else 1.dp,
                                color = if (expanded) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant,
                                shape = MaterialTheme.shapes.medium
                            )
                            .heightIn(min = 56.dp)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = currentOption,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded)
                    }
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        shape = MaterialTheme.shapes.medium,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        options.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option, style = MaterialTheme.typography.bodyLarge) },
                                onClick = {
                                    onOptionSelected(option)
                                    currentOption = option
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}


@Preview
@Composable
fun Prev() {
    var count by remember { mutableIntStateOf(0) }
    MyApplicationTheme(darkTheme = false) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            UserInputs.CounterInput(
                value = count,
                onValueChange = { newValue ->
                    count = newValue
                }
            )
        }
    }
}

