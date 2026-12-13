package ch.olivsoft.android.blindman

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import ch.olivsoft.android.blindman.BlindManViewModel.Companion.ALLOWED_LIVES
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

private const val fillFraction = 0.8f
private val stdPadding = 10.dp

@Composable
private fun TitleText(
    modifier: Modifier = Modifier,
    title: String = "Title",
    style: TextStyle = MaterialTheme.typography.headlineSmall.copy(
        fontSize = 20.sp
    )
) {
    Text(
        modifier = modifier,
        text = title,
        style = style
    )
}

@Composable
private fun DialogText(
    modifier: Modifier = Modifier,
    text: String = "Text",
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    Text(
        modifier = modifier
            .verticalScroll(rememberScrollState()),
        text = text,
        color = color
    )
}

@Composable
private fun ListText(
    modifier: Modifier = Modifier,
    text: String = "List item",
    style: TextStyle = MaterialTheme.typography.bodyLarge,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    Text(
        modifier = modifier,
        text = text,
        style = style,
        color = color
    )
}

@Composable
private fun CloseButton(
    onDismiss: () -> Unit,
    buttonText: String = stringResource(android.R.string.ok)
) {
    TextButton(onClick = onDismiss) {
        Text(buttonText)
    }
}

// Dialog templates. List dialogs get larger text style.
@Composable
private fun OKDialog(
    title: String = "Dialog Title",
    text: String = "Dialog Text",
    buttonText: String = stringResource(android.R.string.ok),
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { TitleText(title = title) },
        text = { DialogText(text = text) },
        confirmButton = {
            CloseButton(
                onDismiss = onDismiss,
                buttonText = buttonText
            )
        }
    )
}

@Composable
private fun ListSelectionDialog(
    title: String = "List Dialog Title",
    buttonText: String = stringResource(android.R.string.cancel),
    options: Array<String>,
    onOptionSelected: (Int) -> Unit,
    onDismiss: () -> Unit = {}
) {
    AlertDialog(
        title = { TitleText(title = title) },
        confirmButton = {
            CloseButton(
                onDismiss = onDismiss,
                buttonText = buttonText
            )
        },
        onDismissRequest = onDismiss,
        text = {
            LazyColumn {
                itemsIndexed(options) { index, item ->
                    ListText(
                        text = item,
                        modifier = Modifier
                            .clickable { onOptionSelected(index) }
                            .fillMaxWidth(fillFraction)
                            .padding(stdPadding)
                    )
                }
            }
        }
    )
}

