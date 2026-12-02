
package com.patron.fieldmanual.ui.library

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.patron.fieldmanual.data.MAX_DESCRIPTION_LENGTH

@Composable
fun DocumentManagementDialog(
    title: String,
    initialText: String,
    confirmLabel: String,
    skipLabel: String,
    onConfirm: (String) -> Unit,
    onSkip: () -> Unit,
    onRemove: (() -> Unit)? = null,
) {
    var text by remember(initialText) {
        mutableStateOf(initialText)
    }

    AlertDialog(
        onDismissRequest = onSkip,
        title = {
            Text(title)
        },
        text = {
            Column {
                OutlinedTextField(
                    value = text,
                    onValueChange = {
                        if (it.length <= MAX_DESCRIPTION_LENGTH) {
                            text = it
                        }
                    },
                    modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
                    singleLine = true,
                    supportingText = {
                        Text("${text.length}/$MAX_DESCRIPTION_LENGTH")
                    },
                )

                if (onRemove != null) {
                    TextButton(
                        onClick = onRemove,
                    ) {
                        Text(
                            "Remove from library",
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        },


        confirmButton = {
            if (onRemove != null) {
                TextButton(onClick = onRemove) {
                    Text(
                        "Remove",
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }

            TextButton(
                onClick = { onConfirm(text.trim()) },
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onSkip) {
                Text(skipLabel)
            }
        },
    )
}
