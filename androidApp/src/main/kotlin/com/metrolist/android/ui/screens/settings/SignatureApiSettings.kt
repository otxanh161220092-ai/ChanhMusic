/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.screens.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.metrolist.android.signature.SignatureApi
import com.metrolist.shared.settings.Settings
import kotlinx.coroutines.launch

/** Dialog for the artist signature / album logo API: enable switch, base URL and the user's own key. */
@Composable
fun SignatureApiSettingsDialog(onDismiss: () -> Unit) {
    var enabled by remember { mutableStateOf(Settings.shared.signatureApiEnabled) }
    var url by remember { mutableStateOf(Settings.shared.signatureApiUrl) }
    var key by remember { mutableStateOf(Settings.shared.signatureApiKey) }
    var status by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Chữ ký nghệ sĩ & logo album") },
        text = {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Bật", modifier = Modifier.weight(1f))
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it.trim() },
                    label = { Text("Địa chỉ dịch vụ (https://...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = key,
                    onValueChange = { key = it.trim() },
                    label = { Text("Khoá x-app-key (nếu dịch vụ yêu cầu)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                )
                status?.let { Text(it, modifier = Modifier.padding(top = 8.dp)) }
            }
        },
        confirmButton = {
            Button(onClick = {
                Settings.shared.signatureApiEnabled = enabled
                Settings.shared.signatureApiUrl = url
                Settings.shared.signatureApiKey = key
                onDismiss()
            }) { Text("Lưu") }
        },
        dismissButton = {
            TextButton(
                enabled = url.isNotBlank(),
                onClick = {
                    scope.launch {
                        status = if (SignatureApi.checkHealth(url)) "Kết nối được" else "Không kết nối được (kiểm tra địa chỉ và khoá)"
                    }
                },
            ) { Text("Kiểm tra") }
        },
    )
}
