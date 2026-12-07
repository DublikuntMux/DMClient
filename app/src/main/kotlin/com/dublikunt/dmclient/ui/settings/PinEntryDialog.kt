package com.dublikunt.dmclient.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.maxLengthReject
import androidx.compose.foundation.text.input.then
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

private val PinInputTransformation =
    InputTransformation.maxLengthReject(15).then {
        if (asCharSequence().any { ch -> ch !in '0'..'9' }) revertAllChanges()
    }

@Composable
internal fun PinEntryDialog(
    state: PinDialogState,
    onSave: (String, String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    val current = remember(state.action) { TextFieldState() }
    val pin = remember(state.action) { TextFieldState() }
    val confirmation = remember(state.action) { TextFieldState() }
    val title =
        when (state.action) {
            PinAction.Set -> "Set PIN"
            PinAction.Change -> "Change PIN"
            PinAction.Remove -> "Remove PIN"
        }
    AlertDialog(
        modifier = Modifier.imePadding(),
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.Lock, null) },
        title = { Text(title) },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (state.action != PinAction.Set) PinField("Current PIN", current, state)
                if (state.action != PinAction.Remove) {
                    PinField("New PIN", pin, state)
                    PinField("Confirm PIN", confirmation, state)
                    Text(
                        "Use 4–15 digits.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                state.error?.let {
                    Text(
                        it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        current.text.toString(),
                        pin.text.toString(),
                        confirmation.text.toString(),
                    )
                },
                enabled = !state.busy,
            ) {
                Text(if (state.busy) "Saving…" else title)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !state.busy) { Text("Cancel") }
        },
    )
}

@Composable
private fun PinField(
    label: String,
    textFieldState: TextFieldState,
    state: PinDialogState,
) {
    OutlinedSecureTextField(
        state = textFieldState,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        enabled = !state.busy,
        isError = state.error != null,
        inputTransformation = PinInputTransformation,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
    )
}
