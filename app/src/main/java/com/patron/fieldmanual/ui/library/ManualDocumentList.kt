
package com.patron.fieldmanual.ui.library

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.patron.fieldmanual.data.DocumentLocation
import com.patron.fieldmanual.data.ManualDocument

@Composable
fun ManualDocumentList(
    documents: List<ManualDocument>,
    onDocumentClick: (ManualDocument) -> Unit,
    onEditDescription: (ManualDocument) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
    ) {
        items(
            items = documents,
            key = { document -> document.id },
        ) { document ->
            val isExternal = document.location is DocumentLocation.External

            ManualDocumentItem(
                document = document,
                onClick = { onDocumentClick(document) },
                onEditDescription = if (isExternal) {
                    { onEditDescription(document) }
                } else {
                    null
                },
            )
        }
    }
}
