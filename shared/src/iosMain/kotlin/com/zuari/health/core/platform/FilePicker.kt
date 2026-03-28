package com.zuari.health.core.platform

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

/**
 * iOS implementation: shows a button that triggers a document picker.
 * Full UIDocumentPickerViewController integration requires UIKit interop.
 * This stub shows the button; deep UIKit integration can be added later.
 */
@Composable
actual fun FilePickerButton(
    label: String,
    accept: String,
    onResult: (ByteArray?, String?) -> Unit
) {
    Button(onClick = {
        // TODO: Launch UIDocumentPickerViewController via UIKit interop
        // For now, return null to indicate no file selected
        onResult(null, null)
    }) {
        Text(label)
    }
}
