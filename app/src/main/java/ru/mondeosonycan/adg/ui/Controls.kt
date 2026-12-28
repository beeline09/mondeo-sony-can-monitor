package ru.mondeosonycan.adg.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.mondeosonycan.adg.R

/** Text field with a label, limited to [maxLength] characters like the fields of the original app were. */
@Composable
internal fun LabeledField(
    value: String,
    @StringRes label: Int,
    maxLength: Int,
    modifier: Modifier = Modifier,
    onChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.take(maxLength)) },
        label = { Text(stringResource(label)) },
        singleLine = true,
        modifier = modifier.restoresFocus(),
    )
}

/**
 * Keeps the field in focus, with the keyboard up, when the activity is recreated: turning the
 * screen, folding the device or resizing the window must not interrupt the typing. Compose
 * restores what was typed, but not the focus.
 */
@Composable
internal fun Modifier.restoresFocus(): Modifier {
    val requester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val windowInfo = LocalWindowInfo.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val windowFocused = windowInfo.isWindowFocused
    var focused by rememberSaveable { mutableStateOf(false) }
    // Whether the field has had the focus since this composition started
    var hadFocus by remember { mutableStateOf(false) }
    // The new activity gets the window's focus after its first composition
    LaunchedEffect(focused, windowFocused) {
        if (focused && windowFocused) {
            requester.requestFocus()
            keyboard?.show()
        }
    }
    return focusRequester(requester).onFocusChanged { state ->
        if (state.hasFocus) {
            hadFocus = true
            focused = true
        } else if (hadFocus && windowInfo.isWindowFocused && lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            // The user is the one who lost the focus only while the activity is in front and its
            // window has the focus. A fresh composition reports "no focus" once at the start, and
            // the old one reports it when it is destroyed: neither is a loss, and the second one
            // comes after the state has been saved but before it is written out.
            focused = false
        }
    }
}

/** A number with buttons to step it, as on the original screen. Typing a number works as well. */
@Composable
internal fun NumberStepper(
    value: Int,
    @StringRes label: Int,
    modifier: Modifier = Modifier,
    onChange: (Int) -> Unit,
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { onChange(value - 1) }) {
            Icon(painterResource(R.drawable.ic_baseline_remove_circle_outline_24), contentDescription = stringResource(R.string.value_minus))
        }
        OutlinedTextField(
            value = value.toString(),
            onValueChange = { text -> text.toIntOrNull()?.let(onChange) },
            label = { Text(stringResource(label)) },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.Center),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f).restoresFocus(),
        )
        IconButton(onClick = { onChange(value + 1) }) {
            Icon(painterResource(R.drawable.ic_baseline_add_circle_outline_24), contentDescription = stringResource(R.string.value_plus))
        }
    }
}

/** A switch with its label on the left. */
@Composable
internal fun LabeledSwitch(
    @StringRes label: Int,
    checked: Boolean,
    modifier: Modifier = Modifier,
    onCheckedChange: (Boolean) -> Unit,
) {
    // The whole line turns the switch: the label is the bigger target, on the cluster's switches too
    Row(
        modifier.fillMaxWidth().toggleable(value = checked, onValueChange = onCheckedChange, role = Role.Switch),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(label), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null)
    }
}

/**
 * A slider over [valueRange] that follows [position]. The slider keeps its own state, so it has
 * to be told when [position] changes elsewhere, and a value that was not taken is undone on release.
 * [steps] is the number of marks between the ends; without them the slider is continuous.
 */
@Composable
internal fun TrackingSlider(
    position: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
) {
    val state = rememberSliderState(value = position, steps = steps, trackRange = valueRange)
    LaunchedEffect(position) { state.value = position }
    Slider(
        state = state,
        onValueChange = onValueChange,
        onValueChangeFinished = { state.value = position },
        enabled = enabled,
        // The slider takes up only as much room as its track, yet its handle is drawn taller
        modifier = Modifier.padding(vertical = 12.dp).then(modifier),
    )
}

/** Button with an icon on the left. */
@Composable
internal fun ActionButton(
    @StringRes label: Int,
    @DrawableRes icon: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Button(onClick = onClick, modifier = modifier) {
        Icon(painterResource(icon), contentDescription = null)
        Text(stringResource(label), modifier = Modifier.padding(start = 8.dp))
    }
}
