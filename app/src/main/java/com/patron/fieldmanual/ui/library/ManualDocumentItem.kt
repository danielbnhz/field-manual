
package com.patron.fieldmanual.ui.library

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.patron.fieldmanual.data.ManualDocument
import com.patron.fieldmanual.data.NO_DESCRIPTION_TEXT

@Composable
fun ManualDocumentItem(
    document: ManualDocument,
    onClick: () -> Unit,
    onEditDescription: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
        ) {
            Text(document.title)

            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    document.description.ifBlank { NO_DESCRIPTION_TEXT },
                    modifier = Modifier.weight(1f),
                )

                if (onEditDescription != null) {
                    TextButton(onClick = onEditDescription) {
                        Text("Edit")
                    }
                }
            }

            Text(document.source)
            Text(document.tags.joinToString(" • ").ifEmpty { "No tags" })
        }
    }
}
