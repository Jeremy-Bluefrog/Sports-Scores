package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri

/**
 * Returns a safe HTTP/HTTPS [Uri] if [rawUrl] is valid and uses an allowed web scheme.
 */
fun parseSafeWebUri(rawUrl: String?): Uri? {
    val trimmed = rawUrl?.trim().orEmpty()
    if (trimmed.isEmpty()) return null
    val uri = runCatching { trimmed.toUri() }.getOrNull() ?: return null
    val scheme = uri.scheme?.lowercase() ?: return null
    if (scheme != "https" && scheme != "http") return null
    if (uri.host.isNullOrBlank()) return null
    return uri
}

/**
 * Opens an external web URL safely via [Intent.ACTION_VIEW], allowing only HTTP/HTTPS schemes.
 */
fun openSafeExternalUrl(context: Context, rawUrl: String?): Boolean {
    val uri = parseSafeWebUri(rawUrl) ?: return false
    return runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    }.isSuccess
}
