package com.example.myfirebase.view

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.myfirebase.R

/**
 * Dialog untuk menampilkan pesan kegagalan operasi Firestore
 * (tambah, ubah, maupun hapus data siswa).
 */
@Composable
fun DialogPesanError(
    pesan: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.attention)) },
        text = { Text(pesan) },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.ok))
            }
        }
    )
}
