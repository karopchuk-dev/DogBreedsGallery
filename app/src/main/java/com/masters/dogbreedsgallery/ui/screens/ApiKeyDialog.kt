package com.masters.dogbreedsgallery.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.masters.dogbreedsgallery.di.ApiKeyStore

@Composable
fun ApiKeyDialog(
    hasApiKey: Boolean,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var key by remember { mutableStateOf("") }
    val valid = ApiKeyStore.isValid(key.trim())
    val uriHandler = LocalUriHandler.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("TheDogAPI key") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("A valid key is required to load the full catalog.")
                TextButton(onClick = { uriHandler.openUri("https://thedogapi.com/") }) {
                    Text("Get an API key")
                }
                OutlinedTextField(
                    value = key,
                    onValueChange = { key = it },
                    label = { Text("Paste your API key") },
                    singleLine = true,
                    isError = key.isNotEmpty() && !valid,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                if (key.isNotEmpty() && !valid) {
                    Text("Use the real key without spaces or Cyrillic letters.",
                        color = MaterialTheme.colorScheme.error)
                }
                Text("Your key stays in this app's private settings.")
                if (hasApiKey) {
                    TextButton(onClick = { onSave("") }) { Text("Remove saved key") }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(key.trim()) }, enabled = valid) {
                Text("Save and load")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
