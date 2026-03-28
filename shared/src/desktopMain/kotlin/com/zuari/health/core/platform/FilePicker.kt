package com.zuari.health.core.platform

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.swing.JFileChooser
import javax.swing.SwingUtilities

@Composable
actual fun FilePickerButton(
    label: String,
    accept: String,
    onResult: (ByteArray?, String?) -> Unit
) {
    val scope = rememberCoroutineScope()

    Button(onClick = {
        scope.launch(Dispatchers.IO) {
            var bytes: ByteArray? = null
            var filename: String? = null

            withContext(Dispatchers.Main) {
                SwingUtilities.invokeAndWait {
                    val chooser = JFileChooser()
                    chooser.dialogTitle = label
                    val result = chooser.showOpenDialog(null)
                    if (result == JFileChooser.APPROVE_OPTION) {
                        val file: File = chooser.selectedFile
                        bytes = file.readBytes()
                        filename = file.name
                    }
                }
            }
            onResult(bytes, filename)
        }
    }) {
        Text(label)
    }
}
