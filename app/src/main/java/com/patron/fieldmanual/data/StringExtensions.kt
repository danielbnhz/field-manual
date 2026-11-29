package com.patron.fieldmanual.data

fun String.removeTxtSuffix(): String {
    return if (endsWith(".txt", ignoreCase = true)) {
        dropLast(4)
    } else {
        this
    }
}