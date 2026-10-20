
package com.patron.fieldmanual.data

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import java.io.Closeable
import java.io.IOException

class PdfDocumentRenderer private constructor(
    private val fileDescriptor: ParcelFileDescriptor,
    private val renderer: PdfRenderer,
) : Closeable {

    val pageCount: Int = renderer.pageCount
    private val lock = Any()
    private var closed = false

    fun renderPage(
        pageIndex: Int,
        targetWidth: Int,
    ): Bitmap = synchronized(lock) {
        check(!closed) { "PDF renderer is closed." }
        require(targetWidth > 0) { "Target width must be positive." }
        require(pageIndex in 0 until renderer.pageCount) {
            "Page index is outside the document."
        }

        renderer.openPage(pageIndex).use { page ->
            val scale = targetWidth.toFloat() / page.width
            val targetHeight = (page.height * scale)
                .toInt()
                .coerceAtLeast(1)

            val bitmap = Bitmap.createBitmap(
                targetWidth,
                targetHeight,
                Bitmap.Config.ARGB_8888,
            )

            try {
                val matrix = Matrix().apply {
                    setScale(scale, scale)
                }

                page.render(
                    bitmap,
                    null,
                    matrix,
                    PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY,
                )

                bitmap
            } catch (e: Exception) {
                bitmap.recycle()
                throw e
            }
        }
    }

    override fun close() {
        synchronized(lock) {
            if (!closed) {
                closed = true
                try {
                    renderer.close()
                } finally {
                    fileDescriptor.close()
                }
            }
        }
    }

    companion object {
        @Throws(IOException::class)
        fun open(
            contentResolver: ContentResolver,
            uri: Uri,
        ): PdfDocumentRenderer {
            val descriptor = contentResolver
                .openFileDescriptor(uri, "r")
                ?: throw IOException("Unable to open PDF file.")

            try {
                val renderer = PdfRenderer(descriptor)
                return PdfDocumentRenderer(descriptor, renderer)
            } catch (e: Exception) {
                descriptor.close()
                throw e
            }
        }
    }
}
