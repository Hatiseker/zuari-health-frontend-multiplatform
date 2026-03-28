package com.zuari.health.core.platform

import androidx.compose.runtime.Composable

@Composable
expect fun FilePickerButton(
    label: String,
    accept: String,
    onResult: (ByteArray?, String?) -> Unit
)
