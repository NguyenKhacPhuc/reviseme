package com.reviseme.app.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DocumentUploadCard(
    label: String,
    isRequired: Boolean,
    selectedFileName: String?,
    pastedText: String,
    onPickFile: () -> Unit,
    onPasteTextChange: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showPasteField by remember { mutableStateOf(false) }

    ReviseCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = if (isRequired) "Required" else "Optional",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isRequired) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline
                    )
                }
                if (selectedFileName != null) {
                    IconButton(onClick = onClear) {
                        Icon(Icons.Default.Close, contentDescription = "Remove")
                    }
                }
            }

            if (selectedFileName != null) {
                Text(
                    text = selectedFileName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            } else if (!showPasteField) {
                OutlinedButton(
                    onClick = onPickFile,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Text("  Choose File (PDF/TXT)", modifier = Modifier.padding(start = 8.dp))
                }
                TextButton(onClick = { showPasteField = true }) {
                    Text("Or paste text")
                }
            }

            AnimatedVisibility(visible = showPasteField && selectedFileName == null) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pastedText,
                        onValueChange = onPasteTextChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Paste content here") },
                        minLines = 4,
                        maxLines = 8
                    )
                    TextButton(onClick = { showPasteField = false }) {
                        Text("Use file picker instead")
                    }
                }
            }
        }
    }
}
