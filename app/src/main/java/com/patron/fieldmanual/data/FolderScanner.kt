
package com.patron.fieldmanual.data

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile

object FolderScanner {

    private val supportedExtensions = setOf(
        "txt",
        "md",
        "markdown",
        "epub",
        "pdf",
    )

    fun scan(context: Context, treeUri: Uri): List<ManualDocument>? {
        val root = DocumentFile.fromTreeUri(context, treeUri) ?: return null
        if (!root.canRead()) return null

        val out = mutableListOf<ManualDocument>()
        walk(root, root.name ?: "Folder", treeUri.toString(), out)
        return out
    }

    private fun walk(
        dir: DocumentFile,
        folderPath: String,
        treeUri: String,
        out: MutableList<ManualDocument>,
    ) {
        for (child in dir.listFiles()) {
            val name = child.name ?: continue


            when {
                child.isDirectory -> {
                    walk(
                        child,
                        "$folderPath/$name",
                        treeUri,
                        out,
                    )
                }

                else -> {
                    val extension = name
                        .substringAfterLast('.', "")
                        .lowercase()

                    if (extension in supportedExtensions) {
                        out += ManualDocument(
                            id = child.uri.toString(),
                            title = name.substringBeforeLast('.'),
                            source = "Folder: $folderPath",
                            location = DocumentLocation.External(
                                child.uri.toString(),
                                treeUri,
                            ),
                        )
                    }
                }
            }
        }
    }
}
