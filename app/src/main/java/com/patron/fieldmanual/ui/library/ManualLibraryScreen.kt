package com.patron.fieldmanual.ui.library

import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.patron.fieldmanual.data.AssetManualReader
import com.patron.fieldmanual.data.DocumentLocation
import com.patron.fieldmanual.data.ExternalTextReader
import com.patron.fieldmanual.data.ManualDocument
import com.patron.fieldmanual.ui.reader.ManualReaderScreen
import com.patron.fieldmanual.ui.reader.PdfReaderScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.material3.AlertDialog


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualLibraryScreen(
    viewModel: LibraryViewModel = viewModel(),
) {
    val context = LocalContext.current
    val documents by viewModel.documents.collectAsState()

    var selectedDocument by remember { mutableStateOf<ManualDocument?>(null) }
    var pendingSingleFile by remember { mutableStateOf<Uri?>(null) }
    var editingDocument by remember { mutableStateOf<ManualDocument?>(null) }
    var pendingDelete by remember {
        mutableStateOf<ManualDocument?>(null)
    }
    val filePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        when {
            uris.isEmpty() -> Unit
            uris.size == 1 -> pendingSingleFile = uris.first()
            else -> viewModel.addFiles(uris)
        }
    }

    val folderPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        if (uri != null) viewModel.addFolder(uri)
    }

    val document = selectedDocument
    if (document != null) {
        BackHandler { selectedDocument = null }
        val isPdf = remember(document) { isPdf(context, document) }
        if (isPdf) {
            PdfReaderScreen(
                title = document.title,
                uri = Uri.parse((document.location as DocumentLocation.External).uri),
                onBack = { selectedDocument = null },
            )
        } else {
            val text by produceState<String?>(initialValue = null, key1 = document) {
                value = withContext(Dispatchers.IO) { loadText(context, document) }
            }
            ManualReaderScreen(
                title = document.title,
                documentText = text ?: "Loading…",
                onBack = { selectedDocument = null },
            )
        }
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Field Manual") },
                    actions = {
                        TextButton(onClick = { filePicker.launch(arrayOf("text/plain", "application/pdf")) }) {
                            Text("Add files")
                        }
                        TextButton(onClick = { folderPicker.launch(null) }) {
                            Text("Add folder")
                        }
                    },
                )
            },
        ) { innerPadding ->
            ManualDocumentList(
                documents = documents,
                onDocumentClick = { selectedDocument = it },
                onEditDescription = { editingDocument = it },
                modifier = Modifier.padding(innerPadding),
             )
        }
    }
    pendingDelete?.let { doc ->
        AlertDialog(
            onDismissRequest = {
                pendingDelete = null
            },
            title = {
                Text("Remove from library?")
            },
            text = {
                Text(
                    "Remove \"${doc.title}\" from your Field Manual library? " +
                            "The original file will not be deleted."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.removeDocument(doc.id)
                        pendingDelete = null
                    }
                ) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        pendingDelete = null
                    }
                ) {
                    Text("Cancel")
                }
            },
        )
    }
    pendingSingleFile?.let { uri ->
        DocumentManagementDialog(
            title = "Add a description",
            initialText = "",
            confirmLabel = "Add",
            skipLabel = "Skip",
            onConfirm = {
                viewModel.addFiles(listOf(uri), it)
                pendingSingleFile = null
            },
            onSkip = {
                viewModel.addFiles(listOf(uri))
                pendingSingleFile = null
            },
        )
    }

    editingDocument?.let { doc ->
        DocumentManagementDialog(
            title = "Manage document",
            initialText = doc.description,
            confirmLabel = "Save",
            skipLabel = "Cancel",
            onConfirm = {
                viewModel.updateDescription(doc.id, it)
                editingDocument = null
            },
            onSkip = {
                editingDocument = null
            },
            onRemove = {
                pendingDelete = doc
                editingDocument = null
            },
        )
    }
}

private fun loadText(context: Context, doc: ManualDocument): String = try {
    when (val loc = doc.location) {
        is DocumentLocation.Asset -> AssetManualReader.readText(context, loc.path)
        is DocumentLocation.External ->
            ExternalTextReader.read(context, Uri.parse(loc.uri))?.text
                ?: "Could not open this file. It may have been moved, or access to it was revoked."
    }
} catch (e: Exception) {
    "Could not open this file."
}

private fun isPdf(context: Context, doc: ManualDocument): Boolean {
    val loc = doc.location as? DocumentLocation.External ?: return false
    val uri = Uri.parse(loc.uri)
    return context.contentResolver.getType(uri) == "application/pdf" ||
            ExternalTextReader.displayName(context, uri).endsWith(".pdf", ignoreCase = true)
}