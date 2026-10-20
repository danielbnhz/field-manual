package com.patron.fieldmanual.ui.reader

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.patron.fieldmanual.data.PdfDocumentRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfReaderScreen(title: String, uri: Uri, onBack: () -> Unit) {
    val context = LocalContext.current

    val opened by produceState<Result<PdfDocumentRenderer>?>(initialValue = null, key1 = uri) {
        value = withContext(Dispatchers.IO) {
            runCatching { PdfDocumentRenderer.open(context.contentResolver, uri) }
        }
    }

    val result = opened
    val renderer = result?.getOrNull()

    DisposableEffect(renderer) {
        onDispose { renderer?.close() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } },
            )
        },
    ) { padding ->
        when {
            result == null -> Text("Opening…", Modifier.padding(padding).padding(16.dp))
            renderer == null -> Text(
                "Could not open this PDF: ${result.exceptionOrNull()?.message}",
                Modifier.padding(padding).padding(16.dp),
            )
            else -> PdfPages(renderer, Modifier.padding(padding))
        }
    }
}

@Composable
private fun PdfPages(renderer: PdfDocumentRenderer, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier) {
        val widthPx = with(LocalDensity.current) { maxWidth.roundToPx() }
        LazyColumn {
            items(renderer.pageCount) { index ->
                val bitmap by produceState<android.graphics.Bitmap?>(null, index, widthPx) {
                    value = withContext(Dispatchers.Default) {
                        runCatching { renderer.renderPage(index, widthPx) }.getOrNull()
                    }
                }
                val bmp = bitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Page ${index + 1}",
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    Box(Modifier.fillMaxWidth().aspectRatio(0.707f))
                }
            }
        }
    }
}