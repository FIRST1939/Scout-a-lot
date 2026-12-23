package com.frcteam1939.scouting2026.android.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

// UI flag for smaller devices
@Composable
fun isCompactWidth(): Boolean = LocalConfiguration.current.screenWidthDp < 600

// Card defaults
@Composable
private fun cardPadding(): Dp = if (isCompactWidth()) 12.dp else 16.dp
private val itemSpacing = 8.dp

object UserInputs {
    // Don't put cards in cards pretty please
    @Composable
    fun InputCard(
        label: String,
        modifier: Modifier = Modifier,
        content: @Composable ColumnScope.() -> Unit
    ) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(cardPadding()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (label.isNotEmpty()) {
                    Text(
                        label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                content()
            }
        }
    }

    // The first photo is the primary one
    @Composable
    fun PhotoInput(
        photos: List<ImageBitmap>,
        shownIndex: Int,
        onShowPhoto: (Int) -> Unit,
        onTakePhoto: () -> Unit,
        onRemovePhoto: (Int) -> Unit,
        onMakePrimary: (Int) -> Unit,
        label: String = "",
        reminders: List<String> = emptyList()
    ) {
        InputCard(label) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                reminders.forEach { Text("• $it", style = MaterialTheme.typography.bodyLarge) }
            }
            photos.getOrNull(shownIndex)?.let { photo ->
                Image(
                    bitmap = photo,
                    contentDescription = "Photo ${shownIndex + 1} of ${photos.size}",
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .widthIn(max = 400.dp)
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(MaterialTheme.shapes.medium)
                )
            }
            if (photos.size > 1) {
                Row(
                    modifier = Modifier.align(Alignment.CenterHorizontally).horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(itemSpacing)
                ) {
                    photos.forEachIndexed { index, photo ->
                        PhotoThumbnail(
                            photo = photo,
                            description = if (index == 0) "Show primary photo" else "Show photo ${index + 1}",
                            isShown = index == shownIndex,
                            isPrimary = index == 0,
                            onClick = { onShowPhoto(index) }
                        )
                    }
                }
            }
            if (photos.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(itemSpacing)
                ) {
                    OutlinedButton(
                        onClick = { onRemovePhoto(shownIndex) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text("Remove", style = MaterialTheme.typography.labelMedium)
                    }
                    if (photos.size > 1) {
                        OutlinedButton(
                            onClick = { onMakePrimary(shownIndex) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            enabled = shownIndex != 0,
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Text(
                                text = if (shownIndex == 0) "Primary photo" else "Make primary",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
            Button(
                onClick = onTakePhoto,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(
                    imageVector = Icons.Default.PhotoCamera,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = if (photos.isEmpty()) "Take photo" else "Take another",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }

    @Composable
    private fun PhotoThumbnail(
        photo: ImageBitmap,
        description: String,
        isShown: Boolean,
        isPrimary: Boolean,
        onClick: () -> Unit
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(MaterialTheme.shapes.small)
                .clickable(onClick = onClick)
        ) {
            Image(bitmap = photo, contentDescription = description, modifier = Modifier.fillMaxSize())
            if (isShown) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(3.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.small)
                )
            }
            if (isPrimary) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(all = 6.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                        .padding(all = 2.dp)
                        .size(16.dp),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }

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

        InputCard(label, modifier) {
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

    @Composable
    fun RadioButtonInput(
        radioOptions: List<String>,
        selectedOption: String,
        onOptionSelected: (String) -> Unit,
        modifier: Modifier = Modifier
    ) {
        val compact = isCompactWidth()

        Column(modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(itemSpacing)) {
            radioOptions.forEach { text ->
                val selected = text == selectedOption
                Surface(
                    selected = selected,
                    onClick = { onOptionSelected(text) },
                    modifier = Modifier.fillMaxWidth().semantics { role = Role.RadioButton },
                    shape = MaterialTheme.shapes.medium,
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surface,
                    contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurface,
                    border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .heightIn(min = if (compact) 48.dp else 56.dp)
                            .padding(horizontal = if (compact) 10.dp else 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = selected, onClick = null)
                        Text(text = text, style = MaterialTheme.typography.bodySmall)
                    }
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
        // Very long options get their own row on phones
        val compact = isCompactWidth()
        val columns = if (compact && checkboxOptions.any { it.length > 24 }) 1 else 2

        InputCard(label, modifier) {
            Column(
                verticalArrangement = Arrangement.spacedBy(itemSpacing)
            ) {
                checkboxOptions.chunked(columns).forEachIndexed { index, option ->
                    Row(
                        Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(itemSpacing)
                    ) {
                        option.forEachIndexed { offset, text ->
                            val trueIndex = index * columns + offset
                            Surface(
                                modifier = Modifier.weight(1f).fillMaxHeight(),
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
                                        .padding(horizontal = if (compact) 12.dp else 16.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = (checked[trueIndex]),
                                        onCheckedChange = null
                                    )
                                    Text(
                                        text = text,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(start = if (compact) 8.dp else 16.dp)
                                    )
                                }
                            }
                        }
                        // Keeps a leftover option the same width as the others
                        repeat(columns - option.size) { Spacer(Modifier.weight(1f)) }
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
        onOptionSelected: (Int) -> Unit
    ) {
        InputCard(label) {
            SelectButtons(options, selectedOption, onOptionSelected)
        }
    }

    // The buttons on their own, for fields that already have a card
    @Composable
    fun SelectButtons(
        options: List<String>,
        selectedOption: Int?,
        onOptionSelected: (Int) -> Unit,
        icons: List<Int> = emptyList()
    ) {
        val compact = isCompactWidth()
        val columns = if (compact && options.size > 3) 2 else options.size.coerceAtLeast(1)

        Column(verticalArrangement = Arrangement.spacedBy(itemSpacing)) {
            options.withIndex().chunked(columns).forEach { rowOptions ->
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(itemSpacing)
                ) {
                    rowOptions.forEach { (index, option) ->
                        val selected = index == selectedOption
                        val icon = icons.getOrNull(index)
                        Column(
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (icon != null && !compact) {
                                Icon(
                                    painter = painterResource(id = icon),
                                    contentDescription = null,
                                    modifier = Modifier.padding(bottom = 4.dp).size(72.dp)
                                )
                            }
                            Surface(
                                modifier = Modifier.fillMaxWidth().weight(1f),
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
                                Row(
                                    modifier = Modifier
                                        .heightIn(min = if (compact && icon == null) 48.dp else 52.dp)
                                        .padding(horizontal = 12.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(itemSpacing, Alignment.CenterHorizontally),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Phones have no room for icons above the buttons
                                    if (icon != null && compact) {
                                        Icon(
                                            painter = painterResource(id = icon),
                                            contentDescription = null,
                                            modifier = Modifier.size(36.dp)
                                        )
                                    }
                                    Text(
                                        text = option,
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                    repeat(columns - rowOptions.size) { Spacer(Modifier.weight(1f)) }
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

        val compact = isCompactWidth()
        val height = if (compact) 48.dp else 60.dp

        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilledTonalIconButton(
                onClick = {
                    val next = (clampedValue.toLong() - step.toLong())
                        .coerceAtLeast(minVal.toLong())
                        .toInt()
                    setValue(next)
                },
                modifier = Modifier.size(height),
                enabled = clampedValue > minVal,
                colors = counterButtonColors()
            ) {
                Icon(
                    contentDescription = "Decrease",
                    imageVector = Icons.Default.Remove
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(height)
                    .border(2.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "$clampedValue", style = MaterialTheme.typography.headlineMedium, maxLines = 1)
            }

            FilledTonalIconButton(
                onClick = {
                    val next = (clampedValue.toLong() + step.toLong())
                        .coerceAtMost(maxVal.toLong())
                        .toInt()
                    setValue(next)
                },
                modifier = Modifier.size(height),
                enabled = clampedValue < maxVal,
                colors = counterButtonColors()
            ) {
                Icon(
                    contentDescription = "Increase",
                    imageVector = Icons.Default.Add
                )
            }
        }
    }

    @Composable
    private fun counterButtonColors() = IconButtonDefaults.filledTonalIconButtonColors(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    )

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
                modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = cardPadding(), vertical = if (isCompactWidth()) 4.dp else 8.dp),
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

        InputCard(text) {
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