@Composable
private fun RadioSelectionDialog(
    title: String = "Radio Dialog Title",
    buttonText: String = stringResource(android.R.string.cancel),
    options: Array<String>,
    selectedOption: Int,
    onOptionSelected: (Int) -> Unit,
    onDismiss: () -> Unit = {}
) {
    var radioSelection by remember { mutableIntStateOf(selectedOption) }
    val coroutineScope = rememberCoroutineScope()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { TitleText(title = title) },
        confirmButton = {
            CloseButton(
                onDismiss = onDismiss,
                buttonText = buttonText
            )
        },
        text = {
            LazyColumn {
                itemsIndexed(options) { index, item ->
                    Row(
                        modifier = Modifier
                            .selectable(
                                selected = (index == radioSelection),
                                onClick = {
                                    radioSelection = index
                                    coroutineScope.launch {
                                        delay(200.milliseconds)
                                        onOptionSelected(index)
                                    }
                                }
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = (index == radioSelection),
                            onClick = null // Handled via Row
                        )
                        ListText(
                            text = item,
                            modifier = Modifier
                                .fillMaxWidth(fillFraction)
                                .padding(stdPadding)
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun MultiChoiceDialog(
    title: String = "Multi Choice Dialog",
    buttonText: String = stringResource(R.string.title_close),
    options: Array<String>,
    selectedOptions: Iterable<Int>,
    onOptionChanged: (Int, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var selOptions by remember { mutableStateOf(selectedOptions) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { TitleText(title = title) },
        confirmButton = {
            CloseButton(
                buttonText = buttonText,
                onDismiss = onDismiss
            )
        },
        text = {
            LazyColumn {
                itemsIndexed(options) { index, item ->
                    val isSelected = selOptions.contains(index)
                    Row(
                        modifier = Modifier
                            .selectable(
                                selected = isSelected,
                                onClick = {
                                    if (isSelected) selOptions -= index
                                    else selOptions += index
                                    onOptionChanged(index, !isSelected)
                                }
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = null // Handled via Row
                        )
                        ListText(
                            text = item,
                            modifier = Modifier
                                .fillMaxWidth(fillFraction)
                                .padding(stdPadding)
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun ColorPickerDialog(
    title: String = "Color Picker Dialog",
    buttonText: String = stringResource(android.R.string.cancel),
    currentColor: Color = Color.Blue,
    onColorSelected: (color: Color) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { TitleText(title = title) },
        text = {
            ColorPicker(
                modifier = Modifier
                    .aspectRatio(1f),
                currentColor = currentColor,
                onColorSelected = onColorSelected
            )
        },
        confirmButton = {
            CloseButton(
                onDismiss = onDismiss,
                buttonText = buttonText
            )
        }
    )
}

// Calling dialogs goes by setting this value
var activeDialogId by mutableIntStateOf(-1)

@Composable
fun BlindManDialogs() {
    val bmViewModel: BlindManViewModel = viewModel()
    val closeDialog: () -> Unit = { activeDialogId = -1 }

    when (activeDialogId) {
        // Somewhat redundant
        -1 -> {}

        R.id.level -> with(bmViewModel) {
            RadioSelectionDialog(
                title = stringResource(R.string.title_level),
                options = stringArrayResource(R.array.items_level),
                selectedOption = level - 1,
                onOptionSelected = {
                    closeDialog.invoke()
                    level = it + 1
                },
                onDismiss = closeDialog
            )
        }

        R.id.size -> with(bmViewModel) {
            RadioSelectionDialog(
                title = stringResource(R.string.title_size),
                options = stringArrayResource(R.array.items_size),
                selectedOption = size - 1,
                onOptionSelected = {
                    closeDialog.invoke()
                    size = it + 1
                },
                onDismiss = closeDialog
            )
        }

        R.id.lives -> with(bmViewModel) {
            fun toOption(i: Int): String {
                return when (i) {
                    0 -> "∞"
                    in 1..9 -> " $i"
                    else -> i.toString()
                }
            }
            RadioSelectionDialog(
                title = stringResource(R.string.title_lives),
                options = ALLOWED_LIVES.map { toOption(it) }.toTypedArray(),
                selectedOption = ALLOWED_LIVES.indexOf(lives),
                onOptionSelected = {
                    closeDialog.invoke()
                    lives = ALLOWED_LIVES[it]
                },
                onDismiss = closeDialog
            )
        }

        R.id.colors -> {
            ListSelectionDialog(
                title = stringResource(R.string.title_colors),
                buttonText = stringResource(R.string.title_close),
                options = stringArrayResource(R.array.items_colors),
                onOptionSelected = {
                    if (it == ColoredPart.entries.size) {
                        closeDialog.invoke()
                        ColoredPart.resetAll()
                        bmViewModel.invalidateCounter++
                    } else {
                        activeDialogId = it
                    }
                },
                onDismiss = closeDialog
            )
        }

        in ColoredPart.entries.indices -> {
            val cp = ColoredPart.entries[activeDialogId]
            ColorPickerDialog(
                title = stringArrayResource(R.array.items_colors)[activeDialogId],
                currentColor = cp.sRGBColor,
                onColorSelected = {
                    closeDialog.invoke()
                    cp.color = it.toArgb()
                    bmViewModel.invalidateCounter++
                },
                onDismiss = closeDialog
            )
        }

        R.id.background -> with(bmViewModel) {
            RadioSelectionDialog(
                title = stringResource(R.string.title_background),
                options = stringArrayResource(R.array.items_background),
                selectedOption = background,
                onOptionSelected = {
                    closeDialog.invoke()
                    background = it
                },
                onDismiss = closeDialog
            )
        }

        R.id.sound -> with(bmViewModel) {
            val selectedOptions = booleanArrayOf(
                isHapticFeedbackEnabled,
                isSoundEffectsEnabled,
                isMusicEnabled
            ).withIndex().filter { it.value }.map { it.index }
            MultiChoiceDialog(
                title = stringResource(R.string.title_sound),
                buttonText = stringResource(R.string.title_close),
                options = stringArrayResource(R.array.items_effects),
                selectedOptions = selectedOptions,
                onOptionChanged = { option, selected ->
                    when (option) {
                        0 -> isHapticFeedbackEnabled = selected
                        1 -> isSoundEffectsEnabled = selected
                        2 -> isMusicEnabled = selected
                    }
                },
                onDismiss = closeDialog
            )
        }

        R.id.help -> OKDialog(
            title = stringResource(R.string.title_help),
            text = stringResource(R.string.text_help),
            onDismiss = closeDialog
        )

        R.id.about -> OKDialog(
            title = stringResource(R.string.title_about),
            text = stringResource(R.string.text_about) +
                    " ${BuildConfig.VERSION_NAME} (${BuildConfig.BUILD_TYPE})",
            onDismiss = closeDialog
        )

        else -> {}
    }
}
