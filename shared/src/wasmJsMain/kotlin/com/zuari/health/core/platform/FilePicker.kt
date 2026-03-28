package com.zuari.health.core.platform

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

/**
 * WASM/Web implementation: uses a browser file input.
 * Full JS interop implementation would use document.createElement("input") etc.
 * This stub provides the basic button; JS interop can be added via @JsExport.
 */
@Composable
actual fun FilePickerButton(
    label: String,
    accept: String,
    onResult: (ByteArray?, String?) -> Unit
) {
    Button(onClick = {
        // TODO: Trigger browser file input via JS interop
        onResult(null, null)
    }) {
        Text(label)
    }
}
